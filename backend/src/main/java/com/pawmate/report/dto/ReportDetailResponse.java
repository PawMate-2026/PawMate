package com.pawmate.report.dto;

import com.pawmate.post.entity.Post;
import com.pawmate.post.entity.PostType;
import com.pawmate.post.entity.PostVisibility;
import com.pawmate.report.entity.Report;
import com.pawmate.report.entity.ReportReasonType;
import com.pawmate.report.entity.ReportStatus;
import java.time.LocalDateTime;

/** GET /api/admin/reports/{reportId} 응답 */
public record ReportDetailResponse(
        Long reportId,
        ReportStatus status,
        ReportReasonType reasonType,
        String reasonDetail,
        MemberSummary reporter,
        PostDetail post,
        LocalDateTime createdAt,
        Long handledBy,
        String adminMemo,
        LocalDateTime handledAt
) {
    /** 상세에서 보여 줄 글 정보 (내용과 글쓴이까지) */
    public record PostDetail(
            Long postId,
            PostType postType,
            String title,
            String content,
            PostVisibility visibility,
            MemberSummary author
    ) {
        static PostDetail from(Post post) {
            return new PostDetail(
                    post.getId(),
                    post.getPostType(),
                    post.getTitle(),
                    post.getContent(),
                    post.getVisibility(),
                    MemberSummary.from(post.getMember()));
        }
    }

    public static ReportDetailResponse from(Report report) {
        return new ReportDetailResponse(
                report.getId(),
                report.getStatus(),
                report.getReasonType(),
                report.getReasonDetail(),
                MemberSummary.from(report.getReporter()),
                PostDetail.from(report.getPost()),
                report.getCreatedAt(),
                // 아직 처리 전이면 처리한 관리자가 없다 (null)
                report.getHandledBy() == null ? null : report.getHandledBy().getId(),
                report.getAdminMemo(),
                report.getHandledAt());
    }
}
