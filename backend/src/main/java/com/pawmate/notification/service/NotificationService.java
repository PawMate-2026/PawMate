package com.pawmate.notification.service;

import com.pawmate.common.exception.ApiException;
import com.pawmate.member.entity.Member;
import com.pawmate.member.entity.MemberStatus;
import com.pawmate.member.repository.MemberRepository;
import com.pawmate.notification.dto.NotificationPageResponse;
import com.pawmate.notification.entity.Notification;
import com.pawmate.notification.entity.NotificationRefType;
import com.pawmate.notification.entity.NotificationType;
import com.pawmate.notification.push.NotificationCreatedEvent;
import com.pawmate.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 알림 서비스.
 *
 * [다른 기능이 부르는 것] notify
 *   채팅(새 메시지), 산책(상태 변경)에서 "이 회원에게 알림 보내 줘"라고 부르는 입구.
 *   앱 안 알림을 저장하고, 저장이 확정되면 푸시(FCM)도 보낸다.
 *
 * [회원이 쓰는 API] getMyNotifications(목록), markRead(읽음 처리)
 */
@Service
@RequiredArgsConstructor
public class NotificationService {

    private static final int MAX_PAGE_SIZE = 100;

    private final NotificationRepository notificationRepository;
    private final MemberRepository memberRepository;
    private final ApplicationEventPublisher eventPublisher;

    /**
     * 알림 보내기 (채팅·산책 서비스에서 부름).
     * 사용 예: notificationService.notify(helperId, NotificationType.WALK_STATUS,
     *                                     "산책이 확정됐어요.", NotificationRefType.WALK, walkId);
     *
     * 부르는 쪽 트랜잭션 안에서 같이 저장된다. 그래서 부르는 쪽이 실패해서 취소되면 알림도 같이 취소된다.
     */
    @Transactional
    public void notify(Long receiverId, NotificationType type, String message,
                       NotificationRefType refType, Long refId) {
        // 1. 받는 회원 조회 (없거나 탈퇴한 회원이면 조용히 끝: 알림 때문에 채팅·산책이 실패하면 안 됨)
        Member receiver = memberRepository.findById(receiverId)
                .filter(m -> m.getStatus() == MemberStatus.ACTIVE)
                .orElse(null);
        if (receiver == null) {
            return;
        }

        // 2. 알림 설정이 꺼져 있으면 만들지 않는다. (앱 안 알림, 푸시 둘 다)
        if (!isTurnedOn(receiver, type)) {
            return;
        }

        // 3. 앱 안 알림 저장
        Notification notification = notificationRepository.save(Notification.builder()
                .member(receiver)
                .type(type)
                .message(message)
                .refType(refType)
                .refId(refId)
                .build());

        // 4. "저장했어요" 소식 발행
        //  > 푸시는 여기서 바로 보내지 않는다. 트랜잭션이 끝까지 성공(커밋)한 뒤에
        //    NotificationPushListener가 보낸다. 중간에 실패해서 취소되면 푸시도 안 나간다.
        eventPublisher.publishEvent(new NotificationCreatedEvent(
                notification.getId(), receiverId, type, message, refType, refId));
    }

    /** 내 알림 목록 (최신순) */
    @Transactional(readOnly = true)
    public NotificationPageResponse getMyNotifications(Long memberId, int page, int size) {
        // 1. 페이지 값 확인
        if (page < 0 || size < 1 || size > MAX_PAGE_SIZE) {
            throw ApiException.badRequest("page는 0 이상, size는 1 이상 " + MAX_PAGE_SIZE + " 이하여야 합니다.");
        }

        // 2. 최신순 (같은 시각이면 번호가 큰 것 먼저)
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt", "id"));
        Page<Notification> result = notificationRepository.findByMemberId(memberId, pageable);

        // 3. 종 아이콘 숫자: 이 페이지가 아니라 내 알림 전체에서 안 읽은 개수
        long unreadCount = notificationRepository.countByMemberIdAndReadFalse(memberId);

        return NotificationPageResponse.from(result, unreadCount);
    }

    /** 알림 읽음 처리 */
    @Transactional
    public void markRead(Long memberId, Long notificationId) {
        // 1. 알림 조회
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> ApiException.notFound("없는 알림입니다."));

        // 2. 내 알림인지 확인
        if (!notification.getMember().getId().equals(memberId)) {
            throw ApiException.forbidden("내 알림만 읽음 처리할 수 있습니다.");
        }

        // 3. 읽음으로 바꾸기 (이미 읽었어도 그냥 성공. 변경 감지로 트랜잭션 끝날 때 UPDATE)
        notification.markRead();
    }

    /** 알림 종류별 설정 확인 (CHAT → 채팅 알림 설정, WALK_STATUS → 산책 상태 알림 설정) */
    private boolean isTurnedOn(Member receiver, NotificationType type) {
        return switch (type) {
            case CHAT -> receiver.isChatNotification();
            case WALK_STATUS -> receiver.isWalkStatusNotification();
        };
    }
}
