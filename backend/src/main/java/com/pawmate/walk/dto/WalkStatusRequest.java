package com.pawmate.walk.dto;

import com.pawmate.walk.entity.WalkStatus;
import jakarta.validation.constraints.NotNull;

/** PATCH /api/walks/{walkId}/status 요청. walkStatus는 WALKING 또는 WAITING_CONFIRM만 가능 */
public record WalkStatusRequest(
        @NotNull(message = "walkStatus는 필수입니다.")
        WalkStatus walkStatus
) {
}
