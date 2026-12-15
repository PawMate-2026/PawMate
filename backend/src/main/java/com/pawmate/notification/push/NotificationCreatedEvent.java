package com.pawmate.notification.push;

import com.pawmate.notification.entity.NotificationRefType;
import com.pawmate.notification.entity.NotificationType;

/**
 * "알림이 하나 저장됐어요" 소식.
 * NotificationService가 저장한 뒤 발행하고, NotificationPushListener가 받아서 푸시를 보낸다.
 */
public record NotificationCreatedEvent(
        Long notificationId,
        Long receiverId,
        NotificationType type,
        String message,
        NotificationRefType refType,
        Long refId
) {
}
