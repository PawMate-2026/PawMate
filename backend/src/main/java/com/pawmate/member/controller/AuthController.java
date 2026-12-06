package com.pawmate.member.controller;

import com.pawmate.common.exception.ApiException;
import com.pawmate.common.security.AuthMember;
import com.pawmate.member.dto.CheckResponse;
import com.pawmate.member.dto.LoginRequest;
import com.pawmate.member.dto.LoginResponse;
import com.pawmate.member.dto.RefreshTokenRequest;
import com.pawmate.member.dto.SignupRequest;
import com.pawmate.member.dto.SignupResponse;
import com.pawmate.member.dto.TokenResponse;
import com.pawmate.member.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /** 회원가입 (회원 + 반려견 1마리, 가입 즉시 로그인) */
    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public SignupResponse signup(@Valid @RequestBody SignupRequest request) {
        return authService.signup(request);
    }

    /** 이메일·닉네임 중복 확인 (둘 중 하나만) */
    @GetMapping("/check")
    public CheckResponse check(@RequestParam(required = false) String email,
                               @RequestParam(required = false) String nickname) {
        return authService.check(email, nickname);
    }

    /** 로그인 */
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    /** 토큰 재발급 (refreshToken은 한 번 쓰면 폐기) */
    @PostMapping("/refresh")
    public TokenResponse refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return authService.refresh(request.refreshToken());
    }

    /** 로그아웃 (이 기기의 refreshToken 폐기) */
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@AuthenticationPrincipal AuthMember me,
                       @Valid @RequestBody RefreshTokenRequest request) {
        authService.logout(requireLogin(me), request.refreshToken());
    }

    /** permit-all 모드에서 토큰/X-Test-Member-Id 헤더 없이 부르면 me가 null이다. */
    private Long requireLogin(AuthMember me) {
        if (me == null) {
            throw ApiException.unauthorized("인증이 필요합니다.");
        }
        return me.memberId();
    }
}
