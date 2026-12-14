package in.codekerdos.ledger.service;

import in.codekerdos.ledger.entity.LedgerEntry;
import in.codekerdos.ledger.entity.LedgerEntryStatus;
import in.codekerdos.ledger.event.KafkaTopics;
import in.codekerdos.ledger.event.LedgerEvent;
import in.codekerdos.ledger.event.SettlementEvent;
import in.codekerdos.ledger.exception.ResourceNotFoundException;
import in.codekerdos.ledger.repository.LedgerEntryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class LedgerService {

    private static final Logger log = LoggerFactory.getLogger(LedgerService.class);

    private final LedgerEntryRepository ledgerEntryRepository;
    private final KafkaTemplate<String, LedgerEvent> kafkaTemplate;

    public LedgerService(LedgerEntryRepository ledgerEntryRepository, KafkaTemplate<String, LedgerEvent> kafkaTemplate) {
        this.ledgerEntryRepository = ledgerEntryRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * Saga step 1: settlement-events(SETTLEMENT_INITIATED) → post a pending
     * ledger entry → emit ledger-events(LEDGER_POSTED). Idempotent on
     * settlementId: a redelivered SETTLEMENT_INITIATED (outbox is
     * at-least-once) finds the existing row and just re-publishes instead of
     * double-posting.
     */
    @Transactional
    public void handleSettlementInitiated(SettlementEvent event) {
        LedgerEntry entry = ledgerEntryRepository.findFirstBySettlementId(event.getSettlementId())
                .orElseGet(() -> {
                    LedgerEntry e = new LedgerEntry();
                    e.setSettlementId(event.getSettlementId());
                    e.setPayerId(event.getPayerId());
                    e.setPayeeId(event.getPayeeId());
                    e.setAmount(event.getAmount());
                    e.setCurrency(event.getCurrency());
                    e.setStatus(LedgerEntryStatus.PENDING);
                    return e;
                });
        entry.setStatus(LedgerEntryStatus.POSTED);
        entry = ledgerEntryRepository.save(entry);
        log.info("Ledger entry {} POSTED for settlement {}", entry.getId(), entry.getSettlementId());
        publish(LedgerEvent.TYPE_POSTED, entry);
    }

    /**
     * Compensation step: settlement-service asks for a reversal after payout
     * failed. Marks the entry REVERSED and confirms with LEDGER_REVERSED —
     * that confirmation is what settlement-service waits for before setting
     * FAILED_COMPENSATED, so we know the compensation actually landed.
     */
    @Transactional
    public void handleReversalRequested(LedgerEvent event) {
        LedgerEntry entry = ledgerEntryRepository.findFirstBySettlementId(event.getSettlementId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No ledger entry for settlement " + event.getSettlementId() + " to reverse"));
        if (entry.getStatus() == LedgerEntryStatus.REVERSED) {
            log.info("Ledger entry {} already REVERSED — ignoring duplicate reversal request", entry.getId());
            return;
        }
        entry.setStatus(LedgerEntryStatus.REVERSED);
        entry = ledgerEntryRepository.save(entry);
        log.info("Ledger entry {} REVERSED for settlement {}", entry.getId(), entry.getSettlementId());
        publish(LedgerEvent.TYPE_REVERSED, entry);
    }

    public List<LedgerEntry> getBySettlementId(Long settlementId) {
        return ledgerEntryRepository.findBySettlementId(settlementId);
    }

    private void publish(String type, LedgerEntry entry) {
        LedgerEvent event = new LedgerEvent(
                UUID.randomUUID().toString(), type, entry.getSettlementId(), entry.getId(),
                entry.getAmount(), entry.getCurrency(), Instant.now());
        kafkaTemplate.send(KafkaTopics.LEDGER_EVENTS, String.valueOf(entry.getSettlementId()), event);
    }
}
