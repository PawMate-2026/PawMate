package com.pawmate.member.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

/** 회원 (member 테이블). 가상머니 잔액(balance)도 이 테이블에 있다. */
@Entity
@Table(name = "member")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "member_id")
    private Long id;

    @Column(name = "email", nullable = false, length = 100)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(name = "nickname", nullable = false, length = 30)
    private String nickname;

    @Column(name = "gender", length = 10)
    private String gender;

    @Column(name = "profile_image", length = 255)
    private String profileImage;

    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = "introduction", columnDefinition = "TEXT")
    private String introduction;

    @Column(name = "active_region", length = 100)
    private String activeRegion;

    @Column(name = "active_region_latitude")
    private Double activeRegionLatitude;

    @Column(name = "active_region_longitude")
    private Double activeRegionLongitude;

    @Enumerated(EnumType.STRING)
    @Column(name = "authority", nullable = false, length = 20)
    private MemberAuthority authority = MemberAuthority.USER;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private MemberStatus status = MemberStatus.ACTIVE;

    /** 가상머니 잔액(원). 변경은 반드시 addBalance / subtractBalance 로 하고, 호출 전에 회원 행을 잠근다(비관적 락). */
    @Column(name = "balance", nullable = false)
    private int balance = 0;

    @Column(name = "chat_notification", nullable = false)
    private boolean chatNotification = true;

    @Column(name = "walk_status_notification", nullable = false)
    private boolean walkStatusNotification = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "withdrawn_at")
    private LocalDateTime withdrawnAt;

    @Builder
    private Member(String email, String passwordHash, String nickname, String gender, String profileImage,
                   String introduction, String activeRegion, Double activeRegionLatitude,
                   Double activeRegionLongitude) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.nickname = nickname;
        this.gender = gender;
        this.profileImage = profileImage;
        this.introduction = introduction;
        this.activeRegion = activeRegion;
        this.activeRegionLatitude = activeRegionLatitude;
        this.activeRegionLongitude = activeRegionLongitude;
    }

    /** 잔액 증가 (충전, 지급, 환불). */
    public void addBalance(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("금액은 0보다 커야 합니다.");
        }
        this.balance += amount;
    }

    /** 잔액 차감 (보관). 잔액이 모자라면 예외. */
    public void subtractBalance(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("금액은 0보다 커야 합니다.");
        }
        if (this.balance < amount) {
            throw new IllegalStateException("잔액이 부족합니다.");
        }
        this.balance -= amount;
    }

    // ===== 아래는 회원 정보(마이페이지) 기능에서 쓰는 메서드 =====

    public boolean isActive() {
        return status == MemberStatus.ACTIVE;
    }

    /** 도우미 프로필 완료 여부: 자기소개와 활동지역이 비어 있지 않음 (API.md의 helperReady) */
    public boolean isHelperReady() {
        return introduction != null && !introduction.isBlank()
                && activeRegion != null && !activeRegion.isBlank();
    }

    public void changeNickname(String nickname) {
        this.nickname = nickname;
    }

    public void changeIntroduction(String introduction) {
        this.introduction = introduction;
    }

    public void changeActiveRegion(String activeRegion, Double latitude, Double longitude) {
        this.activeRegion = activeRegion;
        this.activeRegionLatitude = latitude;
        this.activeRegionLongitude = longitude;
    }

    /** 활동지역 이름은 그대로 두고 좌표만 바꿈 */
    public void changeActiveRegionCoordinates(Double latitude, Double longitude) {
        this.activeRegionLatitude = latitude;
        this.activeRegionLongitude = longitude;
    }

    public void changeChatNotification(boolean on) {
        this.chatNotification = on;
    }

    public void changeWalkStatusNotification(boolean on) {
        this.walkStatusNotification = on;
    }

    public void changeEmail(String email) {
        this.email = email;
    }

    public void changePasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    /**
     * 탈퇴: 행은 남기고 개인정보만 비운다. (API.md 회원 탈퇴)
     * 이메일·닉네임은 다른 사람이 다시 쓸 수 있게 회원번호가 들어간 값으로 바꾸고,
     * 비밀번호는 어떤 입력과도 맞지 않는 값으로 바꾼다.
     */
    public void withdraw(String unusablePasswordHash) {
        this.status = MemberStatus.WITHDRAWN;
        this.withdrawnAt = LocalDateTime.now();
        this.email = "withdrawn-" + id + "@deleted.pawmate";
        this.nickname = "탈퇴한회원" + id;
        this.passwordHash = unusablePasswordHash;
        this.introduction = null;
        this.activeRegion = null;
        this.activeRegionLatitude = null;
        this.activeRegionLongitude = null;
        this.profileImage = null;
        this.gender = null;
    }
}
