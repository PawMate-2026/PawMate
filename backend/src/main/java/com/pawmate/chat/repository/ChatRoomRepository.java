package com.pawmate.chat.repository;

import com.pawmate.chat.entity.ChatRoom;
import org.springframework.data.jpa.repository.JpaRepository;

/** 채팅방 저장소. 예약 확정에서 방을 찾을 때 쓴다. (채팅 API 담당이 메서드를 더 추가해도 된다) */
public interface ChatRoomRepository extends JpaRepository<ChatRoom, Long> {
}
