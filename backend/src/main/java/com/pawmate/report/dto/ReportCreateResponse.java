package com.pawmate.report.dto;

import com.pawmate.report.entity.Report;
import com.pawmate.report.entity.ReportStatus;

/** POST /api/posts/{postId}/reports 응답 */
public record ReportCreateResponse(
        Long reportId,
        ReportStatus status
) {
    // 정적 팩토리 메소드: 엔티티 → 응답 DTO 변환을 한 곳에 모아 둔다.
    public static ReportCreateResponse from(Report report) {
        return new ReportCreateResponse(report.getId(), report.getStatus());
    }
}
