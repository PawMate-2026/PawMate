package com.pawmate.member.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** 회원가입 요청 안의 pet (반려견 1마리) */
public record SignupPetRequest(
        @NotBlank(message = "반려견 이름은 필수입니다.")
        @Size(max = 30, message = "반려견 이름은 30자 이하여야 합니다.")
        String name,

        @NotNull(message = "반려견 나이는 필수입니다.")
        @Positive(message = "반려견 나이는 0보다 커야 합니다.")
        Integer age,

        @NotBlank(message = "견종은 필수입니다.")
        @Size(max = 50, message = "견종은 50자 이하여야 합니다.")
        String breed,

        @NotNull(message = "반려견 체중은 필수입니다.")
        @DecimalMin(value = "0", inclusive = false, message = "반려견 체중은 0보다 커야 합니다.")
        @Digits(integer = 3, fraction = 2, message = "체중은 999.99kg 이하, 소수점 둘째 자리까지 입력할 수 있습니다.")
        BigDecimal weight,

        String walkTendency,

        String caution
) {
}
