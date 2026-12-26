package com.pawmate.walk.dto;

import com.pawmate.walk.entity.WalkStatus;
import java.time.LocalDateTime;

/** PATCH /api/walks/{walkId}/status 응답 */
public record WalkStatusResponse(Long walkId, WalkStatus walkStatus, LocalDateTime updatedAt) {
}
