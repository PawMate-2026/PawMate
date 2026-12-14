package com.pawmate.member.dto;

import jakarta.validation.constraints.NotBlank;

/** POST /api/members/me/withdrawal 요청 (본인 확인용 비밀번호) */
public record WithdrawalRequest(
        @NotBlank(message = "비밀번호는 필수입니다.")
        String password
) {
}
