package com.pawmate.member.service;

import com.pawmate.common.exception.ApiException;
import com.pawmate.member.dto.MemberProfileResponse;
import com.pawmate.member.dto.MyProfileResponse;
import com.pawmate.member.dto.SettingsResponse;
import com.pawmate.member.dto.UpdateAccountRequest;
import com.pawmate.member.dto.UpdateProfileRequest;
import com.pawmate.member.dto.UpdateSettingsRequest;
import com.pawmate.member.entity.Member;
import com.pawmate.member.repository.DeviceTokenRepository;
import com.pawmate.member.repository.MemberRepository;
import com.pawmate.pet.repository.PetRepository;
import com.pawmate.post.repository.PostRepository;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 마이페이지 회원 정보: 내 프로필, 다른 회원 프로필, 알림 설정, 계정 정보(이메일·비밀번호), 탈퇴.
 *
 * [다른 기능에서 부를 메서드]
 *   getActiveMember(memberId): 탈퇴하지 않은 회원 조회 (없으면 404)
 *   isOwnerReady(memberId): 견주 프로필 완료 여부 (글 작성 조건)
 */
@Service
@RequiredArgsConstructor
public class MemberService {

    private static final int PASSWORD_MAX_BYTES = 72; // BCrypt 한계 (AuthService와 같음)

    private final MemberRepository memberRepository;
    private final PetRepository petRepository;
    private final PostRepository postRepository;
    private final DeviceTokenRepository deviceTokenRepository;
    private final RefreshTokenService refreshTokenService;
    private final PasswordEncoder passwordEncoder;

    /** 내 프로필 */
    @Transactional(readOnly = true)
    public MyProfileResponse getMe(Long memberId) {
        Member member = getActiveMember(memberId);
        return MyProfileResponse.of(member, isOwnerReady(memberId));
    }

    /** 프로필·활동지역 수정 (보낸 필드만 바꿈) */
    @Transactional
    public MyProfileResponse updateMe(Long memberId, UpdateProfileRequest request) {
        Member member = getActiveMember(memberId);

        if (request.nickname() != null) {
            String nickname = request.nickname().strip();
            if (nickname.length() < 2 || nickname.length() > 10) {
                throw ApiException.badRequest("닉네임은 2~10자여야 합니다.");
            }
            if (!nickname.equals(member.getNickname())
                    && memberRepository.existsByNicknameAndIdNot(nickname, memberId)) {
                throw ApiException.conflict("이미 사용 중인 닉네임입니다.");
            }
            member.changeNickname(nickname);
        }

        if (request.introduction() != null) {
            if (request.introduction().isBlank()) {
                throw ApiException.badRequest("자기소개는 빈 값으로 바꿀 수 없습니다.");
            }
            member.changeIntroduction(request.introduction().strip());
        }

        boolean hasLatitude = request.activeRegionLatitude() != null;
        boolean hasLongitude = request.activeRegionLongitude() != null;
        if (hasLatitude != hasLongitude) {
            throw ApiException.badRequest("활동지역 위도와 경도는 함께 보내야 합니다.");
        }
        if (request.activeRegion() != null) {
            if (request.activeRegion().isBlank()) {
                throw ApiException.badRequest("활동지역은 빈 값으로 바꿀 수 없습니다.");
            }
            if (!hasLatitude) {
                throw ApiException.badRequest("활동지역을 바꿀 때는 위도와 경도도 함께 보내야 합니다.");
            }
            member.changeActiveRegion(request.activeRegion().strip(),
                    request.activeRegionLatitude(), request.activeRegionLongitude());
        } else if (hasLatitude) {
            member.changeActiveRegionCoordinates(request.activeRegionLatitude(), request.activeRegionLongitude());
        }

        flushOrConflict("이미 사용 중인 닉네임입니다.");
        return MyProfileResponse.of(member, isOwnerReady(memberId));
    }

    /** 다른 회원 프로필 (탈퇴한 회원은 404) */
    @Transactional(readOnly = true)
    public MemberProfileResponse getProfile(Long memberId) {
        return MemberProfileResponse.from(getActiveMember(memberId));
    }

    /** 알림 설정 조회 */
    @Transactional(readOnly = true)
    public SettingsResponse getSettings(Long memberId) {
        return SettingsResponse.from(getActiveMember(memberId));
    }

    /** 알림 설정 수정 (보낸 항목만) */
    @Transactional
    public SettingsResponse updateSettings(Long memberId, UpdateSettingsRequest request) {
        Member member = getActiveMember(memberId);
        if (request.chatNotification() != null) {
            member.changeChatNotification(request.chatNotification());
        }
        if (request.walkStatusNotification() != null) {
            member.changeWalkStatusNotification(request.walkStatusNotification());
        }
        return SettingsResponse.from(member);
    }

