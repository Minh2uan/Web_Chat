package com.appChat.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.appChat.entity.ChatRoom;


public interface ChatRoomRepository extends JpaRepository<ChatRoom, Long> {
	@Query("SELECT r FROM ChatRoom r " +
		       "WHERE (r.userA.userId = :id1 AND r.userB.userId = :id2) " +
		       "OR (r.userA.userId = :id2 AND r.userB.userId = :id1)")
		Optional<ChatRoom> findByUserIds(@Param("id1") Long id1, @Param("id2") Long id2);
}
