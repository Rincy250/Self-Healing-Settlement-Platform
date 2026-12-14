package in.codekerdos.payout.service;

import in.codekerdos.payout.event.KafkaTopics;
import in.codekerdos.payout.event.LedgerEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PayoutEventListener {

    private static final Logger log = LoggerFactory.getLogger(PayoutEventListener.class);

    private final PayoutService payoutService;

    public PayoutEventListener(PayoutService payoutService) {
        this.payoutService = payoutService;
    }

    @KafkaListener(topics = KafkaTopics.LEDGER_EVENTS, groupId = "payout-service",
            containerFactory = "ledgerEventKafkaListenerContainerFactory")
    public void onLedgerEvent(LedgerEvent event) {
        if (LedgerEvent.TYPE_POSTED.equals(event.getType())) {
            log.info("Received LEDGER_POSTED for settlement {} — attempting payout", event.getSettlementId());
            payoutService.handleLedgerPosted(event);
        }
        // LEDGER_REVERSAL_REQUESTED / LEDGER_REVERSED are not acted on here —
        // payout is only ever attempted once per settlement per happy-path
        // leg; compensation is a ledger<->settlement conversation.
    }
}
