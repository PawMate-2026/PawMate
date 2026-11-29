package com.pawmate.wallet.repository;

import com.pawmate.wallet.entity.WalletTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WalletTransactionRepository extends JpaRepository<WalletTransaction, Long> {

    /** 회원의 거래내역 (정렬은 Pageable로 지정) */
    Page<WalletTransaction> findByMemberId(Long memberId, Pageable pageable);
}
