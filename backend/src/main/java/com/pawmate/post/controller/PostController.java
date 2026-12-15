package com.pawmate.post.controller;

import com.pawmate.common.exception.ApiException;
import com.pawmate.common.security.AuthMember;
import com.pawmate.post.dto.PostDetailResponse;
import com.pawmate.post.dto.PostIdResponse;
import com.pawmate.post.dto.PostMapResponse;
import com.pawmate.post.dto.PostPageResponse;
import com.pawmate.post.dto.PostRequest;
import com.pawmate.post.entity.PostStatus;
import com.pawmate.post.entity.PostType;
import com.pawmate.post.service.PostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    /** 글 목록 (홈 화면). type, status에 없는 값을 보내면 400 */
    @GetMapping
    public PostPageResponse search(@AuthenticationPrincipal AuthMember me,
                                   @RequestParam(required = false) PostType type,
                                   @RequestParam(required = false) String region,
                                   @RequestParam(required = false) PostStatus status,
                                   @RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "10") int size) {
        requireLogin(me);
        return postService.search(type, status, region, page, size);
    }

    /** 지도용 글 위치 (중심 좌표 기준 반경 안). "/map"이 "/{postId}"보다 구체적이라 먼저 매칭된다. */
    @GetMapping("/map")
    public PostMapResponse getMapPins(@AuthenticationPrincipal AuthMember me,
                                      @RequestParam(required = false) Double latitude,
                                      @RequestParam(required = false) Double longitude,
                                      @RequestParam(required = false) Integer radius,
                                      @RequestParam(required = false) PostType type) {
        requireLogin(me);
        return postService.getMapPins(latitude, longitude, radius, type);
    }

    /** 글 상세 */
    @GetMapping("/{postId}")
    public PostDetailResponse getDetail(@AuthenticationPrincipal AuthMember me, @PathVariable Long postId) {
        requireLogin(me);
        return postService.getDetail(me, postId);
    }

    /** 글 작성 */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PostIdResponse create(@AuthenticationPrincipal AuthMember me, @Valid @RequestBody PostRequest request) {
        return postService.create(requireLogin(me), request);
    }

    /** 글 수정 */
    @PutMapping("/{postId}")
    public PostIdResponse update(@AuthenticationPrincipal AuthMember me, @PathVariable Long postId,
                                 @Valid @RequestBody PostRequest request) {
        return postService.update(requireLogin(me), postId, request);
    }

    /** 글 삭제 (소프트 삭제) */
    @DeleteMapping("/{postId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal AuthMember me, @PathVariable Long postId) {
        postService.delete(requireLogin(me), postId);
    }

    /** permit-all 모드에서 토큰/X-Test-Member-Id 헤더 없이 부르면 me가 null이다. */
    private Long requireLogin(AuthMember me) {
        if (me == null) {
            throw ApiException.unauthorized("인증이 필요합니다.");
        }
        return me.memberId();
    }
}
