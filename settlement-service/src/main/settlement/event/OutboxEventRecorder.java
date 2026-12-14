package in.codekerdos.settlement.event;

import in.codekerdos.settlement.entity.OutboxEvent;
import in.codekerdos.settlement.entity.Settlement;
import in.codekerdos.settlement.repository.OutboxEventRepository;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Writes the "an event must be sent" fact into the outbox table.
 * Callers invoke this from inside an already-open @Transactional method
 * (SettlementService.createSettlement) so the outbox row commits atomically
 * with the Settlement insert. No Kafka dependency here on purpose — this
 * class never talks to the broker.
 */
@Component
public class OutboxEventRecorder {

    private final OutboxEventRepository outboxEventRepository;

    public OutboxEventRecorder(OutboxEventRepository outboxEventRepository) {
        this.outboxEventRepository = outboxEventRepository;
    }

    public void recordSettlementInitiated(Settlement settlement) {
        OutboxEvent event = new OutboxEvent();
        event.setEventId(UUID.randomUUID().toString());
        event.setEventType(SettlementEvent.TYPE_INITIATED);
        event.setSettlementId(settlement.getId());
        event.setPayerId(settlement.getPayerId());
        event.setPayeeId(settlement.getPayeeId());
        event.setAmount(settlement.getAmount());
        event.setCurrency(settlement.getCurrency());
        outboxEventRepository.save(event);
    }
}
