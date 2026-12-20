package com.enterprise.ai.workspace.repository;
import com.enterprise.ai.workspace.entity.DocumentChunk;
import org.springframework.data.jpa.repository.JpaRepository;
public interface DocumentChunkRepository extends JpaRepository<DocumentChunk,String> { java.util.List<DocumentChunk> findByWorkspaceId(String id); void deleteByDocumentId(String id); void deleteByWorkspaceId(String id); }