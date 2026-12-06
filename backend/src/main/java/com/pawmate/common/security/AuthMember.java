package com.pawmate.common.security;

/**
 * 로그인한 회원 정보 (Security의 principal).
 *
 * 컨트롤러에서 이렇게 받는다.
 *   public WalletResponse myWallet(@AuthenticationPrincipal AuthMember me) {
 *       Long memberId = me.memberId();
 *   }
 *
 * JWT 필터를 만드는 사람은 토큰에서 꺼낸 memberId, authority로 이 객체를 만들어
 * Authentication의 principal에 넣으면 된다. (테스트용 필터도 같은 방식)
 */
public record AuthMember(Long memberId, String authority) {

    public boolean isAdmin() {
        return "ADMIN".equals(authority);
    }
}
