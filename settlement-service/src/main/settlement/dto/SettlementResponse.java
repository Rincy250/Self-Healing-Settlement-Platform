package in.codekerdos.settlement.dto;

import in.codekerdos.settlement.entity.Settlement;
import in.codekerdos.settlement.entity.SettlementStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record SettlementResponse(
        Long id,
        String payerId,
        String payeeId,
        BigDecimal amount,
        String currency,
        SettlementStatus status,
        int retryCount,
        Instant createdAt,
        Instant updatedAt
) {
    public static SettlementResponse from(Settlement s) {
        return new SettlementResponse(s.getId(), s.getPayerId(), s.getPayeeId(), s.getAmount(),
                s.getCurrency(), s.getStatus(), s.getRetryCount(), s.getCreatedAt(), s.getUpdatedAt());
    }
}
