package in.codekerdos.payout.event;

import java.math.BigDecimal;
import java.time.Instant;

/** Local copy of the event this service PRODUCES on topic "payout-events". */
public class PayoutEvent {

    public static final String TYPE_COMPLETED = "PAYOUT_COMPLETED";
    public static final String TYPE_FAILED = "PAYOUT_FAILED";

    private String eventId;
    private String type;
    private Long settlementId;
    private Long payoutId;
    private BigDecimal amount;
    private String currency;
    private String reason;
    private Instant timestamp;

    public PayoutEvent() {}

    public PayoutEvent(String eventId, String type, Long settlementId, Long payoutId,
                        BigDecimal amount, String currency, String reason, Instant timestamp) {
        this.eventId = eventId;
        this.type = type;
        this.settlementId = settlementId;
        this.payoutId = payoutId;
        this.amount = amount;
        this.currency = currency;
        this.reason = reason;
        this.timestamp = timestamp;
    }

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public Long getSettlementId() { return settlementId; }
    public void setSettlementId(Long settlementId) { this.settlementId = settlementId; }
    public Long getPayoutId() { return payoutId; }
    public void setPayoutId(Long payoutId) { this.payoutId = payoutId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
}
