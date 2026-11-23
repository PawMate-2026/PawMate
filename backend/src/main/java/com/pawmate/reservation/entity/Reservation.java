package com.pawmate.reservation.entity;

import com.pawmate.chat.entity.ChatRoom;
import com.pawmate.member.entity.Member;
import com.pawmate.pet.entity.Pet;
import com.pawmate.post.entity.Post;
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
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

/**
 * 예약 (reservation 테이블). 채팅에서 견주가 확정하면 walk 와 함께 만들어진다.
 * 방(room)당 1건, 글(post)당 1건만 가능하다(동시 확정 방지).
 * price / walkAt / walkEndAt 은 확정 시점 값이며 글이 수정돼도 바뀌지 않는다.
 */
@Entity
@Table(name = "reservation")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reservation_id")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_id", nullable = false)
    private ChatRoom room;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "post_id", nullable = false)
    private Post post;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private Member owner;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "helper_id", nullable = false)
    private Member helper;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pet_id", nullable = false)
    private Pet pet;

    /** 확정된 산책 시작 시각. */
    @Column(name = "walk_at", nullable = false)
    private LocalDateTime walkAt;

    /** 확정된 산책 종료 시각 (시작 + 소요 시간). */
    @Column(name = "walk_end_at", nullable = false)
    private LocalDateTime walkEndAt;

    /** 확정 시 견주가 입력한 최종 금액 (차감·지급 기준). */
    @Column(name = "price", nullable = false)
    private int price;

    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = "request_note", columnDefinition = "TEXT")
    private String requestNote;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ReservationStatus status = ReservationStatus.CONFIRMED;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Builder
    private Reservation(ChatRoom room, Post post, Member owner, Member helper, Pet pet,
                        LocalDateTime walkAt, LocalDateTime walkEndAt, int price, String requestNote) {
        this.room = room;
        this.post = post;
        this.owner = owner;
        this.helper = helper;
        this.pet = pet;
        this.walkAt = walkAt;
        this.walkEndAt = walkEndAt;
        this.price = price;
        this.requestNote = requestNote;
    }

    public void cancel() {
        this.status = ReservationStatus.CANCELED;
    }
}
