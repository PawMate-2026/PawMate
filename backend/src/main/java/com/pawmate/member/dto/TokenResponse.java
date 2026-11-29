package com.pawmate.member.dto;

/** POST /api/auth/refresh 응답 */
public record TokenResponse(String accessToken, String refreshToken) {
}