    /**
     * 계정 정보 수정 (이메일, 비밀번호). 현재 비밀번호가 틀리면 400.
     * 비밀번호를 바꾸면 모든 기기의 refreshToken을 폐기한다. (다른 기기 로그아웃)
     */
    @Transactional
    public void updateAccount(Long memberId, UpdateAccountRequest request) {
        Member member = getActiveMember(memberId);
        requirePassword(member, request.currentPassword(), "현재 비밀번호가 올바르지 않습니다.");

        if (request.email() != null) {
            String email = request.email().strip();
            if (email.isEmpty()) {
                throw ApiException.badRequest("이메일 형식이 올바르지 않습니다.");
            }
            if (!email.equalsIgnoreCase(member.getEmail())
                    && memberRepository.existsByEmailAndIdNot(email, memberId)) {
                throw ApiException.conflict("이미 가입된 이메일입니다.");
            }
            member.changeEmail(email);
        }

        if (request.newPassword() != null) {
            if (request.newPassword().getBytes(StandardCharsets.UTF_8).length > PASSWORD_MAX_BYTES) {
                throw ApiException.badRequest("비밀번호가 너무 깁니다. (영문 기준 72자 이하)");
            }
            member.changePasswordHash(passwordEncoder.encode(request.newPassword()));
            refreshTokenService.revokeAll(memberId);
        }

        flushOrConflict("이미 가입된 이메일입니다.");
    }

    /**
     * 회원 탈퇴. 한 트랜잭션으로 처리한다. (API.md 회원 탈퇴)
     * 진행 중인 산책이나 모집 중인 글이 있으면 409.
     */
    @Transactional
    public void withdraw(Long memberId, String password) {
        // 같은 회원의 다른 요청(확정, 충전 등)과 동시에 처리되지 않도록 회원 행을 잠근다.
        Member member = memberRepository.findByIdForUpdate(memberId)
                .filter(Member::isActive)
                .orElseThrow(() -> ApiException.notFound("회원을 찾을 수 없습니다."));
        requirePassword(member, password, "비밀번호가 올바르지 않습니다.");

        if (memberRepository.hasActiveWalk(memberId)) {
            throw ApiException.conflict("진행 중인 산책이 있어 탈퇴할 수 없습니다. 산책을 끝내거나 취소해 주세요.");
        }
        if (postRepository.hasOpenPost(memberId)) {
            throw ApiException.conflict("모집 중인 글이 있어 탈퇴할 수 없습니다. 글을 먼저 삭제해 주세요.");
        }

        LocalDateTime now = LocalDateTime.now();
        // 아래 update/delete 쿼리는 영속성 컨텍스트를 비우므로(clearAutomatically) 회원 변경을 먼저 반영해 둔다.
        member.withdraw("{withdrawn}" + UUID.randomUUID()); // BCrypt 형식이 아니라 어떤 비밀번호와도 맞지 않음
        memberRepository.flush();

        petRepository.softDeleteAllAndClearImages(memberId, now);
        refreshTokenService.revokeAll(memberId);
        deviceTokenRepository.deleteAllByMemberId(memberId);
    }

    /** 탈퇴하지 않은 회원 조회. 없으면 404 */
    @Transactional(readOnly = true)
    public Member getActiveMember(Long memberId) {
        return memberRepository.findById(memberId)
                .filter(Member::isActive)
                .orElseThrow(() -> ApiException.notFound("회원을 찾을 수 없습니다."));
    }

    /** 견주 프로필 완료: 삭제되지 않은 반려견이 1마리 이상 */
    @Transactional(readOnly = true)
    public boolean isOwnerReady(Long memberId) {
        return petRepository.countByMemberIdAndDeletedAtIsNull(memberId) > 0;
    }

    private void requirePassword(Member member, String rawPassword, String message) {
        if (rawPassword.getBytes(StandardCharsets.UTF_8).length > PASSWORD_MAX_BYTES
                || !passwordEncoder.matches(rawPassword, member.getPasswordHash())) {
            throw ApiException.badRequest(message);
        }
    }

    /** 변경을 바로 DB에 반영해서, 동시에 같은 닉네임/이메일로 바꾼 경우 UNIQUE 제약 위반을 409로 바꾼다. */
    private void flushOrConflict(String message) {
        try {
            memberRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw ApiException.conflict(message);
        }
    }
}
