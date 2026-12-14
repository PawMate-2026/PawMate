package com.pawmate.report.dto;

import com.pawmate.report.entity.Report;
import com.pawmate.report.entity.ReportStatus;

/** POST /api/posts/{postId}/reports 응답 */
public record ReportCreateResponse(
        Long reportId,
        ReportStatus status
) {
    // 정적 팩토리 메소드: 엔티티 → 응답 DTO 변환을 한 곳에 모아 둔다.
    // ex) // 장부(Report)에서 번호랑 상태만 옮겨 적어서 접수증을 만들어 줌. 접수증 칸이 바뀌면 여기만 고치면 됨
    public static ReportCreateResponse from(Report report) {
        return new ReportCreateResponse(report.getId(), report.getStatus());
    }
}
