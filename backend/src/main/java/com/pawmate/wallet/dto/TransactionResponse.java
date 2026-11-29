package com.pawmate.wallet.dto;

import com.pawmate.wallet.entity.TransactionType;
import com.pawmate.wallet.entity.WalletTransaction;
import java.time.LocalDateTime;

/** 거래내역 한 건. amount는 들어오면 +, 나가면 -. 충전은 walkId가 null. */
public record TransactionResponse(
        Long transactionId,
        TransactionType type,
        int amount,
        int balanceAfter,
        Long walkId,
        LocalDateTime createdAt
) {
    public static TransactionResponse from(WalletTransaction t) {
        return new TransactionResponse(
                t.getId(),
                t.getType(),
                t.getAmount(),
                t.getBalanceAfter(),
                t.getWalk() == null ? null : t.getWalk().getId(),
                t.getCreatedAt());
    }
}
