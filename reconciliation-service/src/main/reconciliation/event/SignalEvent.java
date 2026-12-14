package in.codekerdos.reconciliation.event;

import java.time.Instant;

/**
 * Local copy of the event signal-dispatcher-service PRODUCES on topic
 * "signal-events" — this service publishes the exact same shape so AI Ops
 * cannot tell (and does not need to know) whether a signal came from the
 * event-driven pipeline or this independent sweep. source="reconciliation"
 * is the only marker that distinguishes the two origins.
 */
public class SignalEvent {

    private String eventId;
    private String type;
    private Long settlementId;
    private Long incidentId;
    private String details;
    private String source;
    private Instant timestamp;

    public SignalEvent() {}

    public SignalEvent(String eventId, String type, Long settlementId, Long incidentId,
                        String details, String source, Instant timestamp) {
        this.eventId = eventId;
        this.type = type;
        this.settlementId = settlementId;
        this.incidentId = incidentId;
        this.details = details;
        this.source = source;
        this.timestamp = timestamp;
    }

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public Long getSettlementId() { return settlementId; }
    public void setSettlementId(Long settlementId) { this.settlementId = settlementId; }
    public Long getIncidentId() { return incidentId; }
    public void setIncidentId(Long incidentId) { this.incidentId = incidentId; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
}
