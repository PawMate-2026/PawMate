package com.pawmate.report.dto;

import com.pawmate.post.entity.Post;
import com.pawmate.post.entity.PostVisibility;
import com.pawmate.report.entity.Report;
import com.pawmate.report.entity.ReportReasonType;
import com.pawmate.report.entity.ReportStatus;
import java.time.LocalDateTime;

/** GET /api/admin/reports 목록의 한 줄 */
public record ReportListItemResponse(
        Long reportId,
        ReportStatus status,
        ReportReasonType reasonType,
        PostInfo post,
        MemberSummary reporter,
        LocalDateTime createdAt
) {
    /** 목록에서 보여 줄 글 정보 (제목과 노출 상태만) */
    public record PostInfo(Long postId, String title, PostVisibility visibility) {
        static PostInfo from(Post post) {
            return new PostInfo(post.getId(), post.getTitle(), post.getVisibility());
        }
    }

    public static ReportListItemResponse from(Report report) {
        return new ReportListItemResponse(
                report.getId(),
                report.getStatus(),
                report.getReasonType(),
                PostInfo.from(report.getPost()),
                MemberSummary.from(report.getReporter()),
                report.getCreatedAt());
    }
}
