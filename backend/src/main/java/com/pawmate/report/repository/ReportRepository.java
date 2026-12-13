package com.pawmate.report.repository;

import com.pawmate.report.entity.Report;
import com.pawmate.report.entity.ReportStatus;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReportRepository extends JpaRepository<Report, Long> {

    /** 같은 회원이 같은 글을 이미 신고했는지 확인 (report 테이블의 uk_report_reporter_post와 같은 규칙) */
    boolean existsByReporterIdAndPostId(Long reporterId, Long postId);

    // @EntityGraph: 신고를 가져올 때 글(post)과 신고자(reporter)도 한 번에 같이 가져온다.
    //  > 이게 없으면 신고 10개를 보여 줄 때 글·신고자를 1개씩 따로 조회해서 쿼리가 21번 나간다. (N+1 문제)

    /** 관리자 신고 목록: 전체 */
    @EntityGraph(attributePaths = {"post", "reporter"})
    Page<Report> findAllBy(Pageable pageable);

    /** 관리자 신고 목록: 처리 상태로 거르기 */
    @EntityGraph(attributePaths = {"post", "reporter"})
    Page<Report> findByStatus(ReportStatus status, Pageable pageable);

    /** 관리자 신고 상세: 글, 글쓴이, 신고자, 처리한 관리자까지 한 번에 */
    @EntityGraph(attributePaths = {"post", "post.member", "reporter", "handledBy"})
    Optional<Report> findDetailById(Long id);
}
