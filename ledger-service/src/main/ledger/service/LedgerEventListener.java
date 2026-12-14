package in.codekerdos.ledger.service;

import in.codekerdos.ledger.event.KafkaTopics;
import in.codekerdos.ledger.event.LedgerEvent;
import in.codekerdos.ledger.event.SettlementEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class LedgerEventListener {

    private static final Logger log = LoggerFactory.getLogger(LedgerEventListener.class);

    private final LedgerService ledgerService;

    public LedgerEventListener(LedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    @KafkaListener(topics = KafkaTopics.SETTLEMENT_EVENTS, groupId = "ledger-service",
            containerFactory = "settlementEventKafkaListenerContainerFactory")
    public void onSettlementEvent(SettlementEvent event) {
        if (SettlementEvent.TYPE_INITIATED.equals(event.getType())) {
            log.info("Received SETTLEMENT_INITIATED for settlement {}", event.getSettlementId());
            ledgerService.handleSettlementInitiated(event);
        }
    }

    @KafkaListener(topics = KafkaTopics.LEDGER_EVENTS, groupId = "ledger-service",
            containerFactory = "ledgerEventKafkaListenerContainerFactory")
    public void onLedgerEvent(LedgerEvent event) {
        // This topic also carries our OWN LEDGER_POSTED/LEDGER_REVERSED output
        // (same group, so we never re-consume our own published records —
        // Kafka won't redeliver a message to the producer's own consumer
        // group unless it also subscribes and offsets allow it, which they
        // do here since it's one shared topic). We only act on the type we
        // don't produce ourselves.
        if (LedgerEvent.TYPE_REVERSAL_REQUESTED.equals(event.getType())) {
            log.info("Received LEDGER_REVERSAL_REQUESTED for settlement {}", event.getSettlementId());
            ledgerService.handleReversalRequested(event);
        }
    }
}
