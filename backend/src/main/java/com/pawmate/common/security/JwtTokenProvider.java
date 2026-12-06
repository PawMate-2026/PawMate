package com.pawmate.common.security;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Date;
import javax.crypto.SecretKey;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * accessToken(JWT) 생성과 검증만 담당한다. DB는 보지 않는다.
 *
 * - accessToken에는 memberId만 담는다. (sub = memberId, 그 외는 발급/만료 시각뿐)
 *   권한(authority)이나 탈퇴 여부는 토큰에 넣지 않고 요청마다 DB에서 읽는다. → JwtAuthenticator
 * - 서명 비밀키는 pawmate.jwt.secret (각자 application-local.yaml에 설정, 32자 이상)
 *   비어 있으면 서버를 켤 때마다 임시 키를 만든다. (재시작하면 이전 토큰은 전부 무효)
 *
 * 사용 예)
 *   String token = jwtTokenProvider.createAccessToken(member.getId());
 *   Long memberId = jwtTokenProvider.getMemberId(token);   // 만료/위조면 InvalidTokenException
 */
@Slf4j
@Component
public class JwtTokenProvider {

    private static final int MIN_SECRET_BYTES = 32; // HS256은 256비트(32바이트) 이상 키가 필요

    private final SecretKey key;
    private final JwtParser parser;

    @Getter
    private final Duration accessTokenValidity;
    @Getter
    private final Duration refreshTokenValidity;

    public JwtTokenProvider(@Value("${pawmate.jwt.secret:}") String secret,
                            @Value("${pawmate.jwt.access-token-validity:30m}") Duration accessTokenValidity,
                            @Value("${pawmate.jwt.refresh-token-validity:14d}") Duration refreshTokenValidity) {
        this.key = Keys.hmacShaKeyFor(secretBytes(secret));
        this.parser = Jwts.parser().verifyWith(key).build();
        this.accessTokenValidity = accessTokenValidity;
        this.refreshTokenValidity = refreshTokenValidity;
    }

    /** accessToken 발급 */
    public String createAccessToken(Long memberId) {
        Date now = new Date();
        return Jwts.builder()
                .subject(String.valueOf(memberId))
                .issuedAt(now)
                .expiration(new Date(now.getTime() + accessTokenValidity.toMillis()))
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    /** 서명과 만료를 검사하고 memberId를 꺼낸다. 실패하면 InvalidTokenException. */
    public Long getMemberId(String token) {
        if (token == null || token.isBlank()) {
            throw new InvalidTokenException("토큰이 없습니다.");
        }
        try {
            String subject = parser.parseSignedClaims(token).getPayload().getSubject();
            return Long.valueOf(subject);
        } catch (ExpiredJwtException e) {
            throw new InvalidTokenException("만료된 토큰입니다.");
        } catch (JwtException | IllegalArgumentException e) {
            // 서명 불일치, 형식 오류, sub가 숫자가 아님 등 (NumberFormatException도 IllegalArgumentException)
            throw new InvalidTokenException("유효하지 않은 토큰입니다.");
        }
    }

    /**
     * "Bearer xxx" 형식의 헤더 값에서 토큰 부분만 꺼낸다. 형식이 아니면 null.
     * HTTP 헤더와 STOMP CONNECT 헤더 모두 같은 형식이라 같이 쓴다.
     */
    public static String resolveBearer(String headerValue) {
        if (headerValue == null || !headerValue.regionMatches(true, 0, "Bearer ", 0, 7)) {
            return null;
        }
        String token = headerValue.substring(7).trim();
        return token.isEmpty() ? null : token;
    }

    private static byte[] secretBytes(String secret) {
        if (secret == null || secret.isBlank()) {
            log.warn("[보안] pawmate.jwt.secret이 비어 있어 임시 키를 사용합니다. 서버를 재시작하면 기존 토큰은 모두 무효가 됩니다. "
                    + "application-local.yaml에 32자 이상의 값을 넣으세요.");
            byte[] random = new byte[MIN_SECRET_BYTES];
            new SecureRandom().nextBytes(random);
            return random;
        }
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < MIN_SECRET_BYTES) {
            throw new IllegalStateException("pawmate.jwt.secret은 32자(32바이트) 이상이어야 합니다.");
        }
        return bytes;
    }
}
