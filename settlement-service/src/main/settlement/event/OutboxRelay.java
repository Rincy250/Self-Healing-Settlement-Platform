package in.codekerdos.settlement.event;

import in.codekerdos.settlement.entity.OutboxEvent;
import in.codekerdos.settlement.repository.OutboxEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Polls the outbox for unpublished rows and relays them to Kafka topic
 * settlement-events. Delivery is at-least-once: if the broker ack times out
 * after the row was actually written, the same row is retried on the next
 * tick — downstream consumers (ledger-service) MUST dedupe by eventId.
 * Disabled in tests via app.kafka.enabled=false so `mvn test` doesn't need a
 * live broker.
 */
@Component
@ConditionalOnProperty(name = "app.kafka.enabled", matchIfMissing = true)
public class OutboxRelay {

    private static final Logger log = LoggerFactory.getLogger(OutboxRelay.class);

    private final OutboxEventRepository outboxEventRepository;
    private final KafkaTemplate<String, SettlementEvent> kafkaTemplate;

    public OutboxRelay(OutboxEventRepository outboxEventRepository, KafkaTemplate<String, SettlementEvent> kafkaTemplate) {
        this.outboxEventRepository = outboxEventRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Scheduled(fixedDelay = 2000)
    public void relayPendingEvents() {
        List<OutboxEvent> pending = outboxEventRepository.findTop50ByPublishedFalseOrderByOccurredAtAsc();
        for (OutboxEvent row : pending) {
            publish(row);
        }
    }

    private void publish(OutboxEvent row) {
        SettlementEvent event = new SettlementEvent(
                row.getEventId(),
                row.getEventType(),
                row.getSettlementId(),
                row.getPayerId(),
                row.getPayeeId(),
                row.getAmount(),
                row.getCurrency(),
                row.getOccurredAt()
        );
        try {
            // Key by settlementId so all events for one settlement stay ordered on one partition.
            kafkaTemplate.send(KafkaTopics.SETTLEMENT_EVENTS, String.valueOf(row.getSettlementId()), event)
                    .get(5, TimeUnit.SECONDS);
            row.setPublished(true);
            row.setPublishedAt(Instant.now());
            outboxEventRepository.save(row);
            log.info("Relayed {} for settlement {} (eventId={})", row.getEventType(), row.getSettlementId(), row.getEventId());
        } catch (Exception ex) {
            log.warn("Relay failed for outbox row {} ({}) — will retry next tick: {}",
                    row.getId(), row.getEventType(), ex.getMessage());
        }
    }
}
