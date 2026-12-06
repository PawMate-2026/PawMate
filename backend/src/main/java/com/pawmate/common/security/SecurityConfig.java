package com.pawmate.common.security;

import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * 공통 보안 설정.
 *
 * [permit-all 모드]  pawmate.security.permit-all=true  (JWT 완성 전 임시)
 *   - 모든 요청을 막지 않는다.
 *   - 로그인한 것처럼 테스트하려면 요청 헤더 X-Test-Member-Id (선택: X-Test-Authority)를 보낸다.
 *
 * [정식 모드]  pawmate.security.permit-all=false (기본값)
 *   - API.md 규칙: 회원가입·중복 확인·로그인·토큰 재발급·반려견 사진 조회만 열어 두고 나머지는 로그인 필요
 *   - /api/admin/** 은 ADMIN만
 *   - JWT 필터(JwtAuthenticationFilter)가 Authorization: Bearer 토큰으로 로그인 회원을 정한다.
 *     permit-all 모드에서도 같이 등록되어, Bearer 토큰 또는 X-Test-Member-Id 헤더 둘 다 쓸 수 있다.
 */
@Slf4j
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Value("${pawmate.security.permit-all:false}")
    private boolean permitAll;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   SecurityErrorHandler errorHandler,
                                                   CorsConfigurationSource corsConfigurationSource,
                                                   JwtAuthenticator jwtAuthenticator) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(errorHandler)
                        .accessDeniedHandler(errorHandler));

        if (permitAll) {
            log.warn("[보안] pawmate.security.permit-all=true : 모든 요청이 허용됩니다. (테스트용, 배포 금지)");
            http
                    .addFilterBefore(new DevAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class)
                    // Bearer 토큰이 있으면 그 회원으로 인증. 잘못된 토큰이어도 막지 않음(strict=false)
                    .addFilterBefore(new JwtAuthenticationFilter(jwtAuthenticator, false),
                            UsernamePasswordAuthenticationFilter.class)
                    .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        } else {
            // JWT 필터: 잘못되거나 만료된 토큰은 401 (strict=true)
            http.addFilterBefore(new JwtAuthenticationFilter(jwtAuthenticator, true),
                    UsernamePasswordAuthenticationFilter.class);
            http.authorizeHttpRequests(auth -> auth
                    .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/auth/signup", "/api/auth/login", "/api/auth/refresh").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/auth/check", "/api/pets/*/image").permitAll()
                    .requestMatchers("/ws/**").permitAll()
                    .requestMatchers("/api/admin/**").hasRole("ADMIN")
                    .anyRequest().authenticated());
        }
        return http.build();
    }

    /** 비밀번호 암호화 (회원가입·로그인에서 사용) */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * CORS: 프론트(localhost, ngrok/Cloudflare 임시 주소 등)에서 호출할 수 있게 허용한다.
     * 허용 주소는 application.yaml의 pawmate.cors.allowed-origin-patterns 에서 관리한다.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource(
            @Value("${pawmate.cors.allowed-origin-patterns:http://localhost:*}") String[] allowedOriginPatterns) {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of(allowedOriginPatterns));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
