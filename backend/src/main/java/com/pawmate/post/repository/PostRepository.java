package com.pawmate.post.repository;

import com.pawmate.post.dto.PostMapPin;
import com.pawmate.post.dto.PostSummaryResponse;
import com.pawmate.post.entity.Post;
import com.pawmate.post.entity.PostStatus;
import com.pawmate.post.entity.PostType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PostRepository extends JpaRepository<Post, Long> {

    /**
     * 글 목록 (홈 화면). 숨김·삭제 글은 빼고, 조건이 null이면 그 조건은 무시한다.
     * region은 주소나 도우미글 활동지역에 들어 있는 글자로 찾는다.
     * 정렬은 Pageable로 넘긴다. (최신순)
     * 견주글의 반려견 요약도 같이 읽는다. (left join: 도우미글은 반려견이 없음. 사진 데이터는 안 읽음)
     */
    @Query(value = """
            select new com.pawmate.post.dto.PostSummaryResponse(
                p.id, p.postType, p.status, p.title, p.address, p.walkAt, p.walkUntil,
                p.durationMinutes, p.price, m.nickname, p.createdAt,
                pt.id, pt.name, pt.breed, pt.age,
                case when pt.imageContentType is not null then true else false end)
            from Post p join p.member m left join p.pet pt
            where p.visibility = com.pawmate.post.entity.PostVisibility.VISIBLE
              and (:type is null or p.postType = :type)
              and (:status is null or p.status = :status)
              and (:region is null or p.address like concat('%', :region, '%')
                                   or p.activeRegion like concat('%', :region, '%'))""",
            countQuery = """
            select count(p) from Post p
            where p.visibility = com.pawmate.post.entity.PostVisibility.VISIBLE
              and (:type is null or p.postType = :type)
              and (:status is null or p.status = :status)
              and (:region is null or p.address like concat('%', :region, '%')
                                   or p.activeRegion like concat('%', :region, '%'))""")
    Page<PostSummaryResponse> search(@Param("type") PostType type, @Param("status") PostStatus status,
                                     @Param("region") String region, Pageable pageable);

    /**
     * 지도 핀: 위도·경도 사각형 안의 글 (숨김·삭제 글 제외).
     * 사각형으로 먼저 좁히면 idx_post_geo 인덱스를 쓸 수 있다. 정확한 반경(원) 거르기는 PostService가 한다.
     */
    @Query("""
            select new com.pawmate.post.dto.PostMapPin(
                p.id, p.postType, p.status, p.title, p.latitude, p.longitude, p.price)
            from Post p
            where p.visibility = com.pawmate.post.entity.PostVisibility.VISIBLE
              and p.latitude between :minLat and :maxLat
              and p.longitude between :minLng and :maxLng
              and (:type is null or p.postType = :type)""")
    List<PostMapPin> findPinsInBox(@Param("minLat") double minLat, @Param("maxLat") double maxLat,
                                   @Param("minLng") double minLng, @Param("maxLng") double maxLng,
                                   @Param("type") PostType type);

    /** 글 + 작성자 (반려견은 지연 로딩이라 여기서 읽지 않음 → 사진 데이터도 안 읽힘) */
    @Query("select p from Post p join fetch p.member where p.id = :postId")
    Optional<Post> findWithMemberById(@Param("postId") Long postId);

    /** 탈퇴 가능 확인: 모집 중(OPEN)인 내 글이 있나 (작성자가 삭제한 글은 제외) */
    @Query("""
            select count(p) > 0 from Post p
            where p.member.id = :memberId
              and p.status = com.pawmate.post.entity.PostStatus.OPEN
              and p.visibility <> com.pawmate.post.entity.PostVisibility.DELETED""")
    boolean hasOpenPost(@Param("memberId") Long memberId);

    /** 글 삭제 가능 확인: 이 글로 확정된 산책이 아직 진행 중(MATCHED, WALKING, WAITING_CONFIRM)인가 */
    @Query("""
            select count(w) > 0 from Walk w
            where w.reservation.post.id = :postId
              and w.walkStatus in (com.pawmate.walk.entity.WalkStatus.MATCHED,
                                   com.pawmate.walk.entity.WalkStatus.WALKING,
                                   com.pawmate.walk.entity.WalkStatus.WAITING_CONFIRM)""")
    boolean hasActiveWalk(@Param("postId") Long postId);
}
