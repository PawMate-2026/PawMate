package com.pawmate.member.controller;

import com.pawmate.common.exception.ApiException;
import com.pawmate.common.security.AuthMember;
import com.pawmate.member.dto.DeviceTokenRequest;
import com.pawmate.member.dto.DeviceTokenResponse;
import com.pawmate.member.dto.MemberProfileResponse;
import com.pawmate.member.dto.MyProfileResponse;
import com.pawmate.member.dto.SettingsResponse;
import com.pawmate.member.dto.UpdateAccountRequest;
import com.pawmate.member.dto.UpdateProfileRequest;
import com.pawmate.member.dto.UpdateSettingsRequest;
import com.pawmate.member.dto.WithdrawalRequest;
import com.pawmate.member.service.DeviceTokenService;
import com.pawmate.member.service.MemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * 마이페이지 회원 API.
 * /api/members/me/... 가 /api/members/{memberId} 보다 구체적인 주소라서, "me"는 항상 본인 API로 간다.
 */
@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;
    private final DeviceTokenService deviceTokenService;

    /** 내 프로필 조회 */
    @GetMapping("/me")
    public MyProfileResponse getMe(@AuthenticationPrincipal AuthMember me) {
        return memberService.getMe(requireLogin(me));
    }

    /** 프로필·활동지역 수정 */
    @PatchMapping("/me")
    public MyProfileResponse updateMe(@AuthenticationPrincipal AuthMember me,
                                      @Valid @RequestBody UpdateProfileRequest request) {
        return memberService.updateMe(requireLogin(me), request);
    }

    /** 다른 회원 프로필 조회 */
    @GetMapping("/{memberId}")
    public MemberProfileResponse getProfile(@AuthenticationPrincipal AuthMember me,
                                            @PathVariable Long memberId) {
        requireLogin(me);
        return memberService.getProfile(memberId);
    }

    /** 알림 설정 조회 */
    @GetMapping("/me/settings")
    public SettingsResponse getSettings(@AuthenticationPrincipal AuthMember me) {
        return memberService.getSettings(requireLogin(me));
    }

    /** 알림 설정 수정 */
    @PatchMapping("/me/settings")
    public SettingsResponse updateSettings(@AuthenticationPrincipal AuthMember me,
                                           @RequestBody UpdateSettingsRequest request) {
        return memberService.updateSettings(requireLogin(me), request);
    }

    /** 계정 정보 수정 (이메일, 비밀번호) */
    @PatchMapping("/me/account")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateAccount(@AuthenticationPrincipal AuthMember me,
                              @Valid @RequestBody UpdateAccountRequest request) {
        memberService.updateAccount(requireLogin(me), request);
    }

    /** 회원 탈퇴 */
    @PostMapping("/me/withdrawal")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void withdraw(@AuthenticationPrincipal AuthMember me,
                         @Valid @RequestBody WithdrawalRequest request) {
        memberService.withdraw(requireLogin(me), request.password());
    }

    /** 푸시 기기 등록 (새로 만들면 201, 이미 있던 토큰을 옮기면 200) */
    @PostMapping("/me/devices")
    public ResponseEntity<DeviceTokenResponse> registerDevice(@AuthenticationPrincipal AuthMember me,
                                                              @Valid @RequestBody DeviceTokenRequest request) {
        DeviceTokenService.RegisterResult result = deviceTokenService.register(requireLogin(me), request);
        return ResponseEntity.status(result.created() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(new DeviceTokenResponse(result.deviceTokenId()));
    }

    /** 푸시 기기 삭제 */
    @DeleteMapping("/me/devices/{deviceTokenId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDevice(@AuthenticationPrincipal AuthMember me, @PathVariable Long deviceTokenId) {
        deviceTokenService.delete(requireLogin(me), deviceTokenId);
    }

    /** permit-all 모드에서 토큰/X-Test-Member-Id 헤더 없이 부르면 me가 null이다. */
    private Long requireLogin(AuthMember me) {
        if (me == null) {
            throw ApiException.unauthorized("인증이 필요합니다.");
        }
        return me.memberId();
    }
}
