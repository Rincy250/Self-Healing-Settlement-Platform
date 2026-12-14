package in.codekerdos.settlement.entity;

/**
 * Saga state for a settlement.
 * PENDING             — created, SETTLEMENT_INITIATED outbox event recorded, waiting on ledger+payout.
 * COMPLETED           — ledger posted AND payout completed (happy path terminal state).
 * FAILED_COMPENSATED  — payout failed, ledger reversal requested and applied (compensation terminal state).
 */
public enum SettlementStatus {
    PENDING,
    COMPLETED,
    FAILED_COMPENSATED
}
