package com.pawmate.report.dto;

import com.pawmate.post.entity.PostVisibility;
import com.pawmate.report.entity.Report;
import com.pawmate.report.entity.ReportStatus;
import java.time.LocalDateTime;

/** PATCH /api/admin/reports/{reportId} 응답 */
public record ReportHandleResponse(
        Long reportId,
        ReportStatus status,
        PostVisibility postVisibility,
        Long handledBy,
        LocalDateTime handledAt
) {
    public static ReportHandleResponse from(Report report) {
        return new ReportHandleResponse(
                report.getId(),
                report.getStatus(),
                report.getPost().getVisibility(),
                report.getHandledBy().getId(),
                report.getHandledAt());
    }
}
