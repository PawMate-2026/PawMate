package com.pawmate.member.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** POST /api/auth/signup 요청. 계정 + 도우미 프로필 + 반려견 1마리(견주 프로필) 모두 필수. */
public record SignupRequest(
        @NotBlank(message = "이메일은 필수입니다.")
        @Email(message = "이메일 형식이 올바르지 않습니다.")
        @Size(max = 100, message = "이메일은 100자 이하여야 합니다.")
        String email,

        @NotBlank(message = "비밀번호는 필수입니다.")
        @Size(min = 8, message = "비밀번호는 8자 이상이어야 합니다.")
        String password,

        @NotBlank(message = "닉네임은 필수입니다.")
        @Size(min = 2, max = 10, message = "닉네임은 2~10자여야 합니다.")
        String nickname,

        @NotBlank(message = "자기소개는 필수입니다.")
        String introduction,

        @NotBlank(message = "활동지역은 필수입니다.")
        @Size(max = 100, message = "활동지역은 100자 이하여야 합니다.")
        String activeRegion,

        @NotNull(message = "활동지역 위도는 필수입니다.")
        @DecimalMin(value = "-90", message = "위도는 -90 ~ 90 사이여야 합니다.")
        @DecimalMax(value = "90", message = "위도는 -90 ~ 90 사이여야 합니다.")
        Double activeRegionLatitude,

        @NotNull(message = "활동지역 경도는 필수입니다.")
        @DecimalMin(value = "-180", message = "경도는 -180 ~ 180 사이여야 합니다.")
        @DecimalMax(value = "180", message = "경도는 -180 ~ 180 사이여야 합니다.")
        Double activeRegionLongitude,

        @NotNull(message = "반려견 정보는 필수입니다.")
        @Valid
        SignupPetRequest pet
) {
}
