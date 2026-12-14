package com.pawmate.member.repository;

import com.pawmate.member.entity.DeviceToken;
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
}
