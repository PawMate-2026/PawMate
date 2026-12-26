package com.pawmate.reservation.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * POST /api/chat-rooms/{roomId}/confirm 요청.
 * price는 계산 금액보다 더 주고 싶을 때만 보낸다. (서버 계산 금액 이상만 허용, 생략하면 계산 금액)
 */
public record ConfirmRequest(
        @Min(value = 1, message = "price는 1원 이상이어야 합니다.")
        Integer price,

        @NotNull(message = "walkAt은 필수입니다.")
        LocalDateTime walkAt,

        /** 생략하면 글의 소요 시간을 쓴다. */
        Integer durationMinutes,

        /** 도우미 글일 때만 필요. 견주 글이면 글에 연결된 반려견을 쓴다. */
        Long petId
) {
}
