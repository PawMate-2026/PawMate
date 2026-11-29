package com.pawmate.common.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * 요청 헤더 Authorization: Bearer {accessToken} 을 읽어 로그인 회원(AuthMember)을 SecurityContext에 넣는 필터.
 * SecurityConfig가 직접 new로 만들어 등록한다. (@Component로 만들면 Spring Boot가 Security 밖에서도 한 번 더 실행함)
 *
 * - 토큰이 없으면 그냥 통과 (막을지는 SecurityConfig 규칙이 결정)
 * - 토큰이 있으면 JwtAuthenticator로 검증 + DB 회원 조회
 * - 실패했을 때
 *     strict = true  (정식 모드): 401 { "status": 401, "message": "..." } 로 바로 응답
 *     strict = false (permit-all 모드): 막지 않고 비로그인으로 통과 (X-Test-Member-Id 인증은 그대로 유지)
 * - 인증이 필요 없는 API(회원가입, 중복 확인, 로그인, 토큰 재발급, 반려견 사진)는 토큰을 아예 보지 않는다.
 *   프론트가 만료된 accessToken을 붙인 채 /api/auth/refresh를 불러도 401이 나지 않게 하기 위해서다.
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    /** SecurityConfig의 permitAll 목록과 같다. (method, path 패턴) */
    private static final List<String[]> PUBLIC_APIS = List.of(
            new String[]{"POST", "/api/auth/signup"},
            new String[]{"POST", "/api/auth/login"},
            new String[]{"POST", "/api/auth/refresh"},
            new String[]{"GET", "/api/auth/check"},
            new String[]{"GET", "/api/pets/*/image"});
    private static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();

    private final JwtAuthenticator jwtAuthenticator;
    private final boolean strict;

    public JwtAuthenticationFilter(JwtAuthenticator jwtAuthenticator, boolean strict) {
        this.jwtAuthenticator = jwtAuthenticator;
        this.strict = strict;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true; // CORS 사전 요청
        }
        String path = request.getRequestURI().substring(request.getContextPath().length());
        return PUBLIC_APIS.stream().anyMatch(api ->
                api[0].equals(request.getMethod()) && PATH_MATCHER.match(api[1], path));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String token = JwtTokenProvider.resolveBearer(request.getHeader(HttpHeaders.AUTHORIZATION));
        if (token == null) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            AuthMember principal = jwtAuthenticator.authenticate(token);
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    principal, null, List.of(new SimpleGrantedAuthority("ROLE_" + principal.authority())));
            SecurityContextHolder.getContext().setAuthentication(authentication);
        } catch (InvalidTokenException e) {
            if (strict) {
                SecurityContextHolder.clearContext();
                writeUnauthorized(response, e.getMessage());
                return;
            }
            // permit-all 모드: 잘못된 토큰이어도 막지 않음 (비로그인 또는 X-Test-Member-Id 인증으로 계속)
        }
        filterChain.doFilter(request, response);
    }

    /** SecurityErrorHandler와 같은 {status, message} 형식 */
    private void writeUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"status\":401,\"message\":\"" + message + "\"}");
    }
}
