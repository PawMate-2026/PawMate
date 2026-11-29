package com.pawmate.member.dto;

import jakarta.validation.constraints.NotBlank;

/** POST /api/auth/refresh, POST /api/auth/logout 요청 (둘 다 refreshToken 하나만 받음) */
public record RefreshTokenRequest(
        @NotBlank(message = "refreshToken은 필수입니다.")
        String refreshToken
) {
}
