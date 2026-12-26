package com.pawmate.reservation.dto;

import com.pawmate.common.price.PriceDetail;
import com.pawmate.walk.entity.PaymentStatus;
import com.pawmate.walk.entity.WalkStatus;
import java.time.LocalDateTime;

/**
 * POST /api/chat-rooms/{roomId}/confirm 응답.
 * price - (base + weight + night) 가 0보다 크면 견주가 계산 금액에 더 얹어 확정한 금액이다.
 */
public record ConfirmResponse(
        Long reservationId,
        Long walkId,
        Long postId,
        Long roomId,
        WalkStatus walkStatus,
        PaymentStatus paymentStatus,
        int price,
        PriceDetail priceDetail,
        LocalDateTime walkAt,
        LocalDateTime walkEndAt,
        int balance
) {
}
