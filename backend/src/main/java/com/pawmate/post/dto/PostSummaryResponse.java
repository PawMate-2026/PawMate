package com.pawmate.post.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.pawmate.pet.dto.PetResponse;
import com.pawmate.post.entity.PostStatus;
import com.pawmate.post.entity.PostType;
import java.time.LocalDateTime;

/**
 * 글 목록의 한 줄. PostRepository.search가 JPQL(select new ...)로 바로 만든다.
 * 견주글에는 반려견 요약(pet)이 붙고, 도우미글에는 pet이 JSON에서 빠진다.
 */
public record PostSummaryResponse(
        Long postId,
        PostType postType,
        PostStatus status,
        String title,
        String address,
        LocalDateTime walkAt,
        LocalDateTime walkUntil,
        Integer durationMinutes,
        Integer price,
        String authorNickname,
        LocalDateTime createdAt,
        @JsonInclude(JsonInclude.Include.NON_NULL) PetSummary pet
) {
    /** 목록용 반려견 요약 (사진은 주소만, 없으면 null) */
    public record PetSummary(Long petId, String name, String breed, Integer age, String imageUrl) {
    }

    /**
     * JPQL이 부르는 생성자. 반려견은 left join이라 도우미글이면 pet 값들이 전부 null로 들어온다.
     * 사진 데이터(image_data)는 읽지 않고 "사진이 있는지"만 받는다.
     */
    public PostSummaryResponse(Long postId, PostType postType, PostStatus status, String title, String address,
                               LocalDateTime walkAt, LocalDateTime walkUntil, Integer durationMinutes,
                               Integer price, String authorNickname, LocalDateTime createdAt,
                               Long petId, String petName, String petBreed, Integer petAge,
                               Boolean petHasImage) {
        this(postId, postType, status, title, address, walkAt, walkUntil, durationMinutes, price,
                authorNickname, createdAt,
                petId == null ? null : new PetSummary(petId, petName, petBreed, petAge,
                        Boolean.TRUE.equals(petHasImage) ? PetResponse.imageUrlOf(petId) : null));
    }
}
