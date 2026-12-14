package com.pawmate.member.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

/** PATCH /api/members/me 요청. 바꿀 필드만 보낸다. (null = 그대로 둠) */
public record UpdateProfileRequest(
        @Size(min = 2, max = 10, message = "닉네임은 2~10자여야 합니다.")
        String nickname,

        String introduction,

        @Size(max = 100, message = "활동지역은 100자 이하여야 합니다.")
        String activeRegion,

        @DecimalMin(value = "-90", message = "위도는 -90 ~ 90 사이여야 합니다.")
        @DecimalMax(value = "90", message = "위도는 -90 ~ 90 사이여야 합니다.")
        Double activeRegionLatitude,

        @DecimalMin(value = "-180", message = "경도는 -180 ~ 180 사이여야 합니다.")
        @DecimalMax(value = "180", message = "경도는 -180 ~ 180 사이여야 합니다.")
        Double activeRegionLongitude
) {
}
