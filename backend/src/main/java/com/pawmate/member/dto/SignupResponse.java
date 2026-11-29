package com.pawmate.member.dto;

/** POST /api/auth/signup 응답. 가입과 동시에 로그인되므로 토큰을 같이 준다. */
public record SignupResponse(
        Long memberId,
        String email,
        String nickname,
        Long petId,
        String accessToken,
        String refreshToken
) {
}
