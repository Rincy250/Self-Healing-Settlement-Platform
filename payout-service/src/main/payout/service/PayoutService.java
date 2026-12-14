package in.codekerdos.payout.service;

import in.codekerdos.payout.config.PayoutFailureSwitch;
import in.codekerdos.payout.entity.Payout;
import in.codekerdos.payout.entity.PayoutStatus;
import in.codekerdos.payout.event.KafkaTopics;
import in.codekerdos.payout.event.LedgerEvent;
import in.codekerdos.payout.event.PayoutEvent;
import in.codekerdos.payout.exception.BusinessException;
import in.codekerdos.payout.exception.ResourceNotFoundException;
import in.codekerdos.payout.repository.PayoutRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class PayoutService {

    private static final Logger log = LoggerFactory.getLogger(PayoutService.class);

    private final PayoutRepository payoutRepository;
    private final KafkaTemplate<String, PayoutEvent> kafkaTemplate;
    private final PayoutFailureSwitch failureSwitch;

    public PayoutService(PayoutRepository payoutRepository, KafkaTemplate<String, PayoutEvent> kafkaTemplate,
                          PayoutFailureSwitch failureSwitch) {
        this.payoutRepository = payoutRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.failureSwitch = failureSwitch;
    }

    /**
     * Saga step 2: ledger-events(LEDGER_POSTED) → attempt payout on the
     * external rail (simulated) → emit payout-events(PAYOUT_COMPLETED |
     * PAYOUT_FAILED). PayoutFailureSwitch lets the Week 6 Sunday exercise
     * force a failure on demand to exercise the compensation path.
     */
    @Transactional
    public void handleLedgerPosted(LedgerEvent event) {
        Payout payout = payoutRepository.findBySettlementId(event.getSettlementId())
                .orElseGet(() -> {
                    Payout p = new Payout();
                    p.setSettlementId(event.getSettlementId());
                    p.setAmount(event.getAmount());
                    p.setCurrency(event.getCurrency());
                    return p;
                });
        payout.setStatus(PayoutStatus.PROCESSING);
        payout = payoutRepository.save(payout);

        boolean fail = failureSwitch.isForced();
        if (fail) {
            payout.setStatus(PayoutStatus.FAILED);
            payout.setFailureReason("Forced failure (PayoutFailureSwitch) — external rail declined");
            payoutRepository.save(payout);
            log.warn("Payout {} FAILED for settlement {} (forced)", payout.getId(), payout.getSettlementId());
            publish(PayoutEvent.TYPE_FAILED, payout, payout.getFailureReason());
        } else {
            payout.setStatus(PayoutStatus.COMPLETED);
            payoutRepository.save(payout);
            log.info("Payout {} COMPLETED for settlement {} via {}", payout.getId(), payout.getSettlementId(), payout.getExternalRail());
            publish(PayoutEvent.TYPE_COMPLETED, payout, null);
        }
    }

    public Payout getBySettlementId(Long settlementId) {
        return payoutRepository.findBySettlementId(settlementId)
                .orElseThrow(() -> new ResourceNotFoundException("No payout for settlement " + settlementId));
    }

    /**
     * Called by AI Ops (or a human) after a FAILED payout, when diagnosis
     * says the external rail was the problem, not the settlement itself —
     * retries on a different simulated rail instead of giving up.
     */
    @Transactional
    public Payout reroute(Long settlementId) {
        Payout payout = getBySettlementId(settlementId);
        if (payout.getStatus() != PayoutStatus.FAILED) {
            throw new BusinessException("Cannot reroute payout for settlement " + settlementId + " in state " + payout.getStatus());
        }
        payout.setExternalRail("BACKUP_RAIL");
        payout.setStatus(PayoutStatus.COMPLETED);
        payout.setFailureReason(null);
        payout = payoutRepository.save(payout);
        log.info("Payout {} rerouted via BACKUP_RAIL and COMPLETED for settlement {}", payout.getId(), settlementId);
        publish(PayoutEvent.TYPE_COMPLETED, payout, null);
        return payout;
    }

    private void publish(String type, Payout payout, String reason) {
        PayoutEvent event = new PayoutEvent(UUID.randomUUID().toString(), type, payout.getSettlementId(),
                payout.getId(), payout.getAmount(), payout.getCurrency(), reason, Instant.now());
        kafkaTemplate.send(KafkaTopics.PAYOUT_EVENTS, String.valueOf(payout.getSettlementId()), event);
    }
}
