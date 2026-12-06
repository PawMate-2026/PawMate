package com.pawmate.common.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * 테스트용 로그인 필터. pawmate.security.permit-all=true 일 때만 SecurityConfig가 등록한다.
 *
 * JWT 로그인이 완성되기 전에도 "이 회원으로 요청한 것처럼" 테스트할 수 있다.
 *   X-Test-Member-Id: 3          (필수, 이 값이 있어야 로그인한 것으로 처리)
 *   X-Test-Authority: ADMIN      (선택, 기본 USER)
 *
 * 헤더가 없으면 비로그인 요청으로 처리하고, permit-all 모드라 막지는 않는다.
 * 이 필터는 @Component가 아니다. (빈으로 등록하면 모든 환경에서 켜지기 때문)
 */
public class DevAuthenticationFilter extends OncePerRequestFilter {

    static final String MEMBER_ID_HEADER = "X-Test-Member-Id";
    static final String AUTHORITY_HEADER = "X-Test-Authority";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String idHeader = request.getHeader(MEMBER_ID_HEADER);
        if (idHeader != null && !idHeader.isBlank()) {
            try {
                Long memberId = Long.valueOf(idHeader.trim());
                String authority = request.getHeader(AUTHORITY_HEADER);
                authority = (authority == null || authority.isBlank()) ? "USER" : authority.trim().toUpperCase();

                AuthMember principal = new AuthMember(memberId, authority);
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        principal, null, List.of(new SimpleGrantedAuthority("ROLE_" + authority)));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (NumberFormatException ignored) {
                // 숫자가 아니면 비로그인으로 처리
            }
        }
        filterChain.doFilter(request, response);
    }
}
