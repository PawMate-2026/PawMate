package com.pawmate.member.repository;

import com.pawmate.member.entity.Member;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MemberRepository extends JpaRepository<Member, Long> {

    /**
     * 회원 행을 잠그고(SELECT ... FOR UPDATE) 조회한다. 잔액을 바꾸기 전에 사용한다.
     * 반드시 트랜잭션 안에서 호출해야 한다.
     * 여러 회원을 한꺼번에 잠글 때는 member_id가 작은 순서로 잠근다. (교착 방지, API.md 구현 규칙)
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from Member m where m.id = :id")
    Optional<Member> findByIdForUpdate(@Param("id") Long id);

    /** 로그인용 이메일 조회 */
    Optional<Member> findByEmail(String email);

    /** 이메일 중복 확인 (탈퇴 회원은 이메일이 익명화되어 있어 걸리지 않음) */
    boolean existsByEmail(String email);

    /** 닉네임 중복 확인 */
    boolean existsByNickname(String nickname);
}
