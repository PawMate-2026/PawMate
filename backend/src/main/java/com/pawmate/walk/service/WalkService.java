package com.pawmate.walk.service;

import com.pawmate.common.exception.ApiException;
import com.pawmate.member.entity.Member;
import com.pawmate.member.repository.MemberRepository;
import com.pawmate.notification.entity.NotificationRefType;
import com.pawmate.notification.entity.NotificationType;
import com.pawmate.notification.service.NotificationService;
import com.pawmate.post.entity.Post;
import com.pawmate.reservation.entity.Reservation;
import com.pawmate.wallet.service.WalletService;
import com.pawmate.walk.dto.CancelResponse;
import com.pawmate.walk.dto.CompleteResponse;
import com.pawmate.walk.dto.WalkDetailResponse;
import com.pawmate.walk.dto.WalkMemberResponse;
import com.pawmate.walk.dto.WalkStatusResponse;
import com.pawmate.walk.entity.Walk;
import com.pawmate.walk.entity.WalkStatus;
import com.pawmate.walk.repository.WalkRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 산책 상태 조회·변경·완료(정산)·취소(환불).
 *
 * 상태를 바꾸는 메서드는 먼저 산책 행을 잠근다(SELECT ... FOR UPDATE).
 * 그래서 "도우미가 시작을 누르는 순간 견주가 취소" 같은 동시 요청도 한 건만 성공한다.
 * 잠그는 순서는 산책 → 글 → 회원 이다. (예약 확정의 글 → 반려견 → 회원 순서와 겹치지 않는다)
 */
@Service
@RequiredArgsConstructor
public class WalkService {

    /** 산책 시작은 확정 시작 시각의 이 시간(분) 전부터 누를 수 있다. */
    private static final int START_EARLY_MINUTES = 30;

    /** 도우미가 완료를 요청한 뒤 견주가 확인하지 않으면 이 시간(시간) 뒤에 자동으로 확인된 것으로 본다. */
    public static final int AUTO_COMPLETE_HOURS = 24;

    private final WalkRepository walkRepository;
    private final MemberRepository memberRepository;
    private final WalletService walletService;
    private final NotificationService notificationService;
    private final EntityManager em;

    /** 산책 상태 조회 (견주와 도우미만) */
    @Transactional(readOnly = true)
    public WalkDetailResponse get(Long walkId, Long memberId) {
        Walk walk = walkRepository.findDetailById(walkId)
                .orElseThrow(() -> ApiException.notFound("산책을 찾을 수 없습니다."));
        Reservation r = walk.getReservation();
        if (!isParticipant(r, memberId)) {
            throw ApiException.forbidden("내 산책이 아닙니다.");
        }
        Post post = r.getPost();
        return new WalkDetailResponse(
                walk.getId(), post.getId(), walk.getWalkStatus(), walk.getPaymentStatus(),
                new WalkMemberResponse(r.getOwner().getId(), r.getOwner().getNickname()),
                new WalkMemberResponse(r.getHelper().getId(), r.getHelper().getNickname()),
                post.getAddress(), post.getLatitude(), post.getLongitude(),
                r.getPrice(), r.getWalkAt(), r.getWalkEndAt(),
                walk.getMatchedAt(), walk.getStartedAt(), walk.getCompleteRequestedAt(),
                walk.getCompletedAt(), walk.getCanceledAt(),
                walk.getCanceledBy() == null ? null : walk.getCanceledBy().getId(),
                walk.getCancelReason());
    }

    /** 산책 상태 변경 (도우미만): MATCHED → WALKING → WAITING_CONFIRM */
    @Transactional
    public WalkStatusResponse changeStatus(Long walkId, Long memberId, WalkStatus target) {
        Walk walk = lockWalk(walkId);
        Reservation r = walk.getReservation();
        if (!isParticipant(r, memberId)) {
            throw ApiException.forbidden("내 산책이 아닙니다.");
        }
        if (!r.getHelper().getId().equals(memberId)) {
            throw ApiException.forbidden("이 산책의 도우미만 상태를 바꿀 수 있습니다.");
        }

        LocalDateTime now = LocalDateTime.now();
        if (target == WalkStatus.WALKING) {
            if (walk.getWalkStatus() != WalkStatus.MATCHED) {
                throw ApiException.badRequest("산책 시작은 확정된(MATCHED) 산책에서만 할 수 있습니다.");
            }
            if (now.isBefore(r.getWalkAt().minusMinutes(START_EARLY_MINUTES))) {
                throw ApiException.badRequest("산책 시작은 확정 시각 " + START_EARLY_MINUTES + "분 전부터 가능합니다.");
            }
            if (now.isAfter(r.getWalkEndAt())) {
                throw ApiException.badRequest("확정된 종료 시각이 지나 산책을 시작할 수 없습니다.");
            }
            walk.start(now);
            sendNotice(r.getOwner().getId(), "산책이 시작됐어요.", walk);
        } else if (target == WalkStatus.WAITING_CONFIRM) {
            if (walk.getWalkStatus() != WalkStatus.WALKING) {
                throw ApiException.badRequest("완료 요청은 산책 중(WALKING)일 때만 할 수 있습니다.");
            }
            walk.requestComplete(now);
            sendNotice(r.getOwner().getId(),
                    "산책이 끝났어요. 확인해 주세요. " + AUTO_COMPLETE_HOURS + "시간 안에 확인하지 않으면 자동으로 확인돼요.", walk);
        } else {
            throw ApiException.badRequest("walkStatus는 WALKING 또는 WAITING_CONFIRM만 보낼 수 있습니다.");
        }
        return new WalkStatusResponse(walk.getId(), walk.getWalkStatus(), now);
    }

