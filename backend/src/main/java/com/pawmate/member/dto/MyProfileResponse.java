package com.pawmate.member.dto;

import com.pawmate.member.entity.Member;
import com.pawmate.member.entity.MemberAuthority;

/**
 * GET /api/members/me (그리고 PATCH /api/members/me 응답).
 * ownerReady: 삭제되지 않은 반려견이 1마리 이상 / helperReady: 자기소개와 활동지역이 있음
 */
public record MyProfileResponse(
        Long memberId,
        String email,
        String nickname,
        String introduction,
        String activeRegion,
        Double activeRegionLatitude,
        Double activeRegionLongitude,
        MemberAuthority authority,
        Boolean ownerReady,
        Boolean helperReady
) {
    public static MyProfileResponse of(Member m, boolean ownerReady) {
        return new MyProfileResponse(m.getId(), m.getEmail(), m.getNickname(), m.getIntroduction(),
                m.getActiveRegion(), m.getActiveRegionLatitude(), m.getActiveRegionLongitude(),
                m.getAuthority(), ownerReady, m.isHelperReady());
    }
}
