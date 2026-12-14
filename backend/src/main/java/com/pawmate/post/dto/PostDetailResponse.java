package com.pawmate.post.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.pawmate.pet.dto.PetResponse;
import com.pawmate.post.entity.Post;
import com.pawmate.post.entity.PostStatus;
import com.pawmate.post.entity.PostType;
import java.time.LocalDateTime;

/**
 * GET /api/posts/{postId} 응답.
 * 견주글은 pet만, 도우미글은 activeRegion만 들어간다. (없는 쪽은 JSON에서 빠짐)
 */
public record PostDetailResponse(
        Long postId,
        PostType postType,
        PostStatus status,
        String title,
        String content,
        String address,
        Double latitude,
        Double longitude,
        LocalDateTime walkAt,
        LocalDateTime walkUntil,
        Integer durationMinutes,
        Integer price,
        Author author,
        @JsonInclude(JsonInclude.Include.NON_NULL) PetResponse pet,
        @JsonInclude(JsonInclude.Include.NON_NULL) String activeRegion,
        LocalDateTime createdAt
) {
    /** 응답 안의 author 객체 */
    public record Author(Long memberId, String nickname) {
    }

    public static PostDetailResponse of(Post p, PetResponse pet) {
        boolean ownerPost = p.getPostType() == PostType.OWNER_POST;
        return new PostDetailResponse(p.getId(), p.getPostType(), p.getStatus(), p.getTitle(), p.getContent(),
                p.getAddress(), p.getLatitude(), p.getLongitude(), p.getWalkAt(), p.getWalkUntil(),
                p.getDurationMinutes(), p.getPrice(),
                new Author(p.getMember().getId(), p.getMember().getNickname()),
                ownerPost ? pet : null,
                ownerPost ? null : p.getActiveRegion(),
                p.getCreatedAt());
    }
}
