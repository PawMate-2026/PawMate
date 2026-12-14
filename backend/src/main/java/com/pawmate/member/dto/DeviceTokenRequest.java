package com.pawmate.member.dto;

import com.pawmate.member.entity.DevicePlatform;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** POST /api/members/me/devices 요청 */
public record DeviceTokenRequest(
        @NotBlank(message = "token은 필수입니다.")
        @Size(max = 255, message = "token은 255자 이하여야 합니다.")
        String token,

        @NotNull(message = "platform은 필수입니다. (WEB / ANDROID / IOS)")
        DevicePlatform platform
) {
}
