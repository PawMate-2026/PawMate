package com.pawmate.report.dto;

import com.pawmate.member.entity.Member;

/** 응답 안에 들어가는 회원 정보 한 덩어리 { memberId, nickname } (신고자, 글쓴이) */
public record MemberSummary(
        Long memberId,
        String nickname
) {
    public static MemberSummary from(Member member) {
        return new MemberSummary(member.getId(), member.getNickname());
    }
}
