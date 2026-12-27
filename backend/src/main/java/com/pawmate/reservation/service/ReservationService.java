package com.pawmate.reservation.service;

import com.pawmate.chat.entity.ChatRoom;
import com.pawmate.chat.repository.ChatRoomRepository;
import com.pawmate.common.exception.ApiException;
import com.pawmate.common.price.PriceCalculator;
import com.pawmate.common.price.PriceDetail;
import com.pawmate.member.entity.Member;
import com.pawmate.member.repository.MemberRepository;
import com.pawmate.notification.entity.NotificationRefType;
import com.pawmate.notification.entity.NotificationType;
import com.pawmate.notification.service.NotificationService;
import com.pawmate.pet.entity.Pet;
import com.pawmate.post.entity.Post;
import com.pawmate.post.entity.PostStatus;
import com.pawmate.post.entity.PostType;
import com.pawmate.post.entity.PostVisibility;
import com.pawmate.reservation.dto.ConfirmRequest;
import com.pawmate.reservation.dto.ConfirmResponse;
import com.pawmate.reservation.entity.Reservation;
import com.pawmate.reservation.repository.ReservationRepository;
import com.pawmate.wallet.service.WalletService;
import com.pawmate.walk.entity.Walk;
import com.pawmate.walk.repository.WalkRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 예약 확정 (POST /api/chat-rooms/{roomId}/confirm).
 *
 * 한 트랜잭션 안에서 예약(reservation)과 산책(walk)을 만들고, 글 상태를 MATCHED로 바꾸고,
 * 견주 가상머니에서 최종 금액을 차감해 보관한다. 중간에 실패하면 전부 취소된다.
 *
 * 동시에 확정해도 안전하도록 행을 잠그는 순서는 항상 같다 (교착 방지, API.md 구현 규칙).
 *   글 → 반려견 → 회원(견주, 도우미를 member_id 작은 순서로)
 * 글을 잠근 뒤에야 상태를 확인하므로, 같은 글을 두 번 확정하면 두 번째는 "이미 확정된 글"로 거절된다.
 */
@Service
@RequiredArgsConstructor
public class ReservationService {

    private static final int MIN_DURATION = 10;
    private static final int MAX_DURATION = 180;
    private static final DateTimeFormatter NOTICE_TIME = DateTimeFormatter.ofPattern("M월 d일 HH:mm");

    private final ChatRoomRepository chatRoomRepository;
    private final ReservationRepository reservationRepository;
    private final WalkRepository walkRepository;
    private final MemberRepository memberRepository;
    private final WalletService walletService;
    private final NotificationService notificationService;
    private final EntityManager em;

