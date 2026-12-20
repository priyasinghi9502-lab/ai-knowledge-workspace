package com.enterprise.ai.workspace.repository;
import com.enterprise.ai.workspace.entity.Workspace;
import org.springframework.data.jpa.repository.JpaRepository;
public interface WorkspaceRepository extends JpaRepository<Workspace,String> {  }