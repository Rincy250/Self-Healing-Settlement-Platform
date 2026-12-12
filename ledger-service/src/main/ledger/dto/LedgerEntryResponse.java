package in.codekerdos.ledger.dto;

import in.codekerdos.ledger.entity.LedgerEntry;
import in.codekerdos.ledger.entity.LedgerEntryStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record LedgerEntryResponse(
        Long id,
        Long settlementId,
        String payerId,
        String payeeId,
        BigDecimal amount,
        String currency,
        LedgerEntryStatus status,
        Instant createdAt,
        Instant updatedAt
) {
    public static LedgerEntryResponse from(LedgerEntry e) {
        return new LedgerEntryResponse(e.getId(), e.getSettlementId(), e.getPayerId(), e.getPayeeId(),
                e.getAmount(), e.getCurrency(), e.getStatus(), e.getCreatedAt(), e.getUpdatedAt());
    }
}
