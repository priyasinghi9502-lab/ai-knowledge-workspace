package com.enterprise.ai.workspace.repository;
import com.enterprise.ai.workspace.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ChatMessageRepository extends JpaRepository<ChatMessage,String> {  }