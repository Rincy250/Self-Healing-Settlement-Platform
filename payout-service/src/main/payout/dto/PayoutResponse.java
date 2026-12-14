package in.codekerdos.payout.dto;

import in.codekerdos.payout.entity.Payout;
import in.codekerdos.payout.entity.PayoutStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record PayoutResponse(
        Long id,
        Long settlementId,
        String payeeId,
        BigDecimal amount,
        String currency,
        String externalRail,
        PayoutStatus status,
        String failureReason,
        Instant createdAt,
        Instant updatedAt
) {
    public static PayoutResponse from(Payout p) {
        return new PayoutResponse(p.getId(), p.getSettlementId(), p.getPayeeId(), p.getAmount(), p.getCurrency(),
                p.getExternalRail(), p.getStatus(), p.getFailureReason(), p.getCreatedAt(), p.getUpdatedAt());
    }
}
