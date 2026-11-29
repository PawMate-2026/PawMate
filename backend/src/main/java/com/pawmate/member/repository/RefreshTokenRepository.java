package com.pawmate.member.repository;

import com.pawmate.member.entity.RefreshToken;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    /** 해시로 토큰 조회 (회원도 같이 가져옴) */
    @Query("select r from RefreshToken r join fetch r.member where r.tokenHash = :tokenHash")
    Optional<RefreshToken> findByTokenHashWithMember(@Param("tokenHash") String tokenHash);

    /**
     * 해시로 토큰 삭제. 지운 행 수를 돌려준다.
     * 같은 토큰으로 동시에 재발급을 요청해도 DB가 한 요청만 1을 받게 해 줘서, 토큰이 두 번 쓰이지 않는다.
     */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from RefreshToken r where r.tokenHash = :tokenHash")
    int deleteByTokenHash(@Param("tokenHash") String tokenHash);

    /** 내 토큰 중 하나만 삭제 (로그아웃) */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from RefreshToken r where r.tokenHash = :tokenHash and r.member.id = :memberId")
    int deleteByTokenHashAndMemberId(@Param("tokenHash") String tokenHash, @Param("memberId") Long memberId);

    /** 회원의 모든 토큰 삭제 (비밀번호 변경, 탈퇴 때 사용 예정) */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from RefreshToken r where r.member.id = :memberId")
    int deleteAllByMemberId(@Param("memberId") Long memberId);

    /** 회원의 만료된 토큰 정리 */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from RefreshToken r where r.member.id = :memberId and r.expiresAt < :now")
    int deleteExpiredByMemberId(@Param("memberId") Long memberId, @Param("now") LocalDateTime now);
}
