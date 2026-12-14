package in.codekerdos.reconciliation.dto;

import java.math.BigDecimal;
import java.time.Instant;

/** Local read-only copy of payout-service's PayoutResponse shape. */
public record PayoutView(
        Long id,
        Long settlementId,
        String payeeId,
        BigDecimal amount,
        String currency,
        String externalRail,
        String status,
        String failureReason,
        Instant createdAt,
        Instant updatedAt
) {}
