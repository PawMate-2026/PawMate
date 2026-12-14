package com.pawmate.report.dto;

import com.pawmate.post.entity.Post;
import com.pawmate.post.entity.PostVisibility;

/** PATCH /api/admin/posts/{postId}/visibility 응답 */
public record PostVisibilityResponse(
        Long postId,
        PostVisibility visibility
) {
    public static PostVisibilityResponse from(Post post) {
        return new PostVisibilityResponse(post.getId(), post.getVisibility());
    }
}
