package com.pawmate.report.repository;

import com.pawmate.report.entity.Report;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReportRepository extends JpaRepository<Report, Long> {

    /** 같은 회원이 같은 글을 이미 신고했는지 확인 (report 테이블의 uk_report_reporter_post와 같은 규칙) */
    boolean existsByReporterIdAndPostId(Long reporterId, Long postId);
}
