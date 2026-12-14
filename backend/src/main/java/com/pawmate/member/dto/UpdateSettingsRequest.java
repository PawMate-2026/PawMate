package com.pawmate.member.dto;

/** PATCH /api/members/me/settings 요청. 바꿀 항목만 보낸다. (null = 그대로) */
public record UpdateSettingsRequest(Boolean chatNotification, Boolean walkStatusNotification) {
}
