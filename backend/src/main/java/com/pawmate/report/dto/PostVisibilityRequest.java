package com.pawmate.report.dto;

import com.pawmate.post.entity.PostVisibility;
import jakarta.validation.constraints.NotNull;

/** PATCH /api/admin/posts/{postId}/visibility 요청. VISIBLE 또는 HIDDEN만 받는다 (DELETED는 서비스에서 막음). */
public record PostVisibilityRequest(
        @NotNull(message = "노출 상태를 선택해 주세요.")
        PostVisibility visibility
) {
}
