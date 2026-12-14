package in.codekerdos.settlement.event;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Local copy of the event this service CONSUMES from topic "ledger-events"
 * (produced by ledger-service), and also the shape used when settlement
 * publishes LEDGER_REVERSAL_REQUESTED back onto the same topic to kick off
 * compensation.
 */
public class LedgerEvent {

    public static final String TYPE_POSTED = "LEDGER_POSTED";
    public static final String TYPE_REVERSED = "LEDGER_REVERSED";
    public static final String TYPE_REVERSAL_REQUESTED = "LEDGER_REVERSAL_REQUESTED";

    private String eventId;
    private String type;
    private Long settlementId;
    private Long ledgerEntryId;
    private BigDecimal amount;
    private String currency;
    private Instant timestamp;

    public LedgerEvent() {}

    public LedgerEvent(String eventId, String type, Long settlementId, Long ledgerEntryId,
                        BigDecimal amount, String currency, Instant timestamp) {
        this.eventId = eventId;
        this.type = type;
        this.settlementId = settlementId;
        this.ledgerEntryId = ledgerEntryId;
        this.amount = amount;
        this.currency = currency;
        this.timestamp = timestamp;
    }

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public Long getSettlementId() { return settlementId; }
    public void setSettlementId(Long settlementId) { this.settlementId = settlementId; }
    public Long getLedgerEntryId() { return ledgerEntryId; }
    public void setLedgerEntryId(Long ledgerEntryId) { this.ledgerEntryId = ledgerEntryId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
}