    /** 산책 완료 확인 (견주만): 보관된 금액을 도우미에게 지급하고 DONE */
    @Transactional
    public CompleteResponse complete(Long walkId, Long memberId) {
        Walk walk = lockWalk(walkId);
        Reservation r = walk.getReservation();
        if (!isParticipant(r, memberId)) {
            throw ApiException.forbidden("내 산책이 아닙니다.");
        }
        if (!r.getOwner().getId().equals(memberId)) {
            throw ApiException.forbidden("이 산책의 견주만 완료를 확인할 수 있습니다.");
        }
        if (walk.getWalkStatus() != WalkStatus.WAITING_CONFIRM) {
            throw ApiException.badRequest("도우미의 완료 요청(WAITING_CONFIRM)이 있을 때만 확인할 수 있습니다.");
        }
        LocalDateTime now = LocalDateTime.now();
        settle(walk, now);
        sendNotice(r.getHelper().getId(), "산책이 완료되어 " + r.getPrice() + "원이 입금됐어요.", walk);
        return new CompleteResponse(walk.getId(), walk.getWalkStatus(), walk.getPaymentStatus(), walk.getCompletedAt());
    }

    /**
     * 지급 처리: 도우미 잔액에 최종 금액을 넣고 DONE으로 바꾼다.
     * 견주가 확인하는 경우와, 24시간 뒤 자동 확정하는 경우(스케줄러) 모두 이 메서드를 쓴다.
     * 호출하는 쪽이 산책 행을 이미 잠가 두어야 한다.
     */
    @Transactional
    public void settle(Walk walk, LocalDateTime now) {
        Reservation r = walk.getReservation();
        Member helper = memberRepository.findByIdForUpdate(r.getHelper().getId())
                .orElseThrow(() -> ApiException.notFound("회원을 찾을 수 없습니다."));
        walletService.pay(helper, walk, r.getPrice());
        walk.complete(now);
    }

    /**
     * 24시간 자동 확정 (스케줄러가 부른다). 견주가 이미 확인했거나 취소됐으면 아무것도 하지 않는다.
     * @return 이번에 실제로 자동 확정했으면 true
     */
    @Transactional
    public boolean autoComplete(Long walkId) {
        Walk walk = lockWalk(walkId);
        LocalDateTime now = LocalDateTime.now();
        if (walk.getWalkStatus() != WalkStatus.WAITING_CONFIRM
                || walk.getCompleteRequestedAt() == null
                || walk.getCompleteRequestedAt().plusHours(AUTO_COMPLETE_HOURS).isAfter(now)) {
            return false;
        }
        Reservation r = walk.getReservation();
        settle(walk, now);
        sendNotice(r.getHelper().getId(), AUTO_COMPLETE_HOURS + "시간이 지나 자동으로 확인되어 " + r.getPrice() + "원이 입금됐어요.", walk);
        sendNotice(r.getOwner().getId(), AUTO_COMPLETE_HOURS + "시간 동안 확인하지 않아 산책이 자동으로 확인됐어요.", walk);
        return true;
    }

    /** 산책 취소 (견주, 도우미 모두 가능): 산책 시작 전(MATCHED)에만. 전액 환불, 글은 CLOSED */
    @Transactional
    public CancelResponse cancel(Long walkId, Long memberId, String cancelReason) {
        Walk walk = lockWalk(walkId);
        Reservation r = walk.getReservation();
        if (!isParticipant(r, memberId)) {
            throw ApiException.forbidden("내 산책이 아닙니다.");
        }
        if (walk.getWalkStatus() != WalkStatus.MATCHED) {
            throw ApiException.badRequest("산책 시작 전(MATCHED)에만 취소할 수 있습니다.");
        }

        // 잠금 순서: 산책(위에서 잠금) → 글 → 회원
        Post post = em.find(Post.class, r.getPost().getId(), LockModeType.PESSIMISTIC_WRITE);
        Member owner = memberRepository.findByIdForUpdate(r.getOwner().getId())
                .orElseThrow(() -> ApiException.notFound("회원을 찾을 수 없습니다."));
        Member canceledBy = r.getOwner().getId().equals(memberId) ? owner : r.getHelper();

        LocalDateTime now = LocalDateTime.now();
        String reason = (cancelReason == null || cancelReason.isBlank()) ? null : cancelReason.strip();

        walletService.refund(owner, walk, r.getPrice());
        walk.cancel(canceledBy, reason, now);
        r.cancel();
        post.markClosed();
        Long otherId = r.getOwner().getId().equals(memberId) ? r.getHelper().getId() : r.getOwner().getId();
        sendNotice(otherId, "산책이 취소됐어요." + (reason == null ? "" : " (사유: " + reason + ")"), walk);

        return new CancelResponse(walk.getId(), walk.getWalkStatus(), walk.getPaymentStatus(), walk.getCanceledAt());
    }

    private void sendNotice(Long receiverId, String message, Walk walk) {
        notificationService.notify(receiverId, NotificationType.WALK_STATUS, message,
                NotificationRefType.WALK, walk.getId());
    }

    private Walk lockWalk(Long walkId) {
        return walkRepository.findByIdForUpdate(walkId)
                .orElseThrow(() -> ApiException.notFound("산책을 찾을 수 없습니다."));
    }

    private boolean isParticipant(Reservation r, Long memberId) {
        return r.getOwner().getId().equals(memberId) || r.getHelper().getId().equals(memberId);
    }
}
