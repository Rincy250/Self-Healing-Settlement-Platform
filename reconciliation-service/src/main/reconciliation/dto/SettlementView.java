package in.codekerdos.reconciliation.dto;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Local read-only copy of settlement-service's SettlementResponse shape —
 * deserialization target for GET http://settlement-service/settlements.
 */
public record SettlementView(
        Long id,
        String payerId,
        String payeeId,
        BigDecimal amount,
        String currency,
        String status,
        int retryCount,
        Instant createdAt,
        Instant updatedAt
) {}
