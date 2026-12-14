package in.codekerdos.reconciliation.event;

/** Topic names are a fixed contract across all 6 services — do not rename. */
public final class KafkaTopics {
    public static final String SIGNAL_EVENTS = "signal-events";

    private KafkaTopics() {}
}
