package com.enterprise.ai.workspace.repository;
import com.enterprise.ai.workspace.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;
public interface DocumentRepository extends JpaRepository<Document,String> { java.util.List<Document> findByWorkspaceId(String id); }