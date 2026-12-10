package com.pawmate.post.repository;

import com.pawmate.post.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 게시글 저장소.
 * 지금은 신고 기능에서 글 존재 여부만 확인하려고 기본 메서드(findById)만 쓴다.
 * 게시글 목록·지도 조회 메서드는 게시글 담당이 이어서 추가한다.
 */
public interface PostRepository extends JpaRepository<Post, Long> {
}
