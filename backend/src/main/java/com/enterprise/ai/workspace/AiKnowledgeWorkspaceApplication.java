package com.enterprise.ai.workspace;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class AiKnowledgeWorkspaceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiKnowledgeWorkspaceApplication.class, args);
    }
}
