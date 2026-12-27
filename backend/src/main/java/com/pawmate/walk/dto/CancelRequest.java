package com.pawmate.walk.dto;

import jakarta.validation.constraints.Size;

/** POST /api/walks/{walkId}/cancel 요청. 바디 전체를 생략해도 된다. */
public record CancelRequest(
        @Size(max = 255, message = "취소 사유는 255자 이하여야 합니다.")
        String cancelReason
) {
}
