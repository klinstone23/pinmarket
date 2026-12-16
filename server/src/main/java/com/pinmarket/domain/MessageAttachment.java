package com.pinmarket.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "message_attachments", indexes = {
    @Index(name = "idx_message_attachments_message", columnList = "message_id"),
    @Index(name = "idx_message_attachments_owner", columnList = "owner_id")
})
public class MessageAttachment {

    @Id
    @Column(length = 36)
    private String id = UUID.randomUUID().toString();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "message_id", nullable = false)
    private Message message;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Column(name = "object_key", nullable = false, unique = true, length = 512)
    private String objectKey;

    @Column(name = "content_type", nullable = false, length = 100)
    private String contentType;

    @Column(name = "size_bytes", nullable = false)
    private long sizeBytes;

    @Column(name = "view_once", nullable = false)
    private boolean viewOnce = false;

    @Column(name = "recipient_viewed_at")
    private Instant recipientViewedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected MessageAttachment() {}

    public MessageAttachment(
        Message message,
        User owner,
        String objectKey,
        String contentType,
        long sizeBytes,
        boolean viewOnce
    ) {
        this.message = message;
        this.owner = owner;
        this.objectKey = objectKey;
        this.contentType = contentType;
        this.sizeBytes = sizeBytes;
        this.viewOnce = viewOnce;
        this.createdAt = Instant.now();
    }

    public String getId() { return id; }
    public Message getMessage() { return message; }
    public User getOwner() { return owner; }
    public String getObjectKey() { return objectKey; }
    public String getContentType() { return contentType; }
    public long getSizeBytes() { return sizeBytes; }
    public boolean isViewOnce() { return viewOnce; }
    public Instant getRecipientViewedAt() { return recipientViewedAt; }
    public Instant getCreatedAt() { return createdAt; }
}
