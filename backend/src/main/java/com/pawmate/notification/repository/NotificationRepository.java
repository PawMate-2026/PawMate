package com.pawmate.notification.repository;

import com.pawmate.notification.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    /** 내 알림 목록 (정렬·페이지는 Pageable로 넘김) */
    Page<Notification> findByMemberId(Long memberId, Pageable pageable);

    /** 안 읽은 알림 개수 (종 아이콘 숫자) */
    long countByMemberIdAndReadFalse(Long memberId);
}
