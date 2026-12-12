package in.codekerdos.aiops.event;

import java.time.Instant;

/**
 * Local copy of the event both signal-dispatcher-service and
 * reconciliation-service PRODUCE on topic "signal-events" — this is the
 * trigger for every AI Ops diagnosis. "source" is "signal-dispatcher" or
 * "reconciliation" depending on which pipeline caught it; AI Ops treats both
 * identically.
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
