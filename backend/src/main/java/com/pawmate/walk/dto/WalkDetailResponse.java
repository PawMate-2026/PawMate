package com.pawmate.walk.dto;

import com.pawmate.walk.entity.PaymentStatus;
import com.pawmate.walk.entity.WalkStatus;
import java.time.LocalDateTime;

/** GET /api/walks/{walkId} 응답 */
public record WalkDetailResponse(
        Long walkId,
        Long postId,
        WalkStatus walkStatus,
        PaymentStatus paymentStatus,
        WalkMemberResponse owner,
        WalkMemberResponse helper,
        String address,
        double latitude,
        double longitude,
        int price,
        LocalDateTime walkAt,
        LocalDateTime walkEndAt,
        LocalDateTime matchedAt,
        LocalDateTime startedAt,
        LocalDateTime completeRequestedAt,
        LocalDateTime completedAt,
        LocalDateTime canceledAt,
        Long canceledBy,
        String cancelReason
) {
}
