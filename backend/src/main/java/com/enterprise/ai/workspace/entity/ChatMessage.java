package com.enterprise.ai.workspace.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "chat_messages")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private ChatSession chatSession;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MessageSender sender; // USER, ASSISTANT, SYSTEM

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    @Column(columnDefinition = "TEXT")
    private String citationsJson; // Structured JSON with matched chunks and relevance scores

    private LocalDateTime timestamp;

    public enum MessageSender {
        USER,
        ASSISTANT,
        SYSTEM
    }

    @PrePersist
    public void onCreate() {
        this.timestamp = LocalDateTime.now();
    }
}
