package com.pawmate.walk.controller;

import com.pawmate.common.exception.ApiException;
import com.pawmate.common.security.AuthMember;
import com.pawmate.walk.dto.CancelRequest;
import com.pawmate.walk.dto.CancelResponse;
import com.pawmate.walk.dto.CompleteResponse;
import com.pawmate.walk.dto.WalkDetailResponse;
import com.pawmate.walk.dto.WalkStatusRequest;
import com.pawmate.walk.dto.WalkStatusResponse;
import com.pawmate.walk.service.WalkService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/walks")
@RequiredArgsConstructor
public class WalkController {

    private final WalkService walkService;

    /** 산책 상태 조회 */
    @GetMapping("/{walkId}")
    public WalkDetailResponse get(@AuthenticationPrincipal AuthMember me, @PathVariable Long walkId) {
        return walkService.get(walkId, requireLogin(me));
    }

    /** 산책 상태 변경 (도우미): WALKING, WAITING_CONFIRM */
    @PatchMapping("/{walkId}/status")
    public WalkStatusResponse changeStatus(@AuthenticationPrincipal AuthMember me, @PathVariable Long walkId,
                                           @Valid @RequestBody WalkStatusRequest request) {
        return walkService.changeStatus(walkId, requireLogin(me), request.walkStatus());
    }

    /** 산책 완료 확인, 정산 (견주) */
    @PostMapping("/{walkId}/complete")
    public CompleteResponse complete(@AuthenticationPrincipal AuthMember me, @PathVariable Long walkId) {
        return walkService.complete(walkId, requireLogin(me));
    }

    /** 산책 취소, 환불 (바디 없이 호출해도 됨) */
    @PostMapping("/{walkId}/cancel")
    public CancelResponse cancel(@AuthenticationPrincipal AuthMember me, @PathVariable Long walkId,
                                 @Valid @RequestBody(required = false) CancelRequest request) {
        String reason = request == null ? null : request.cancelReason();
        return walkService.cancel(walkId, requireLogin(me), reason);
    }

    private Long requireLogin(AuthMember me) {
        if (me == null) {
            throw ApiException.unauthorized("인증이 필요합니다.");
        }
        return me.memberId();
    }
}
