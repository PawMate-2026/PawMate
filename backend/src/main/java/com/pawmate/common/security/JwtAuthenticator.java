package com.pawmate.common.security;

import com.pawmate.member.entity.Member;
import com.pawmate.member.entity.MemberStatus;
import com.pawmate.member.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * accessToken 하나로 "누가 요청했는지"(AuthMember)를 알아낸다.
 * HTTP 요청은 JwtAuthenticationFilter가, WebSocket(STOMP CONNECT)은 채팅 담당이 이 클래스를 그대로 쓴다.
 *
 *   1) 토큰 서명·만료 검사 후 memberId 꺼내기 (JwtTokenProvider)
 *   2) DB에서 회원 조회. 없거나 탈퇴(WITHDRAWN)면 거절
 *   3) 권한은 토큰이 아니라 방금 조회한 DB 값을 사용 (관리자 권한을 빼면 바로 반영되게)
 *
 * 실패하면 InvalidTokenException (메시지를 그대로 401 응답에 써도 됨).
 *
 * STOMP 사용 예)
 *   String token = JwtTokenProvider.resolveBearer(accessor.getFirstNativeHeader("Authorization"));
 *   AuthMember me = jwtAuthenticator.authenticate(token);
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticator {

    private final JwtTokenProvider jwtTokenProvider;
    private final MemberRepository memberRepository;

    @Transactional(readOnly = true)
    public AuthMember authenticate(String accessToken) {
        Long memberId = jwtTokenProvider.getMemberId(accessToken);
        Member member = memberRepository.findById(memberId)
                .filter(m -> m.getStatus() == MemberStatus.ACTIVE)
                .orElseThrow(() -> new InvalidTokenException("탈퇴했거나 존재하지 않는 회원입니다."));
        return new AuthMember(member.getId(), member.getAuthority().name());
    }
}
