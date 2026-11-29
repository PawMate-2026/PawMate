package com.pawmate.wallet.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** POST /api/members/me/wallet/charge 요청 */
public record ChargeRequest(
        @NotNull(message = "amount는 필수입니다.")
        @Min(value = 1, message = "충전 금액은 1원 이상 1,000,000원 이하여야 합니다.")
        @Max(value = 1_000_000, message = "충전 금액은 1원 이상 1,000,000원 이하여야 합니다.")
        Integer amount
) {
}
