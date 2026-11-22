package com.pawmate.pet.entity;

import com.pawmate.member.entity.Member;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 반려견 (pet 테이블). 삭제는 deleted_at 만 채우는 소프트 삭제.
 * 사진(imageData)은 DB에 직접 저장한다. 목록 조회 때는 이 컬럼을 읽지 않도록 DTO 조회를 쓰는 것을 권장.
 */
@Entity
@Table(name = "pet")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Pet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "pet_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Column(name = "name", nullable = false, length = 30)
    private String name;

    @Column(name = "age", nullable = false)
    private int age;

    @Column(name = "breed", nullable = false, length = 50)
    private String breed;

    @Column(name = "weight", nullable = false, precision = 5, scale = 2)
    private BigDecimal weight;

    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = "walk_tendency", columnDefinition = "TEXT")
    private String walkTendency;

    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = "caution", columnDefinition = "TEXT")
    private String caution;

    @JdbcTypeCode(SqlTypes.LONGVARBINARY)
    @Column(name = "image_data", columnDefinition = "MEDIUMBLOB")
    private byte[] imageData;

    @Column(name = "image_content_type", length = 50)
    private String imageContentType;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** NULL 이면 사용 중, 값이 있으면 삭제된 반려견. */
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Builder
    private Pet(Member member, String name, int age, String breed, BigDecimal weight,
                String walkTendency, String caution, byte[] imageData, String imageContentType) {
        this.member = member;
        this.name = name;
        this.age = age;
        this.breed = breed;
        this.weight = weight;
        this.walkTendency = walkTendency;
        this.caution = caution;
        this.imageData = imageData;
        this.imageContentType = imageContentType;
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }

    /** 소프트 삭제. */
    public void delete() {
        this.deletedAt = LocalDateTime.now();
    }
}
