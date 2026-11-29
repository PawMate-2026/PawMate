package com.pawmate.member.service;

import com.pawmate.common.exception.ApiException;
import com.pawmate.common.security.JwtTokenProvider;
import com.pawmate.member.dto.CheckResponse;
import com.pawmate.member.dto.LoginRequest;
import com.pawmate.member.dto.LoginResponse;
import com.pawmate.member.dto.SignupPetRequest;
import com.pawmate.member.dto.SignupRequest;
import com.pawmate.member.dto.SignupResponse;
import com.pawmate.member.dto.TokenResponse;
import com.pawmate.member.entity.Member;
import com.pawmate.member.entity.MemberStatus;
import com.pawmate.member.repository.MemberRepository;
import com.pawmate.pet.entity.Pet;
import com.pawmate.pet.repository.PetRepository;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 인증 API (회원가입, 중복 확인, 로그인, 토큰 재발급, 로그아웃).
 *
 * - 비밀번호는 SecurityConfig의 PasswordEncoder(BCrypt)로 암호화해 member.password_hash에 저장한다.
 * - accessToken은 JwtTokenProvider, refreshToken은 RefreshTokenService가 만든다.
 * - 로그인 실패는 이유(이메일 없음/비밀번호 틀림/탈퇴)와 상관없이 같은 401 메시지로 거절한다.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private static final String LOGIN_FAILED = "이메일 또는 비밀번호가 올바르지 않습니다.";
    /** BCrypt는 72바이트까지만 쓰고, 넘으면 Spring Security가 예외를 던진다. */
    private static final int PASSWORD_MAX_BYTES = 72;
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+$");

    private final MemberRepository memberRepository;
    private final PetRepository petRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final RefreshTokenService refreshTokenService;

    /**
     * 회원가입. 회원과 반려견을 한 트랜잭션으로 만든다. (중간에 실패하면 둘 다 저장되지 않음)
     * 가입 즉시 로그인된 상태가 되도록 토큰도 같이 발급한다.
     */
    @Transactional
    public SignupResponse signup(SignupRequest request) {
        String email = request.email().strip();
        String nickname = request.nickname().strip();
        validateNickname(nickname);
        validatePasswordLength(request.password());

        if (memberRepository.existsByEmail(email)) {
            throw ApiException.conflict("이미 가입된 이메일입니다.");
        }
        if (memberRepository.existsByNickname(nickname)) {
            throw ApiException.conflict("이미 사용 중인 닉네임입니다.");
        }

        Member member;
        try {
            // saveAndFlush: 바로 INSERT해서, 동시에 같은 이메일로 가입하면 여기서 UNIQUE 제약에 걸리게 한다.
            member = memberRepository.saveAndFlush(Member.builder()
                    .email(email)
                    .passwordHash(passwordEncoder.encode(request.password()))
                    .nickname(nickname)
                    .introduction(request.introduction().strip())
                    .activeRegion(request.activeRegion().strip())
                    .activeRegionLatitude(request.activeRegionLatitude())
                    .activeRegionLongitude(request.activeRegionLongitude())
                    .build());
        } catch (DataIntegrityViolationException e) {
            throw ApiException.conflict("이미 가입된 이메일이거나 사용 중인 닉네임입니다.");
        }

        SignupPetRequest p = request.pet();
        Pet pet = petRepository.save(Pet.builder()
                .member(member)
                .name(p.name().strip())
                .age(p.age())
                .breed(p.breed().strip())
                .weight(p.weight())
                .walkTendency(blankToNull(p.walkTendency()))
                .caution(blankToNull(p.caution()))
                .build());

        String accessToken = jwtTokenProvider.createAccessToken(member.getId());
        String refreshToken = refreshTokenService.issue(member);
        return new SignupResponse(member.getId(), member.getEmail(), member.getNickname(), pet.getId(),
                accessToken, refreshToken);
    }

    /** 이메일·닉네임 중복 확인 (안내용). email, nickname 중 정확히 하나만 받는다. */
    @Transactional(readOnly = true)
    public CheckResponse check(String email, String nickname) {
        boolean hasEmail = email != null && !email.isBlank();
        boolean hasNickname = nickname != null && !nickname.isBlank();
        if (hasEmail == hasNickname) {
            throw ApiException.badRequest("email과 nickname 중 하나만 보내야 합니다.");
        }

        if (hasEmail) {
            String value = email.strip();
            if (value.length() > 100 || !EMAIL_PATTERN.matcher(value).matches()) {
                throw ApiException.badRequest("이메일 형식이 올바르지 않습니다.");
            }
            return new CheckResponse(!memberRepository.existsByEmail(value));
        }
        String value = nickname.strip();
        validateNickname(value);
        return new CheckResponse(!memberRepository.existsByNickname(value));
    }

    /** 로그인. 성공하면 accessToken, refreshToken 발급 */
    @Transactional
    public LoginResponse login(LoginRequest request) {
        Member member = memberRepository.findByEmail(request.email().strip())
                .filter(m -> m.getStatus() == MemberStatus.ACTIVE)
                .filter(m -> passwordMatches(request.password(), m.getPasswordHash()))
                .orElseThrow(() -> ApiException.unauthorized(LOGIN_FAILED));

        String accessToken = jwtTokenProvider.createAccessToken(member.getId());
        String refreshToken = refreshTokenService.issue(member);
        return new LoginResponse(accessToken, refreshToken, LoginResponse.LoginMember.from(member));
    }

    /** 토큰 재발급. 받은 refreshToken은 폐기하고 새 토큰 한 쌍을 준다. */
    @Transactional
    public TokenResponse refresh(String refreshToken) {
        Member member = refreshTokenService.consume(refreshToken);
        return new TokenResponse(
                jwtTokenProvider.createAccessToken(member.getId()),
                refreshTokenService.issue(member));
    }

    /** 로그아웃. 이 기기의 refreshToken만 폐기한다. (accessToken은 만료될 때까지 남음) */
    @Transactional
    public void logout(Long memberId, String refreshToken) {
        refreshTokenService.revoke(memberId, refreshToken);
    }

    private boolean passwordMatches(String rawPassword, String passwordHash) {
        if (rawPassword.getBytes(StandardCharsets.UTF_8).length > PASSWORD_MAX_BYTES) {
            return false; // 이렇게 긴 비밀번호로는 가입할 수 없으므로 틀린 것으로 처리
        }
        return passwordEncoder.matches(rawPassword, passwordHash);
    }

    private static void validateNickname(String nickname) {
        if (nickname.length() < 2 || nickname.length() > 10) {
            throw ApiException.badRequest("닉네임은 2~10자여야 합니다.");
        }
    }

    private static void validatePasswordLength(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > PASSWORD_MAX_BYTES) {
            throw ApiException.badRequest("비밀번호가 너무 깁니다. (영문 기준 72자 이하)");
        }
    }

    private static String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.strip();
    }
}
