package com.pawmate.member.dto;

import com.pawmate.member.entity.Member;

/** GET/PATCH /api/members/me/settings 응답 */
public record SettingsResponse(Boolean chatNotification, Boolean walkStatusNotification) {

    public static SettingsResponse from(Member m) {
        return new SettingsResponse(m.isChatNotification(), m.isWalkStatusNotification());
    }
}
