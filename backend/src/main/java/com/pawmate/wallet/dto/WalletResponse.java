package com.pawmate.wallet.dto;

import java.util.List;

/** GET /api/members/me/wallet 응답 (잔액 + 거래내역 페이지) */
public record WalletResponse(
        int balance,
        List<TransactionResponse> content,
        int page,
        int size,
        long totalElements
) {
}
