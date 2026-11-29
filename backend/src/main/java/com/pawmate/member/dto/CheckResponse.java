package com.pawmate.member.dto;

/** GET /api/auth/check 응답. false면 이미 쓰는 값. */
public record CheckResponse(Boolean available) {
}
