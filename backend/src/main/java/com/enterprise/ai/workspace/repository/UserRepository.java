package com.enterprise.ai.workspace.repository;
import com.enterprise.ai.workspace.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
public interface UserRepository extends JpaRepository<User,String> { java.util.Optional<User> findByEmail(String email); }