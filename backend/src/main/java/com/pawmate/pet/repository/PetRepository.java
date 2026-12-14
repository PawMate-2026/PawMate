package com.pawmate.pet.repository;

import com.pawmate.pet.dto.PetImage;
import com.pawmate.pet.dto.PetOwnership;
import com.pawmate.pet.dto.PetResponse;
import com.pawmate.pet.entity.Pet;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * 반려견 저장소.
 *
 * 주의: Pet 엔티티를 통째로 조회(findById 등)하면 image_data(최대 2MB)까지 읽는다.
 * 그래서 조회는 필요한 컬럼만 고르는 DTO 쿼리(select new ...)로 하고,
 * 수정·삭제도 엔티티를 읽지 않는 update 쿼리로 한다. 사진은 findImage에서만 읽는다.
 */
public interface PetRepository extends JpaRepository<Pet, Long> {

    /** 내 반려견 목록 (삭제된 반려견 제외, 사진 데이터는 읽지 않음) */
    @Query("""
            select new com.pawmate.pet.dto.PetResponse(
                p.id, p.name, p.age, p.breed, p.weight, p.walkTendency, p.caution,
                case when p.imageContentType is not null then true else false end)
            from Pet p
            where p.member.id = :memberId and p.deletedAt is null
            order by p.id""")
    List<PetResponse> findResponsesByMemberId(@Param("memberId") Long memberId);

    /** 반려견 한 마리 (글 상세용, 삭제 여부와 상관없이) */
    @Query("""
            select new com.pawmate.pet.dto.PetResponse(
                p.id, p.name, p.age, p.breed, p.weight, p.walkTendency, p.caution,
                case when p.imageContentType is not null then true else false end)
            from Pet p
            where p.id = :petId""")
    Optional<PetResponse> findResponseById(@Param("petId") Long petId);

    /** 주인과 삭제 여부만 조회 */
    @Query("select new com.pawmate.pet.dto.PetOwnership(p.id, p.member.id, p.deletedAt) from Pet p where p.id = :petId")
    Optional<PetOwnership> findOwnershipById(@Param("petId") Long petId);

    /** 견주 프로필 완료 여부(ownerReady) 계산용: 삭제되지 않은 반려견 수 */
    long countByMemberIdAndDeletedAtIsNull(Long memberId);

    /** 사진 조회 (사진이 없으면 data가 null) */
    @Query("select new com.pawmate.pet.dto.PetImage(p.imageData, p.imageContentType) from Pet p where p.id = :petId")
    Optional<PetImage> findImage(@Param("petId") Long petId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            update Pet p set p.name = :name, p.age = :age, p.breed = :breed, p.weight = :weight,
                p.walkTendency = :walkTendency, p.caution = :caution
            where p.id = :petId""")
    int updateInfo(@Param("petId") Long petId, @Param("name") String name, @Param("age") int age,
                   @Param("breed") String breed, @Param("weight") BigDecimal weight,
                   @Param("walkTendency") String walkTendency, @Param("caution") String caution);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Pet p set p.imageData = :data, p.imageContentType = :contentType where p.id = :petId")
    int updateImage(@Param("petId") Long petId, @Param("data") byte[] data,
                    @Param("contentType") String contentType);

    /** 소프트 삭제 */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Pet p set p.deletedAt = :now where p.id = :petId and p.deletedAt is null")
    int softDelete(@Param("petId") Long petId, @Param("now") LocalDateTime now);

    /** 회원 탈퇴: 내 반려견 전부 삭제 처리하고 사진 데이터도 지움 */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            update Pet p set p.deletedAt = coalesce(p.deletedAt, :now), p.imageData = null, p.imageContentType = null
            where p.member.id = :memberId""")
    int softDeleteAllAndClearImages(@Param("memberId") Long memberId, @Param("now") LocalDateTime now);

    /** 반려견 삭제 가능 확인: 모집 중(OPEN)인 글에 쓰이고 있나 (작성자가 삭제한 글은 제외) */
    @Query("""
            select count(p) > 0 from Post p
            where p.pet.id = :petId
              and p.status = com.pawmate.post.entity.PostStatus.OPEN
              and p.visibility <> com.pawmate.post.entity.PostVisibility.DELETED""")
    boolean isUsedByOpenPost(@Param("petId") Long petId);

    /** 반려견 삭제 가능 확인: 진행 중인 산책(MATCHED, WALKING, WAITING_CONFIRM)이 있나 */
    @Query("""
            select count(w) > 0 from Walk w
            where w.reservation.pet.id = :petId
              and w.walkStatus in (com.pawmate.walk.entity.WalkStatus.MATCHED,
                                   com.pawmate.walk.entity.WalkStatus.WALKING,
                                   com.pawmate.walk.entity.WalkStatus.WAITING_CONFIRM)""")
    boolean isInActiveWalk(@Param("petId") Long petId);
}
