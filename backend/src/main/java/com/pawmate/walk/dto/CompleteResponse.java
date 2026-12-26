package com.pawmate.walk.dto;

import com.pawmate.walk.entity.PaymentStatus;
import com.pawmate.walk.entity.WalkStatus;
import java.time.LocalDateTime;

/** POST /api/walks/{walkId}/complete 응답 */
public record CompleteResponse(Long walkId, WalkStatus walkStatus, PaymentStatus paymentStatus,
                               LocalDateTime completedAt) {
}
