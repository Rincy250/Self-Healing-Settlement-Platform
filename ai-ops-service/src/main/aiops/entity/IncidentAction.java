package in.codekerdos.aiops.entity;

/**
 * AUTO_REMEDIATED — AI Ops decided the root cause was transient/recoverable
 *                    and itself called settlement-service /internal/retry or
 *                    payout-service /internal/reroute.
 * ESCALATED        — AI Ops could not safely auto-fix it (e.g. root cause is
 *                    a genuine amount mismatch that needs a human), so it
 *                    only persisted a generated summary for a human to read.
 */
public enum IncidentAction {
    AUTO_REMEDIATED,
    ESCALATED
}
