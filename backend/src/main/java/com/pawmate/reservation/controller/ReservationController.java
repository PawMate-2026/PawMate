package com.pawmate.reservation.controller;

import com.pawmate.common.exception.ApiException;
import com.pawmate.common.security.AuthMember;
import com.pawmate.reservation.dto.ConfirmRequest;
import com.pawmate.reservation.dto.ConfirmResponse;
import com.pawmate.reservation.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    /** 이 사람으로 확정 (예약 + 산책 생성, 가상머니 보관) */
    @PostMapping("/api/chat-rooms/{roomId}/confirm")
    @ResponseStatus(HttpStatus.CREATED)
    public ConfirmResponse confirm(@AuthenticationPrincipal AuthMember me,
                                   @PathVariable Long roomId,
                                   @Valid @RequestBody ConfirmRequest request) {
        return reservationService.confirm(roomId, requireLogin(me), request);
    }

    private Long requireLogin(AuthMember me) {
        if (me == null) {
            throw ApiException.unauthorized("인증이 필요합니다.");
        }
        return me.memberId();
    }
}
