package com.pawmate.report.entity;

import com.pawmate.member.entity.Member;
import com.pawmate.post.entity.Post;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

/** 게시글 신고 (report 테이블). 같은 사람이 같은 글을 두 번 신고할 수 없다. (reporter, post) 조합은 유일. */
@Entity
@Table(name = "report")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "report_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reporter_id", nullable = false)
    private Member reporter;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "post_id", nullable = false)
    private Post post;

    @Enumerated(EnumType.STRING)
    @Column(name = "reason_type", nullable = false, length = 30)
    private ReportReasonType reasonType;

    /** 신고 내용 (reasonType 이 OTHER 이면 필수). */
    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = "reason_detail", columnDefinition = "TEXT")
    private String reasonDetail;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ReportStatus status = ReportStatus.PENDING;

    /** 처리한 관리자. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "handled_by")
    private Member handledBy;

    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = "admin_memo", columnDefinition = "TEXT")
    private String adminMemo;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "handled_at")
    private LocalDateTime handledAt;

    @Builder
    private Report(Member reporter, Post post, ReportReasonType reasonType, String reasonDetail) {
        this.reporter = reporter;
        this.post = post;
        this.reasonType = reasonType;
        this.reasonDetail = reasonDetail;
    }

    /** 처리 완료(RESOLVED)나 반려(REJECTED)된 신고인지. 끝난 신고는 다시 바꿀 수 없다. */
    public boolean isClosed() {
        return status == ReportStatus.RESOLVED || status == ReportStatus.REJECTED;
    }

    /**
     * 관리자가 신고를 처리한다. 상태, 처리한 관리자, 처리 시각을 한 번에 바꾼다.
     * 메모를 안 보내면(null) 전에 적어 둔 메모를 그대로 둔다.
     */
    public void handle(ReportStatus status, Member admin, String adminMemo) {
        this.status = status;
        this.handledBy = admin;
        this.handledAt = LocalDateTime.now();
        if (adminMemo != null) {
            this.adminMemo = adminMemo;
        }
    }
}
