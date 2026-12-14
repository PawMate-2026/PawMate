package com.pawmate.report.controller;

import com.pawmate.common.exception.ApiException;
import com.pawmate.common.security.AuthMember;
import com.pawmate.report.dto.ReportCreateRequest;
import com.pawmate.report.dto.ReportCreateResponse;
import com.pawmate.report.service.ReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** 신고 창구 : 신고서 받아서 이름표 확인하고 ReportService로 넘김 */
@RestController
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    /** 게시글 신고 (어떤 요청 받을지) */
    @PostMapping("/api/posts/{postId}/reports")
    @ResponseStatus(HttpStatus.CREATED)
    public ReportCreateResponse create(@AuthenticationPrincipal AuthMember me,
                                       @PathVariable Long postId,
                                       @Valid @RequestBody ReportCreateRequest request) {
        return reportService.create(requireLogin(me), postId, request);
    }

    /** 테스트(permit-all) 모드라 이름표 없이도 문 열려있음
     * X-Test-Member-Id 헤더 없이 부르면 me가 null이라 401로 돌려보냄 */
    private Long requireLogin(AuthMember me) {
        if (me == null) {
            throw ApiException.unauthorized("인증이 필요합니다.");
        }
        return me.memberId();
    }
}
