package com.pawmate.post.service;

import com.pawmate.common.exception.ApiException;
import com.pawmate.common.security.AuthMember;
import com.pawmate.member.entity.Member;
import com.pawmate.member.service.MemberService;
import com.pawmate.pet.dto.PetResponse;
import com.pawmate.pet.entity.Pet;
import com.pawmate.pet.repository.PetRepository;
import com.pawmate.pet.service.PetService;
import com.pawmate.post.dto.PostDetailResponse;
import com.pawmate.post.dto.PostIdResponse;
import com.pawmate.post.dto.PostMapPin;
import com.pawmate.post.dto.PostMapResponse;
import com.pawmate.post.dto.PostPageResponse;
import com.pawmate.post.dto.PostRequest;
import com.pawmate.post.dto.PostSummaryResponse;
import com.pawmate.post.entity.Post;
import com.pawmate.post.entity.PostStatus;
import com.pawmate.post.entity.PostType;
import com.pawmate.post.repository.PostRepository;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 게시글 (견주글/도우미글). 둘 다 /api/posts를 쓰고 postType으로 구분한다.
 *
 * - 숨김(HIDDEN)·삭제(DELETED) 글은 목록·상세에서 빠진다. 관리자는 상세에서 HIDDEN 글도 볼 수 있다.
 * - 글 작성은 견주 프로필(반려견 1마리 이상)과 도우미 프로필(자기소개·활동지역)이 모두 있어야 한다.
 * - 반려견은 사진 데이터를 읽지 않도록 엔티티 대신 DTO(PetResponse)로 조회한다.
 */
@Service
@RequiredArgsConstructor
public class PostService {

    private static final int MAX_PAGE_SIZE = 100;
    private static final int DEFAULT_MAP_RADIUS_M = 3000;   // API.md 기본값
    private static final int MAX_MAP_RADIUS_M = 20_000;     // 너무 넓게 찾지 않도록 20km까지
    private static final int MAX_MAP_PINS = 300;            // 핀이 너무 많으면 지도가 느려져서 가까운 300개까지
    private static final double EARTH_RADIUS_M = 6_371_000;

    private final PostRepository postRepository;
    private final PetRepository petRepository;
    private final PetService petService;
    private final MemberService memberService;

