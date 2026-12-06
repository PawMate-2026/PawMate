package com.pawmate.member.dto;

import com.pawmate.member.entity.Member;
import com.pawmate.member.entity.MemberAuthority;

/** POST /api/auth/login 응답 */
public record LoginResponse(
        String accessToken,
        String refreshToken,
        LoginMember member
) {
    /** 응답 안의 member 객체 */
    public record LoginMember(Long memberId, String nickname, MemberAuthority authority) {

        public static LoginMember from(Member m) {
            return new LoginMember(m.getId(), m.getNickname(), m.getAuthority());
        }
    }
}
