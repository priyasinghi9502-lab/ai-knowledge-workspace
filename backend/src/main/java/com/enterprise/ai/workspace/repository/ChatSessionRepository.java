package com.enterprise.ai.workspace.repository;
import com.enterprise.ai.workspace.entity.ChatSession;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ChatSessionRepository extends JpaRepository<ChatSession,String> { void deleteByWorkspaceId(String id); }