package com.pawmate.reservation.repository;

import com.pawmate.reservation.entity.Reservation;
import java.time.LocalDateTime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    /**
     * 이 도우미에게 [start, end) 와 시간이 겹치는 확정된 예약이 있나.
     * 앞 산책의 종료 시각과 다음 산책의 시작 시각이 같은 것은 겹치지 않는 것으로 본다. (취소된 예약은 제외)
     */
    @Query("""
            select count(r) > 0 from Reservation r
            where r.helper.id = :helperId
              and r.status = com.pawmate.reservation.entity.ReservationStatus.CONFIRMED
              and r.walkAt < :end and r.walkEndAt > :start""")
    boolean existsHelperOverlap(@Param("helperId") Long helperId,
                                @Param("start") LocalDateTime start,
                                @Param("end") LocalDateTime end);

    /** 이 반려견에게 [start, end) 와 시간이 겹치는 확정된 예약이 있나. */
    @Query("""
            select count(r) > 0 from Reservation r
            where r.pet.id = :petId
              and r.status = com.pawmate.reservation.entity.ReservationStatus.CONFIRMED
              and r.walkAt < :end and r.walkEndAt > :start""")
    boolean existsPetOverlap(@Param("petId") Long petId,
                             @Param("start") LocalDateTime start,
                             @Param("end") LocalDateTime end);
}
