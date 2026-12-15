package com.pawmate.notification.push;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.BatchResponse;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.MessagingErrorCode;
import com.google.firebase.messaging.MulticastMessage;
import com.google.firebase.messaging.SendResponse;
import com.pawmate.member.entity.DeviceToken;
import com.pawmate.member.repository.DeviceTokenRepository;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * FCM 푸시 보내기 (구글 우체국에 편지 맡기기).
 *
 * 키 파일(pawmate.fcm.credentials-path)이 없으면 푸시를 끈 채로 서버가 켜진다.
 *  > 팀원 대부분은 키가 없으니까, 키가 없다고 서버가 안 켜지면 안 된다.
 *  > 키는 공개 저장소에 올리면 안 돼서 각자 application-local.yaml에 경로만 적는다.
 */
@Slf4j
@Component
public class FcmPushSender {

    private static final String TITLE = "PawMate";

    private final DeviceTokenRepository deviceTokenRepository;
    private final FirebaseMessaging messaging;   // null이면 푸시 꺼짐

    public FcmPushSender(DeviceTokenRepository deviceTokenRepository,
                         @Value("${pawmate.fcm.credentials-path:}") String credentialsPath) {
        this.deviceTokenRepository = deviceTokenRepository;
        this.messaging = connect(credentialsPath);
    }

    /**
     * 회원의 모든 기기로 푸시 보내기.
     * REQUIRES_NEW: 알림 저장 트랜잭션이 이미 끝난(커밋된) 뒤에 불려서, 토큰 정리를 위한 새 트랜잭션을 연다.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void send(Long receiverId, String body, Map<String, String> data) {
        // 1. 푸시가 꺼져 있으면 끝
        if (messaging == null) {
            return;
        }

        // 2. 받는 회원의 기기 토큰 (없으면 보낼 곳이 없으니 끝)
        List<String> tokens = deviceTokenRepository.findAllByMemberId(receiverId).stream()
                .map(DeviceToken::getToken)
                .toList();
        if (tokens.isEmpty()) {
            return;
        }

        // 3. 편지 만들기: 화면에 보일 제목·내용 + 눌렀을 때 이동할 정보(data)
        MulticastMessage message = MulticastMessage.builder()
                .addAllTokens(tokens)
                .setNotification(com.google.firebase.messaging.Notification.builder()
                        .setTitle(TITLE)
                        .setBody(body)
                        .build())
                .putAllData(data)
                .build();

        // 4. 보내고, "없는 기기"라고 돌아온 토큰은 지우기
        //  > 응답은 보낸 토큰 순서대로 온다. 그래서 i번째 응답 = i번째 토큰.
        try {
            BatchResponse response = messaging.sendEachForMulticast(message);
            List<String> deadTokens = new ArrayList<>();
            for (int i = 0; i < tokens.size(); i++) {
                SendResponse result = response.getResponses().get(i);
                if (!result.isSuccessful() && isDeadToken(result.getException())) {
                    deadTokens.add(tokens.get(i));
                }
            }
            if (!deadTokens.isEmpty()) {
                deviceTokenRepository.deleteAllByTokenIn(deadTokens);
                log.info("[알림] 더 이상 쓰지 않는 기기 토큰 {}개를 지웠습니다.", deadTokens.size());
            }
        } catch (FirebaseMessagingException e) {
            // 푸시가 실패해도 앱 안 알림은 이미 저장돼 있으니 로그만 남긴다.
            log.warn("[알림] 푸시 전송 실패 (회원 {}): {}", receiverId, e.getMessage());
        }
    }

    /** 앱을 지웠거나 알림 권한을 끈 기기 등, 다시 보내도 소용없는 토큰인지 */
    private static boolean isDeadToken(FirebaseMessagingException e) {
        if (e == null) {
            return false;
        }
        MessagingErrorCode code = e.getMessagingErrorCode();
        return code == MessagingErrorCode.UNREGISTERED || code == MessagingErrorCode.SENDER_ID_MISMATCH;
    }

    /** 키 파일로 Firebase에 연결. 실패하면 null(푸시 꺼짐)을 돌려주고 서버는 그대로 켜진다. */
    private static FirebaseMessaging connect(String credentialsPath) {
        if (credentialsPath == null || credentialsPath.isBlank()) {
            log.warn("[알림] pawmate.fcm.credentials-path가 비어 있어 푸시(FCM)를 보내지 않습니다. 앱 안 알림만 저장합니다.");
            return null;
        }
        try (InputStream key = new FileInputStream(credentialsPath)) {
            // 개발 중 서버가 자동 재시작(devtools)되면 이미 연결돼 있을 수 있어서 있으면 그걸 쓴다.
            FirebaseApp app = FirebaseApp.getApps().isEmpty()
                    ? FirebaseApp.initializeApp(FirebaseOptions.builder()
                            .setCredentials(GoogleCredentials.fromStream(key))
                            .build())
                    : FirebaseApp.getInstance();
            log.info("[알림] Firebase 연결 완료 (프로젝트: {})", app.getOptions().getProjectId());
            return FirebaseMessaging.getInstance(app);
        } catch (IOException | RuntimeException e) {
            log.error("[알림] Firebase 키 파일을 읽지 못해 푸시를 끕니다. 경로를 확인하세요: {}", credentialsPath, e);
            return null;
        }
    }
}
