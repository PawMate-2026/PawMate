package com.pawmate.wallet.controller;

import com.pawmate.common.exception.ApiException;
import com.pawmate.common.security.AuthMember;
import com.pawmate.wallet.dto.ChargeRequest;
import com.pawmate.wallet.dto.ChargeResponse;
import com.pawmate.wallet.dto.WalletResponse;
import com.pawmate.wallet.service.WalletService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/members/me/wallet")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;

    /** 내 잔액, 사용 내역 */
    @GetMapping
    public WalletResponse getWallet(@AuthenticationPrincipal AuthMember me,
                                    @RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "10") int size) {
        return walletService.getWallet(requireLogin(me), page, size);
    }

    /** 가상머니 충전 */
    @PostMapping("/charge")
    public ChargeResponse charge(@AuthenticationPrincipal AuthMember me,
                                 @Valid @RequestBody ChargeRequest request) {
        return walletService.charge(requireLogin(me), request.amount());
    }

    /** permit-all 모드에서 X-Test-Member-Id 헤더 없이 부르면 me가 null이다. */
    private Long requireLogin(AuthMember me) {
        if (me == null) {
            throw ApiException.unauthorized("인증이 필요합니다.");
        }
        return me.memberId();
    }
}