    /** 글 목록 (최신순) */
    @Transactional(readOnly = true)
    public PostPageResponse search(PostType type, PostStatus status, String region, int page, int size) {
        if (page < 0 || size < 1 || size > MAX_PAGE_SIZE) {
            throw ApiException.badRequest("page는 0 이상, size는 1 이상 " + MAX_PAGE_SIZE + " 이하여야 합니다.");
        }
        String keyword = (region == null || region.isBlank()) ? null : region.strip();
        Page<PostSummaryResponse> result = postRepository.search(type, status, keyword,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt", "id")));
        return new PostPageResponse(result.getContent(), page, size, result.getTotalElements());
    }

    /**
     * 지도용 글 위치 (중심 좌표 기준 반경 안, 가까운 순, 최대 MAX_MAP_PINS개).
     * 1) 반경을 감싸는 위도·경도 사각형으로 DB에서 좁히고 2) 실제 거리(하버사인 공식)로 원 밖을 뺀다.
     */
    @Transactional(readOnly = true)
    public PostMapResponse getMapPins(Double latitude, Double longitude, Integer radius, PostType type) {
        if (latitude == null || longitude == null) {
            throw ApiException.badRequest("지도 중심 좌표(latitude, longitude)는 필수입니다.");
        }
        if (latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) {
            throw ApiException.badRequest("위도는 -90 ~ 90, 경도는 -180 ~ 180 사이여야 합니다.");
        }
        int r = (radius == null) ? DEFAULT_MAP_RADIUS_M : radius;
        if (r < 1 || r > MAX_MAP_RADIUS_M) {
            throw ApiException.badRequest("반경(radius)은 1 ~ " + MAX_MAP_RADIUS_M + "m 사이여야 합니다.");
        }

        // 위도 1도 ≈ 111km. 경도 1도는 위도가 높을수록 짧아진다(× cos 위도).
        double latDelta = r / 111_320.0;
        double lngDelta = r / (111_320.0 * Math.max(Math.cos(Math.toRadians(latitude)), 0.01));
        List<PostMapPin> pins = postRepository.findPinsInBox(
                latitude - latDelta, latitude + latDelta, longitude - lngDelta, longitude + lngDelta, type);

        return new PostMapResponse(pins.stream()
                .map(pin -> Map.entry(pin, distanceMeters(latitude, longitude, pin.latitude(), pin.longitude())))
                .filter(e -> e.getValue() <= r)
                .sorted(Map.Entry.comparingByValue())
                .limit(MAX_MAP_PINS)
                .map(Map.Entry::getKey)
                .toList());
    }

    /** 두 좌표 사이 거리(m), 하버사인 공식 */
    private static double distanceMeters(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return 2 * EARTH_RADIUS_M * Math.asin(Math.sqrt(a));
    }

    /** 글 상세. 없거나 삭제·숨김된 글은 404 (관리자는 숨김 글 조회 가능) */
    @Transactional(readOnly = true)
    public PostDetailResponse getDetail(AuthMember me, Long postId) {
        Post post = postRepository.findWithMemberById(postId)
                .filter(p -> !p.isDeleted())
                .filter(p -> !p.isHidden() || me.isAdmin())
                .orElseThrow(() -> ApiException.notFound("글을 찾을 수 없습니다."));

        PetResponse pet = null;
        if (post.getPostType() == PostType.OWNER_POST && post.getPet() != null) {
            // post.getPet().getId()는 지연 로딩 프록시에서 id만 꺼내므로 Pet 행(사진 포함)을 읽지 않는다.
            pet = petRepository.findResponseById(post.getPet().getId()).orElse(null);
        }
        return PostDetailResponse.of(post, pet);
    }

    /** 글 작성 */
    @Transactional
    public PostIdResponse create(Long memberId, PostRequest request) {
        if (request.postType() == null) {
            throw ApiException.badRequest("글 종류(postType)는 필수입니다. (OWNER_POST / HELPER_POST)");
        }
        validateTimes(request);
        validateTypeFields(request.postType(), request);

        Member member = memberService.getActiveMember(memberId);
        requireProfileReady(member);

        Pet pet = resolvePet(memberId, request.postType(), request.petId());
        Post post = postRepository.save(Post.builder()
                .member(member)
                .postType(request.postType())
                .pet(pet)
                .title(request.title().strip())
                .content(request.content().strip())
                .address(request.address().strip())
                .latitude(request.latitude())
                .longitude(request.longitude())
                .walkAt(request.walkAt())
                .walkUntil(request.walkUntil())
                .durationMinutes(request.durationMinutes())
                .price(request.price())
                .activeRegion(activeRegionOf(request.postType(), request))
                .build());
        return new PostIdResponse(post.getId());
    }

    /** 글 수정 (작성자 본인만, 모집 중인 글만). postType은 바꿀 수 없다. */
    @Transactional
    public PostIdResponse update(Long memberId, Long postId, PostRequest request) {
        Post post = getMyPost(memberId, postId);
        if (post.getStatus() != PostStatus.OPEN) {
            throw ApiException.badRequest("이미 매칭되었거나 마감된 글은 수정할 수 없습니다.");
        }
        validateTimes(request);
        validateTypeFields(post.getPostType(), request);

        Pet pet = resolvePet(memberId, post.getPostType(), request.petId());
        post.update(pet, request.title().strip(), request.content().strip(), request.address().strip(),
                request.latitude(), request.longitude(), request.walkAt(), request.walkUntil(),
                request.durationMinutes(), request.price(), activeRegionOf(post.getPostType(), request));
        return new PostIdResponse(post.getId());
    }

    /** 글 삭제 (소프트 삭제). 매칭된 글인데 산책이 아직 진행 중이면 400 */
    @Transactional
    public void delete(Long memberId, Long postId) {
        Post post = getMyPost(memberId, postId);
        if (post.getStatus() == PostStatus.MATCHED && postRepository.hasActiveWalk(postId)) {
            throw ApiException.badRequest("진행 중인 산책이 있는 글은 삭제할 수 없습니다.");
        }
        post.delete();
    }

    /** 내 글 조회: 없거나 삭제됨 404, 남의 글 403 */
    private Post getMyPost(Long memberId, Long postId) {
        Post post = postRepository.findById(postId)
                .filter(p -> !p.isDeleted())
                .orElseThrow(() -> ApiException.notFound("글을 찾을 수 없습니다."));
        if (!post.getMember().getId().equals(memberId)) {
            throw ApiException.forbidden("내 글만 수정·삭제할 수 있습니다.");
        }
        return post;
    }

    /** 시간 규칙: walkAt은 지금 이후, walkUntil은 walkAt 이후, 소요 시간은 시간대 길이 이하 */
    private void validateTimes(PostRequest request) {
        if (!request.walkAt().isAfter(LocalDateTime.now())) {
            throw ApiException.badRequest("산책 시작 가능 시각(walkAt)은 지금보다 이후여야 합니다.");
        }
        if (!request.walkUntil().isAfter(request.walkAt())) {
            throw ApiException.badRequest("산책 종료 희망 시각(walkUntil)은 walkAt보다 뒤여야 합니다.");
        }
        long windowMinutes = Duration.between(request.walkAt(), request.walkUntil()).toMinutes();
        if (request.durationMinutes() > windowMinutes) {
            throw ApiException.badRequest("산책 소요 시간이 가능한 시간대(walkAt ~ walkUntil)보다 깁니다.");
        }
    }

    /** 견주글은 petId, 도우미글은 activeRegion 필수 */
    private void validateTypeFields(PostType type, PostRequest request) {
        if (type == PostType.OWNER_POST && request.petId() == null) {
            throw ApiException.badRequest("견주 글은 반려견(petId)이 필수입니다.");
        }
        if (type == PostType.HELPER_POST && (request.activeRegion() == null || request.activeRegion().isBlank())) {
            throw ApiException.badRequest("도우미 글은 활동 지역(activeRegion)이 필수입니다.");
        }
    }

    /** 글 작성 조건: 견주 프로필과 도우미 프로필이 모두 완료 (아니면 403 PROFILE_INCOMPLETE) */
    private void requireProfileReady(Member member) {
        boolean ownerReady = memberService.isOwnerReady(member.getId());
        boolean helperReady = member.isHelperReady();
        if (!ownerReady || !helperReady) {
            throw ApiException.forbidden("PROFILE_INCOMPLETE", "견주·도우미 프로필을 먼저 완성해 주세요.",
                    Map.of("ownerReady", ownerReady, "helperReady", helperReady));
        }
    }

    /**
     * 견주글이면 내 반려견인지 확인하고 연결할 Pet을 돌려준다. 도우미글이면 null.
     * getReferenceById는 DB를 읽지 않고 id만 가진 프록시를 만들어서 사진 데이터를 읽지 않는다.
     */
    private Pet resolvePet(Long memberId, PostType type, Long petId) {
        if (type != PostType.OWNER_POST) {
            return null;
        }
        petService.requireMyActivePet(memberId, petId);
        return petRepository.getReferenceById(petId);
    }

    private static String activeRegionOf(PostType type, PostRequest request) {
        return type == PostType.HELPER_POST ? request.activeRegion().strip() : null;
    }
}
