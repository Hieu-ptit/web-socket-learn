package com.example.websocketchat.repository;

import com.example.websocketchat.entity.ChatHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatHistoryRepository extends JpaRepository<ChatHistory, Long> {
    
    List<ChatHistory> findByRoomIdOrderBySentAtAsc(String roomId);
    
    List<ChatHistory> findByRoomIdAndMessageTypeOrderBySentAtDesc(String roomId, String messageType);
    
    void deleteByRoomId(String roomId);
}
