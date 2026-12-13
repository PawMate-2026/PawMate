package com.pawmate.member.dto;

import com.pawmate.member.entity.Member;

/** GET /api/members/{memberId} (다른 회원 프로필). 이메일·잔액·권한 같은 개인 정보는 넣지 않는다. */
public record MemberProfileResponse(
        Long memberId,
        String nickname,
        String introduction,
        String activeRegion
) {
    public static MemberProfileResponse from(Member m) {
        return new MemberProfileResponse(m.getId(), m.getNickname(), m.getIntroduction(), m.getActiveRegion());
    }
}
