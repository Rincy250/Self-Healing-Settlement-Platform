package in.codekerdos.settlement.event;

/** Topic names are a fixed contract across all 6 services — do not rename. */
public final class KafkaTopics {
    public static final String SETTLEMENT_EVENTS = "settlement-events";
    public static final String LEDGER_EVENTS = "ledger-events";
    public static final String PAYOUT_EVENTS = "payout-events";

    private KafkaTopics() {}
}
