package com.pawmate.report.controller;

import com.pawmate.common.exception.ApiException;
import com.pawmate.common.security.AuthMember;
import com.pawmate.report.dto.ReportDetailResponse;
import com.pawmate.report.dto.ReportHandleRequest;
import com.pawmate.report.dto.ReportHandleResponse;
import com.pawmate.report.dto.ReportPageResponse;
import com.pawmate.report.entity.ReportStatus;
import com.pawmate.report.service.AdminReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 관리자 신고 관리.
 * @PreAuthorize: 이 컨트롤러의 모든 메서드는 ADMIN 권한이 있어야 들어올 수 있다. (일반 회원 403, 로그인 안 함 401)
 *  > SecurityConfig의 /api/admin/** 검사는 permit-all 모드에서 꺼지기 때문에, 메서드에서 한 번 더 막는다.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/reports")
@PreAuthorize("hasRole('ADMIN')")
public class AdminReportController {

    private final AdminReportService adminReportService;

    /** 신고 목록 (status 없으면 전체, 최신순) */
    @GetMapping
    public ReportPageResponse getReports(@RequestParam(required = false) ReportStatus status,
                                         @RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "10") int size) {
        return adminReportService.getReports(status, page, size);
    }

    /** 신고 상세 */
    @GetMapping("/{reportId}")
    public ReportDetailResponse getReport(@PathVariable Long reportId) {
        return adminReportService.getReport(reportId);
    }

    /** 신고 처리 */
    @PatchMapping("/{reportId}")
    public ReportHandleResponse handle(@AuthenticationPrincipal AuthMember me,
                                       @PathVariable Long reportId,
                                       @Valid @RequestBody ReportHandleRequest request) {
        return adminReportService.handle(requireLogin(me), reportId, request);
    }

    /** permit-all 모드에서 토큰/X-Test-Member-Id 헤더 없이 부르면 me가 null이다. */
    private Long requireLogin(AuthMember me) {
        if (me == null) {
            throw ApiException.unauthorized("인증이 필요합니다.");
        }
        return me.memberId();
    }
}
