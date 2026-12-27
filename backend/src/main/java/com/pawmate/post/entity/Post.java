package com.pawmate.post.entity;

import com.pawmate.member.entity.Member;
import com.pawmate.pet.entity.Pet;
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
import jakarta.persistence.PreUpdate;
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
 * 게시글 (post 테이블). 견주글(OWNER_POST)과 도우미글(HELPER_POST)을 한 테이블에 저장한다.
 * price 는 처음 제시/희망 금액이고, 확정된 최종 금액은 reservation.price 에 따로 저장된다.
 */
@Entity
@Table(name = "post")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "post_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Enumerated(EnumType.STRING)
    @Column(name = "post_type", nullable = false, length = 20)
    private PostType postType;

    /** 맡길 반려견 (견주글만, 도우미글은 null). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pet_id")
    private Pet pet;

    @Column(name = "title", nullable = false, length = 100)
    private String title;

    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "address", nullable = false, length = 255)
    private String address;

    @Column(name = "latitude", nullable = false)
    private double latitude;

    @Column(name = "longitude", nullable = false)
    private double longitude;

    /** 산책 시작 가능 시각 (희망 시간대의 시작). */
    @Column(name = "walk_at", nullable = false)
    private LocalDateTime walkAt;

    /** 산책 종료 희망 시각 (희망 시간대의 끝). */
    @Column(name = "walk_until", nullable = false)
    private LocalDateTime walkUntil;

    /** 산책 소요 시간(분), 10~180. */
    @Column(name = "duration_minutes", nullable = false)
    private int durationMinutes;

    @Column(name = "price", nullable = false)
    private int price;

    /** 활동 지역 (도우미글만). */
    @Column(name = "active_region", length = 100)
    private String activeRegion;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private PostStatus status = PostStatus.OPEN;

    @Enumerated(EnumType.STRING)
    @Column(name = "visibility", nullable = false, length = 20)
    private PostVisibility visibility = PostVisibility.VISIBLE;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Builder
    private Post(Member member, PostType postType, Pet pet, String title, String content, String address,
                 double latitude, double longitude, LocalDateTime walkAt, LocalDateTime walkUntil,
                 int durationMinutes, int price, String activeRegion) {
        this.member = member;
        this.postType = postType;
        this.pet = pet;
        this.title = title;
        this.content = content;
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
        this.walkAt = walkAt;
        this.walkUntil = walkUntil;
        this.durationMinutes = durationMinutes;
        this.price = price;
        this.activeRegion = activeRegion;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /** 예약 확정 시 모집 상태를 MATCHED 로 바꾼다. */
    public void markMatched() {
        this.status = PostStatus.MATCHED;
    }

    /** 산책 취소 시 모집 상태를 CLOSED 로 바꾼다. */
    public void markClosed() {
        this.status = PostStatus.CLOSED;
    }

    // ===== 아래는 게시글 기능(작성자)에서 쓰는 메서드 =====

    /** 글 수정 (postType은 바꿀 수 없음). 견주글이면 pet, 도우미글이면 activeRegion을 쓴다. */
    public void update(Pet pet, String title, String content, String address, double latitude, double longitude,
                       LocalDateTime walkAt, LocalDateTime walkUntil, int durationMinutes, int price,
                       String activeRegion) {
        this.pet = pet;
        this.title = title;
        this.content = content;
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
        this.walkAt = walkAt;
        this.walkUntil = walkUntil;
        this.durationMinutes = durationMinutes;
        this.price = price;
        this.activeRegion = activeRegion;
    }

    /** 작성자 삭제 (소프트 삭제) */
    public void delete() {
        this.visibility = PostVisibility.DELETED;
    }

    public boolean isDeleted() {
        return visibility == PostVisibility.DELETED;
    }

    public boolean isHidden() {
        return visibility == PostVisibility.HIDDEN;
    }

    // ===== 아래는 관리자 기능(신고 처리)에서 쓰는 메서드 =====

    /** 관리자가 글을 숨기거나(HIDDEN) 다시 보이게(VISIBLE) 한다. 삭제(DELETED) 여부 검사는 서비스에서 한다. */
    public void changeVisibility(PostVisibility visibility) {
        this.visibility = visibility;
    }
}