    @Transactional
    public ConfirmResponse confirm(Long roomId, Long memberId, ConfirmRequest request) {
        // 1. 방과 역할 확인 (확정은 이 방에서 견주 역할인 사람만)
        ChatRoom room = chatRoomRepository.findById(roomId)
                .orElseThrow(() -> ApiException.notFound("채팅방을 찾을 수 없습니다."));
        Long ownerId = room.getOwner().getId();
        Long helperId = room.getHelper().getId();
        if (!ownerId.equals(memberId)) {
            if (helperId.equals(memberId)) {
                throw ApiException.forbidden("견주 역할인 사람만 확정할 수 있습니다.");
            }
            throw ApiException.forbidden("내 채팅방이 아닙니다.");
        }
        if (ownerId.equals(helperId)) {
            throw ApiException.badRequest("견주와 도우미가 같은 회원입니다.");
        }

        // 2. 글 잠금 → 상태 확인
        Post post = em.find(Post.class, room.getPost().getId(), LockModeType.PESSIMISTIC_WRITE);
        if (post == null) {
            throw ApiException.notFound("글을 찾을 수 없습니다.");
        }
        if (post.getVisibility() != PostVisibility.VISIBLE) {
            throw ApiException.badRequest("삭제되었거나 숨겨진 글입니다.");
        }
        if (post.getStatus() != PostStatus.OPEN) {
            throw ApiException.badRequest("이미 확정되었거나 마감된 글입니다.");
        }

        // 3. 반려견 잠금 (견주 글은 글의 반려견, 도우미 글은 요청의 petId)
        Long petId;
        if (post.getPostType() == PostType.OWNER_POST) {
            if (!post.getMember().getId().equals(ownerId)) {
                throw ApiException.badRequest("채팅방 정보가 글과 맞지 않습니다.");
            }
            petId = post.getPet() == null ? null : post.getPet().getId();
            if (petId == null) {
                throw ApiException.badRequest("글에 반려견 정보가 없습니다.");
            }
        } else {
            if (!post.getMember().getId().equals(helperId)) {
                throw ApiException.badRequest("채팅방 정보가 글과 맞지 않습니다.");
            }
            petId = request.petId();
            if (petId == null) {
                throw ApiException.badRequest("도우미 글을 확정할 때는 petId가 필요합니다.");
            }
        }
        Pet pet = em.find(Pet.class, petId, LockModeType.PESSIMISTIC_WRITE);
        if (pet == null) {
            throw ApiException.notFound("반려견을 찾을 수 없습니다.");
        }
        if (!pet.getMember().getId().equals(ownerId)) {
            throw ApiException.forbidden("내 반려견이 아닙니다.");
        }
        if (pet.isDeleted()) {
            throw ApiException.badRequest("삭제된 반려견입니다.");
        }

        // 4. 회원 잠금 (member_id 작은 순서)
        Member lowFirst = lockMember(Math.min(ownerId, helperId));
        Member highSecond = lockMember(Math.max(ownerId, helperId));
        Member owner = ownerId.equals(lowFirst.getId()) ? lowFirst : highSecond;
        Member helper = owner == lowFirst ? highSecond : lowFirst;
        if (!helper.isActive()) {
            throw ApiException.badRequest("상대방이 탈퇴한 회원입니다.");
        }

        // 5. 시간 규칙
        int duration = request.durationMinutes() != null ? request.durationMinutes() : post.getDurationMinutes();
        if (duration < MIN_DURATION || duration > MAX_DURATION) {
            throw ApiException.badRequest("소요 시간은 " + MIN_DURATION + "분 이상 " + MAX_DURATION + "분 이하여야 합니다.");
        }
        LocalDateTime walkAt = request.walkAt();
        LocalDateTime walkEndAt = walkAt.plusMinutes(duration);
        if (walkAt.isBefore(post.getWalkAt()) || walkEndAt.isAfter(post.getWalkUntil())) {
            throw ApiException.badRequest("산책은 글의 시간대 안에서 끝나야 합니다. (시작 시각 이후 소요 시간까지 포함)");
        }
        if (!walkAt.isAfter(LocalDateTime.now())) {
            throw ApiException.badRequest("시작 시각은 지금보다 이후여야 합니다.");
        }

        // 6. 금액: 서버가 계산하고, 견주는 그 이상으로만 올릴 수 있다
        PriceDetail priceDetail = PriceCalculator.calculate(duration, pet.getWeight(), walkAt);
        int calculated = priceDetail.total();
        int finalPrice = calculated;
        if (request.price() != null) {
            if (request.price() < calculated) {
                throw ApiException.badRequest("금액은 계산된 금액(" + calculated + "원) 이상이어야 합니다.");
            }
            finalPrice = request.price();
        }

        // 7. 시간 겹침 (도우미, 반려견 각각)
        if (reservationRepository.existsHelperOverlap(helperId, walkAt, walkEndAt)) {
            throw ApiException.conflict("이 도우미는 같은 시간에 이미 확정된 산책이 있습니다.");
        }
        if (reservationRepository.existsPetOverlap(petId, walkAt, walkEndAt)) {
            throw ApiException.conflict("이 반려견은 같은 시간에 이미 확정된 산책이 있습니다.");
        }

        // 8. 잔액 확인
        if (owner.getBalance() < finalPrice) {
            throw ApiException.badRequest("잔액이 부족합니다.");
        }

        // 9. 저장 + 보관 + 글 상태 변경
        Reservation reservation = reservationRepository.save(Reservation.builder()
                .room(room)
                .post(post)
                .owner(owner)
                .helper(helper)
                .pet(pet)
                .walkAt(walkAt)
                .walkEndAt(walkEndAt)
                .price(finalPrice)
                .build());
        Walk walk = walkRepository.save(Walk.builder().reservation(reservation).build());
        walletService.hold(owner, walk, finalPrice);
        post.markMatched();

        // 도우미에게 알림 (푸시는 이 트랜잭션이 커밋된 뒤에 나간다)
        notificationService.notify(helperId, NotificationType.WALK_STATUS,
                owner.getNickname() + "님과의 산책이 확정됐어요. (" + walkAt.format(NOTICE_TIME) + " 시작)",
                NotificationRefType.WALK, walk.getId());

        return new ConfirmResponse(
                reservation.getId(), walk.getId(), post.getId(), room.getId(),
                walk.getWalkStatus(), walk.getPaymentStatus(),
                finalPrice, priceDetail, walkAt, walkEndAt, owner.getBalance());
    }

    private Member lockMember(Long id) {
        return memberRepository.findByIdForUpdate(id)
                .orElseThrow(() -> ApiException.notFound("회원을 찾을 수 없습니다."));
    }
}
