package com.pawmate.post.dto;

import com.pawmate.post.entity.PostStatus;
import com.pawmate.post.entity.PostType;

/** 지도 핀 하나. PostRepository.findPinsInBox가 JPQL(select new ...)로 바로 만든다. */
public record PostMapPin(
        Long postId,
        PostType postType,
        PostStatus status,
        String title,
        Double latitude,
        Double longitude,
        Integer price
) {
    /** JPQL이 부르는 생성자 (엔티티의 double·int 필드를 그대로 받음) */
    public PostMapPin(Long postId, PostType postType, PostStatus status, String title,
                      double latitude, double longitude, int price) {
        this(postId, postType, status, title, Double.valueOf(latitude), Double.valueOf(longitude),
                Integer.valueOf(price));
    }
}
