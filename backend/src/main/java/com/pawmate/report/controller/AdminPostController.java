package com.pawmate.report.controller;

import com.pawmate.common.exception.ApiException;
import com.pawmate.common.security.AuthMember;
import com.pawmate.report.dto.PostVisibilityRequest;
import com.pawmate.report.dto.PostVisibilityResponse;
import com.pawmate.report.service.AdminReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 관리자 게시글 숨김/해제. ADMIN만 (AdminReportController와 같은 규칙) */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/posts")
@PreAuthorize("hasRole('ADMIN')")
public class AdminPostController {

    private final AdminReportService adminReportService;

    /** 게시글 숨김/해제 */
    @PatchMapping("/{postId}/visibility")
    public PostVisibilityResponse changeVisibility(@AuthenticationPrincipal AuthMember me,
                                                   @PathVariable Long postId,
                                                   @Valid @RequestBody PostVisibilityRequest request) {
        return adminReportService.changePostVisibility(requireLogin(me), postId, request.visibility());
    }

    /** permit-all 모드에서 토큰/X-Test-Member-Id 헤더 없이 부르면 me가 null이다. */
    private Long requireLogin(AuthMember me) {
        if (me == null) {
            throw ApiException.unauthorized("인증이 필요합니다.");
        }
        return me.memberId();
    }
}
