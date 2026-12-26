package com.pawmate.walk.entity;

import com.pawmate.member.entity.Member;
import com.pawmate.reservation.entity.Reservation;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/** 산책 (walk 테이블). 진행 상태(walkStatus)와 가상머니 상태(paymentStatus)의 기준이 된다. 예약당 1건. */
@Entity
@Table(name = "walk")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Walk {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "walk_id")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reservation_id", nullable = false)
    private Reservation reservation;

    @Enumerated(EnumType.STRING)
    @Column(name = "walk_status", nullable = false, length = 20)
    private WalkStatus walkStatus = WalkStatus.MATCHED;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false, length = 20)
    private PaymentStatus paymentStatus = PaymentStatus.HELD;

    @CreationTimestamp
    @Column(name = "matched_at", nullable = false, updatable = false)
    private LocalDateTime matchedAt;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    /** 도우미가 완료를 요청한 시각 (24시간 뒤 자동 확정의 기준). */
    @Column(name = "complete_requested_at")
    private LocalDateTime completeRequestedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "canceled_at")
    private LocalDateTime canceledAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "canceled_by")
    private Member canceledBy;

    @Column(name = "cancel_reason", length = 255)
    private String cancelReason;

    @Builder
    private Walk(Reservation reservation) {
        this.reservation = reservation;
    }

    // ===== 상태 전환 (순서·권한 검사는 WalkService에서 하고, 여기서는 값만 바꾼다) =====

    /** 산책 시작 (MATCHED → WALKING) */
    public void start(LocalDateTime now) {
        this.walkStatus = WalkStatus.WALKING;
        this.startedAt = now;
    }

    /** 도우미가 완료를 요청 (WALKING → WAITING_CONFIRM). 이 시각부터 24시간 뒤 자동 확정된다. */
    public void requestComplete(LocalDateTime now) {
        this.walkStatus = WalkStatus.WAITING_CONFIRM;
        this.completeRequestedAt = now;
    }

    /** 견주 확인(또는 자동 확정) 완료 (WAITING_CONFIRM → DONE, 도우미에게 지급됨) */
    public void complete(LocalDateTime now) {
        this.walkStatus = WalkStatus.DONE;
        this.paymentStatus = PaymentStatus.PAID;
        this.completedAt = now;
    }

    /** 산책 시작 전 취소 (MATCHED → CANCELED, 견주에게 환불됨) */
    public void cancel(Member by, String reason, LocalDateTime now) {
        this.walkStatus = WalkStatus.CANCELED;
        this.paymentStatus = PaymentStatus.REFUNDED;
        this.canceledAt = now;
        this.canceledBy = by;
        this.cancelReason = reason;
    }
}
