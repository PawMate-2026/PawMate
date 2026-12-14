package com.pawmate.post.dto;

import java.util.List;

/** GET /api/posts/map 응답 { "pins": [...] } */
public record PostMapResponse(List<PostMapPin> pins) {
}
