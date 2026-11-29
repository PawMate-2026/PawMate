package com.pawmate.wallet.service;

import com.pawmate.common.exception.ApiException;
import com.pawmate.member.entity.Member;
import com.pawmate.member.entity.MemberStatus;
import com.pawmate.member.repository.MemberRepository;
import com.pawmate.wallet.dto.ChargeResponse;
import com.pawmate.wallet.dto.TransactionResponse;
import com.pawmate.wallet.dto.WalletResponse;
import com.pawmate.wallet.entity.TransactionType;
import com.pawmate.wallet.entity.WalletTransaction;
import com.pawmate.wallet.repository.WalletTransactionRepository;
import com.pawmate.walk.entity.Walk;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 가상머니 서비스. 실제 결제 없이 member.balance 숫자와 wallet_transaction 기록만 다룬다.
 *
 * [내 화면용] getWallet, charge
 *   회원 행을 잠그고(비관적 락) 한 트랜잭션 안에서 잔액 변경과 거래내역 저장을 같이 처리한다.
 *
 * [다른 도메인이 부르는 메서드] hold, pay, refund
 *   - 예약 확정(hold), 산책 완료(pay), 산책 취소(refund) 서비스가 자기 트랜잭션 안에서 호출한다.
 *   - 호출하는 쪽이 이미 회원 행을 잠근 Member를 넘겨야 한다.
 *     잠그는 순서는 항상 글 → 반려견 → 회원(member_id 작은 순). 여기서 다시 잠그지 않는 이유는
 *     순서를 호출하는 쪽에서 지켜야 교착(deadlock)이 안 생기기 때문이다.
 *   - 트랜잭션 밖에서 부르면 예외가 난다. (Propagation.MANDATORY)
 */
@Service
@RequiredArgsConstructor
public class WalletService {

    static final int MAX_CHARGE = 1_000_000;
    private static final int MAX_PAGE_SIZE = 100;

    private final MemberRepository memberRepository;
    private final WalletTransactionRepository walletTransactionRepository;

    /** 내 잔액과 거래내역 (최신순) */
    @Transactional(readOnly = true)
    public WalletResponse getWallet(Long memberId, int page, int size) {
        if (page < 0 || size < 1 || size > MAX_PAGE_SIZE) {
            throw ApiException.badRequest("page는 0 이상, size는 1 이상 " + MAX_PAGE_SIZE + " 이하여야 합니다.");
        }
        Member member = memberRepository.findById(memberId)
                .filter(m -> m.getStatus() == MemberStatus.ACTIVE)
                .orElseThrow(() -> ApiException.notFound("회원을 찾을 수 없습니다."));

        Page<WalletTransaction> result = walletTransactionRepository.findByMemberId(
                memberId, PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt", "id")));

        List<TransactionResponse> content = result.getContent().stream()
                .map(TransactionResponse::from)
                .toList();
        return new WalletResponse(member.getBalance(), content, page, size, result.getTotalElements());
    }

    /** 가상머니 충전 (실제 결제 없음) */
    @Transactional
    public ChargeResponse charge(Long memberId, int amount) {
        if (amount < 1 || amount > MAX_CHARGE) {
            throw ApiException.badRequest("충전 금액은 1원 이상 1,000,000원 이하여야 합니다.");
        }
        Member member = memberRepository.findByIdForUpdate(memberId)
                .filter(m -> m.getStatus() == MemberStatus.ACTIVE)
                .orElseThrow(() -> ApiException.notFound("회원을 찾을 수 없습니다."));

        member.addBalance(amount);
        record(member, null, TransactionType.CHARGE, amount);
        return new ChargeResponse(member.getBalance());
    }

    /** 보관: 예약 확정 때 견주 잔액에서 최종 금액을 차감한다. (거래내역 amount는 -) */
    @Transactional(propagation = Propagation.MANDATORY)
    public void hold(Member owner, Walk walk, int amount) {
        requirePositive(amount);
        if (owner.getBalance() < amount) {
            throw ApiException.badRequest("잔액이 부족합니다.");
        }
        owner.subtractBalance(amount);
        record(owner, walk, TransactionType.HOLD, -amount);
    }

    /** 지급: 견주가 완료 확인하면 보관 금액을 도우미에게 넣어 준다. (거래내역 amount는 +) */
    @Transactional(propagation = Propagation.MANDATORY)
    public void pay(Member helper, Walk walk, int amount) {
        requirePositive(amount);
        helper.addBalance(amount);
        record(helper, walk, TransactionType.PAY, amount);
    }

    /** 환불: 산책 시작 전 취소하면 보관 금액을 견주에게 돌려준다. (거래내역 amount는 +) */
    @Transactional(propagation = Propagation.MANDATORY)
    public void refund(Member owner, Walk walk, int amount) {
        requirePositive(amount);
        owner.addBalance(amount);
        record(owner, walk, TransactionType.REFUND, amount);
    }

    private void record(Member member, Walk walk, TransactionType type, int signedAmount) {
        walletTransactionRepository.save(WalletTransaction.builder()
                .member(member)
                .walk(walk)
                .type(type)
                .amount(signedAmount)
                .balanceAfter(member.getBalance())
                .build());
    }

    private void requirePositive(int amount) {
        if (amount < 1) {
            throw ApiException.badRequest("금액은 1원 이상이어야 합니다.");
        }
    }
}
