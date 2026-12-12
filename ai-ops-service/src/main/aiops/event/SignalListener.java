package in.codekerdos.aiops.event;

import in.codekerdos.aiops.service.AiOpsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Entry point: every signal-events message (from signal-dispatcher-service
 * OR reconciliation-service — same JSON shape, both topics of one Kafka
 * topic) triggers one AI Ops diagnosis.
 */
@Component
public class SignalListener {

    private static final Logger log = LoggerFactory.getLogger(SignalListener.class);

    private final AiOpsService aiOpsService;

    public SignalListener(AiOpsService aiOpsService) {
        this.aiOpsService = aiOpsService;
    }

    @KafkaListener(topics = KafkaTopics.SIGNAL_EVENTS, groupId = "ai-ops-service",
            containerFactory = "signalEventKafkaListenerContainerFactory")
    public void onSignalEvent(SignalEvent event) {
        log.info("Received signal-events: type={} settlementId={} source={}",
                event.getType(), event.getSettlementId(), event.getSource());
        try {
            aiOpsService.handleSignal(event);
        } catch (Exception e) {
            log.error("Failed to handle signal for settlement {}: {}", event.getSettlementId(), e.getMessage(), e);
        }
    }
}
