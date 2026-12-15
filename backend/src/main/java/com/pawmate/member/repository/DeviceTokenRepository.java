package com.pawmate.member.repository;

import com.pawmate.member.entity.DeviceToken;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DeviceTokenRepository extends JpaRepository<DeviceToken, Long> {

    /** 같은 FCM 토큰이 이미 있는지 (token은 UNIQUE) */
    Optional<DeviceToken> findByToken(String token);

    /** 회원 탈퇴 때 기기 토큰 전부 삭제 */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from DeviceToken d where d.member.id = :memberId")
    int deleteAllByMemberId(@Param("memberId") Long memberId);

    // ===== 아래는 알림 기능(푸시 보내기)에서 쓰는 메서드 =====

    /** 회원의 기기 토큰 전부 (회원 한 명이 여러 기기를 쓸 수 있음) */
    List<DeviceToken> findAllByMemberId(Long memberId);

    /** FCM이 "더 이상 없는 기기"라고 알려 준 토큰 지우기 (앱 삭제, 브라우저 알림 권한 해제 등) */
    @Modifying
    @Query("delete from DeviceToken d where d.token in :tokens")
    int deleteAllByTokenIn(@Param("tokens") Collection<String> tokens);
}
