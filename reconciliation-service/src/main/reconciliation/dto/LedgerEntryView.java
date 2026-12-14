package in.codekerdos.reconciliation.dto;

import java.math.BigDecimal;
import java.time.Instant;

/** Local read-only copy of ledger-service's LedgerEntryResponse shape. */
public record LedgerEntryView(
        Long id,
        Long settlementId,
        String payerId,
        String payeeId,
        BigDecimal amount,
        String currency,
        String status,
        Instant createdAt,
        Instant updatedAt
) {}
