package com.pawmate.notification.push;

import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * 알림이 저장되면 푸시를 보낸다.
 *
 * AFTER_COMMIT: 알림 저장(과 그걸 부른 채팅·산책 처리)이 DB에 끝까지 성공한 뒤에만 실행된다.
 *  > 예: 산책 확정 중간에 잔액 부족으로 취소되면, "확정됐어요" 푸시가 나가면 안 되니까.
 * fallbackExecution: 트랜잭션 밖에서 알림을 만든 경우에도 실행되게 한다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationPushListener {

    private final FcmPushSender pushSender;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onNotificationCreated(NotificationCreatedEvent event) {
        try {
            pushSender.send(event.receiverId(), event.message(), clickData(event));
        } catch (RuntimeException e) {
            // 푸시 문제로 다른 기능이 실패하면 안 된다. 로그만 남긴다.
            log.warn("[알림] 푸시 처리 중 오류 (알림 {}): {}", event.notificationId(), e.getMessage());
        }
    }

    /** 프론트가 푸시를 눌렀을 때 어느 화면으로 갈지 정하는 값 (FCM data는 문자열만 가능) */
    private static Map<String, String> clickData(NotificationCreatedEvent event) {
        Map<String, String> data = new HashMap<>();
        data.put("notificationId", String.valueOf(event.notificationId()));
        data.put("type", event.type().name());
        if (event.refType() != null) {
            data.put("refType", event.refType().name());
        }
        if (event.refId() != null) {
            data.put("refId", String.valueOf(event.refId()));
        }
        return data;
    }
}
