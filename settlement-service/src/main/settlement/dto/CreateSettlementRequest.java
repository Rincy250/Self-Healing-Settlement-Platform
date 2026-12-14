package in.codekerdos.settlement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CreateSettlementRequest(
        @NotBlank String payerId,
        @NotBlank String payeeId,
        @NotNull @Positive BigDecimal amount,
        @NotBlank String currency
) {}
