package com.pawmate.post.dto;

import com.pawmate.post.entity.PostStatus;
import com.pawmate.post.entity.PostType;
import java.time.LocalDateTime;

/** 글 목록의 한 줄. PostRepository.search가 JPQL(select new ...)로 바로 만든다. */
public record PostSummaryResponse(
        Long postId,
        PostType postType,
        PostStatus status,
        String title,
        String address,
        LocalDateTime walkAt,
        LocalDateTime walkUntil,
        Integer durationMinutes,
        Integer price,
        String authorNickname,
        LocalDateTime createdAt
) {
    /** JPQL이 부르는 생성자 (엔티티의 int 필드를 그대로 받음) */
    public PostSummaryResponse(Long postId, PostType postType, PostStatus status, String title, String address,
                               LocalDateTime walkAt, LocalDateTime walkUntil, int durationMinutes, int price,
                               String authorNickname, LocalDateTime createdAt) {
        this(postId, postType, status, title, address, walkAt, walkUntil, Integer.valueOf(durationMinutes),
                Integer.valueOf(price), authorNickname, createdAt);
    }
}
