package com.pawmate.post.dto;

import com.pawmate.post.entity.PostType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * POST /api/posts (글 작성), PUT /api/posts/{postId} (글 수정) 요청.
 * 수정 때는 postType을 보내지 않는다. (보내도 무시)
 * 견주글은 petId, 도우미글은 activeRegion이 필수인데, 글 종류에 따라 달라서 Service에서 검사한다.
 */
public record PostRequest(
        PostType postType,

        @NotBlank(message = "제목은 필수입니다.")
        @Size(max = 100, message = "제목은 100자 이하여야 합니다.")
        String title,

        @NotBlank(message = "내용은 필수입니다.")
        String content,

        @NotBlank(message = "장소(address)는 필수입니다.")
        @Size(max = 255, message = "장소는 255자 이하여야 합니다.")
        String address,

        @NotNull(message = "위도는 필수입니다.")
        @DecimalMin(value = "-90", message = "위도는 -90 ~ 90 사이여야 합니다.")
        @DecimalMax(value = "90", message = "위도는 -90 ~ 90 사이여야 합니다.")
        Double latitude,

        @NotNull(message = "경도는 필수입니다.")
        @DecimalMin(value = "-180", message = "경도는 -180 ~ 180 사이여야 합니다.")
        @DecimalMax(value = "180", message = "경도는 -180 ~ 180 사이여야 합니다.")
        Double longitude,

        @NotNull(message = "산책 시작 가능 시각(walkAt)은 필수입니다.")
        LocalDateTime walkAt,

        @NotNull(message = "산책 종료 희망 시각(walkUntil)은 필수입니다.")
        LocalDateTime walkUntil,

        @NotNull(message = "산책 소요 시간(durationMinutes)은 필수입니다.")
        @Min(value = 10, message = "산책 소요 시간은 10분 ~ 180분이어야 합니다.")
        @Max(value = 180, message = "산책 소요 시간은 10분 ~ 180분이어야 합니다.")
        Integer durationMinutes,

        @NotNull(message = "금액(price)은 필수입니다.")
        @Min(value = 1, message = "금액은 1원 이상이어야 합니다.")
        Integer price,

        Long petId,

        @Size(max = 100, message = "활동 지역은 100자 이하여야 합니다.")
        String activeRegion
) {
}
