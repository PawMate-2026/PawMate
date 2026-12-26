package com.pawmate.walk.repository;

import com.pawmate.walk.entity.Walk;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WalkRepository extends JpaRepository<Walk, Long> {

    /** 상태를 바꾸기 전에 사용. 산책과 예약 행을 잠그고(SELECT ... FOR UPDATE) 조회한다. 트랜잭션 안에서만 호출. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select w from Walk w join fetch w.reservation where w.id = :id")
    Optional<Walk> findByIdForUpdate(@Param("id") Long id);

    /** 도우미가 완료를 요청한 지 오래돼서 자동 확정할 산책 번호들 (idx_walk_auto_confirm 인덱스 사용) */
    @Query("""
            select w.id from Walk w
            where w.walkStatus = com.pawmate.walk.entity.WalkStatus.WAITING_CONFIRM
              and w.completeRequestedAt <= :threshold
            order by w.completeRequestedAt""")
    List<Long> findIdsToAutoComplete(@Param("threshold") LocalDateTime threshold);

    /** 상태 조회용 (잠금 없음). 견주, 도우미, 글까지 한 번에 읽는다. */
    @Query("""
            select w from Walk w
              join fetch w.reservation r
              join fetch r.owner
              join fetch r.helper
              join fetch r.post
            where w.id = :id""")
    Optional<Walk> findDetailById(@Param("id") Long id);
}
