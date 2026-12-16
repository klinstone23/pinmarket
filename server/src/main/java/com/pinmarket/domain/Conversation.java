package com.pinmarket.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "conversations",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_conversation_participants",
        columnNames = {"participant_a", "participant_b"}
    ))
public class Conversation {
    @Id
    @Column(length = 36)
    private String id = UUID.randomUUID().toString();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "participant_a", nullable = false)
    private User participantA;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "participant_b", nullable = false)
    private User participantB;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Conversation() {}

    public Conversation(User a, User b) {
        if (a.getId().compareTo(b.getId()) < 0) {
            participantA = a;
            participantB = b;
        } else {
            participantA = b;
            participantB = a;
        }
        createdAt = Instant.now();
        updatedAt = createdAt;
    }

    public String getId() { return id; }
    public User getParticipantA() { return participantA; }
    public User getParticipantB() { return participantB; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    public boolean includes(String userId) {
        return participantA.getId().equals(userId)
            || participantB.getId().equals(userId);
    }

    public User otherParticipant(String userId) {
        if (participantA.getId().equals(userId)) return participantB;
        if (participantB.getId().equals(userId)) return participantA;
        throw new org.springframework.security.access.AccessDeniedException(
            "You are not a participant in this conversation"
        );
    }

    public void touch() {
        updatedAt = Instant.now();
    }
}
