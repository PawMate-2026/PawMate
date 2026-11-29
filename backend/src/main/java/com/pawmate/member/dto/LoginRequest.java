package com.pawmate.member.dto;

import jakarta.validation.constraints.NotBlank;

/** POST /api/auth/login 요청 */
public record LoginRequest(
        @NotBlank(message = "이메일은 필수입니다.")
        String email,

        @NotBlank(message = "비밀번호는 필수입니다.")
        String password
) {
}
