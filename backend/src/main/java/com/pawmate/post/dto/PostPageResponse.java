package com.pawmate.post.dto;

import java.util.List;

/** GET /api/posts 응답 (페이지) */
public record PostPageResponse(
        List<PostSummaryResponse> content,
        int page,
        int size,
        long totalElements
) {
}
