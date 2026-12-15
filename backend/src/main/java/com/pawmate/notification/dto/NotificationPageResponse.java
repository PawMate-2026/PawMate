package com.pawmate.notification.dto;

import com.pawmate.notification.entity.Notification;
import java.util.List;
import org.springframework.data.domain.Page;

/** GET /api/notifications 응답 (안 읽은 개수 + 목록 + 페이지 정보) */
public record NotificationPageResponse(
        long unreadCount,
        List<NotificationResponse> content,
        int page,
        int size,
        long totalElements
) {
    // unreadCount는 지금 보고 있는 페이지가 아니라 "내 알림 전체"에서 안 읽은 개수다.
    public static NotificationPageResponse from(Page<Notification> result, long unreadCount) {
        return new NotificationPageResponse(
                unreadCount,
                result.getContent().stream().map(NotificationResponse::from).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements());
    }
}
