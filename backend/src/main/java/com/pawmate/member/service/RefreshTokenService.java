package com.pawmate.member.service;

import com.pawmate.common.exception.ApiException;
import com.pawmate.common.security.JwtTokenProvider;
import com.pawmate.member.entity.Member;
import com.pawmate.member.entity.MemberStatus;
import com.pawmate.member.entity.RefreshToken;
import com.pawmate.member.repository.RefreshTokenRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 리프레시 토큰 발급, 사용(한 번 쓰면 폐기), 폐기.
 *
 * - 리프레시 토큰은 JWT가 아니라 그냥 긴 랜덤 문자열이다. 서버 DB에 있어야만 유효하다.
 * - DB(refresh_token.token_hash)에는 원문이 아니라 SHA-256 해시만 저장한다.
 *   DB가 유출되어도 원문을 알 수 없고, 같은 입력이면 같은 해시가 나와서 token_hash로 바로 조회할 수 있다.
 *   (BCrypt는 매번 다른 값이 나와서 조회용으로 못 씀)
 * - 재발급(consume)할 때 쓴 토큰은 지우고 새 토큰을 준다. 같은 토큰을 다시 보내면 401.
 *
 * [다른 기능에서 부를 메서드]
 *   revokeAll(memberId): 비밀번호 변경, 회원 탈퇴 때 모든 기기 로그아웃
 */
@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private static final int TOKEN_BYTES = 32;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtTokenProvider jwtTokenProvider;

    /** 새 리프레시 토큰 발급. 원문은 응답으로만 나가고 DB에는 해시만 남는다. */
    @Transactional
    public String issue(Member member) {
        LocalDateTime now = LocalDateTime.now();
        refreshTokenRepository.deleteExpiredByMemberId(member.getId(), now); // 쌓이지 않게 만료된 것 정리

        String rawToken = newRawToken();
        refreshTokenRepository.save(RefreshToken.builder()
                .member(member)
                .tokenHash(hash(rawToken))
                .expiresAt(now.plus(jwtTokenProvider.getRefreshTokenValidity()))
                .build());
        return rawToken;
    }

    /**
     * 재발급용으로 토큰을 한 번 사용한다. 토큰은 DB에서 지워지고, 그 토큰의 회원을 돌려준다.
     * 없는 토큰, 이미 쓴 토큰, 만료된 토큰, 탈퇴 회원의 토큰이면 401.
     */
    @Transactional
    public Member consume(String rawToken) {
        String tokenHash = hash(rawToken);
        RefreshToken token = refreshTokenRepository.findByTokenHashWithMember(tokenHash)
                .orElseThrow(() -> ApiException.unauthorized("유효하지 않거나 이미 사용된 refreshToken입니다."));

        if (token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw ApiException.unauthorized("만료된 refreshToken입니다. 다시 로그인해 주세요.");
        }
        // 동시에 같은 토큰으로 두 번 요청해도 지우는 데 성공한 한 요청만 통과한다.
        if (refreshTokenRepository.deleteByTokenHash(tokenHash) == 0) {
            throw ApiException.unauthorized("유효하지 않거나 이미 사용된 refreshToken입니다.");
        }

        Member member = token.getMember();
        if (member.getStatus() != MemberStatus.ACTIVE) {
            throw ApiException.unauthorized("탈퇴한 회원입니다.");
        }
        return member;
    }

    /** 로그아웃: 내 토큰 하나 폐기. 이미 없으면 그냥 넘어간다. */
    @Transactional
    public void revoke(Long memberId, String rawToken) {
        refreshTokenRepository.deleteByTokenHashAndMemberId(hash(rawToken), memberId);
    }

    /** 이 회원의 모든 기기 로그아웃 (비밀번호 변경, 탈퇴) */
    @Transactional
    public void revokeAll(Long memberId) {
        refreshTokenRepository.deleteAllByMemberId(memberId);
    }

    private static String newRawToken() {
        byte[] bytes = new byte[TOKEN_BYTES];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /** SHA-256 → 16진수 64자 */
    static String hash(String rawToken) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256을 사용할 수 없습니다.", e); // 모든 JDK에 있어서 실제로는 안 남
        }
    }
}
