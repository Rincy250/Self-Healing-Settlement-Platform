package in.codekerdos.ledger.event;

import java.math.BigDecimal;
import java.time.Instant;

/** Local copy of the event this service CONSUMES from topic "settlement-events". */
public class SettlementEvent {

    public static final String TYPE_INITIATED = "SETTLEMENT_INITIATED";

    private String eventId;
    private String type;
    private Long settlementId;
    private String payerId;
    private String payeeId;
    private BigDecimal amount;
    private String currency;
    private Instant timestamp;

    public SettlementEvent() {}

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public Long getSettlementId() { return settlementId; }
    public void setSettlementId(Long settlementId) { this.settlementId = settlementId; }
    public String getPayerId() { return payerId; }
    public void setPayerId(String payerId) { this.payerId = payerId; }
    public String getPayeeId() { return payeeId; }
    public void setPayeeId(String payeeId) { this.payeeId = payeeId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
}
