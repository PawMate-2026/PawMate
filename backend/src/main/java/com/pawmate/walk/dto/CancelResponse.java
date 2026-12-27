package com.pawmate.walk.dto;

import com.pawmate.walk.entity.PaymentStatus;
import com.pawmate.walk.entity.WalkStatus;
import java.time.LocalDateTime;

/** POST /api/walks/{walkId}/cancel 응답 */
public record CancelResponse(Long walkId, WalkStatus walkStatus, PaymentStatus paymentStatus,
                             LocalDateTime canceledAt) {
}
