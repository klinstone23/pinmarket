package com.pinmarket.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "verification_audit_logs")
public class VerificationAuditLog {

    @Id
    @Column(length = 36)
    private String id = UUID.randomUUID().toString();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_id", nullable = false)
    private User actor;

    @Column(nullable = false, length = 16)
    private String action;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected VerificationAuditLog() {}

    public VerificationAuditLog(User user, User actor, String action) {
        this.user = user;
        this.actor = actor;
        this.action = action;
        this.createdAt = Instant.now();
    }

    public String getId() { return id; }
    public User getUser() { return user; }
    public User getActor() { return actor; }
    public String getAction() { return action; }
    public Instant getCreatedAt() { return createdAt; }
}
