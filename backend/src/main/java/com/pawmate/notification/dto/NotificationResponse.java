package com.pawmate.notification.dto;

import com.pawmate.notification.entity.Notification;
import com.pawmate.notification.entity.NotificationRefType;
import com.pawmate.notification.entity.NotificationType;
import java.time.LocalDateTime;

/**
 * 알림 목록의 한 줄.
 * isRead는 명세서 이름 규칙대로 Boolean(래퍼 타입)으로 둔다. JSON 이름이 "isRead"로 나간다.
 */
public record NotificationResponse(
        Long notificationId,
        NotificationType type,
        String message,
        NotificationRefType refType,
        Long refId,
        Boolean isRead,
        LocalDateTime createdAt
) {
    public static NotificationResponse from(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getType(),
                notification.getMessage(),
                notification.getRefType(),
                notification.getRefId(),
                notification.isRead(),
                notification.getCreatedAt());
    }
}
