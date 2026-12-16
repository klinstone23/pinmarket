package com.pinmarket.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "stories")
public class Story {
    @Id
    @Column(length = 36)
    private String id = UUID.randomUUID().toString();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_id", nullable = false)
    private User seller;

    @Column(nullable = false, length = 300)
    private String caption;

    @Column(name = "object_key", unique = true, length = 512)
    private String objectKey;

    @Column(name = "background_style", nullable = false, length = 32)
    private String backgroundStyle = "ocean";

    @Column(name = "content_type", nullable = false, length = 100)
    private String contentType;

    @Column(name = "size_bytes", nullable = false)
    private long sizeBytes;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "is_official", nullable = false)
    private boolean official;

    protected Story() {}

    public Story(User seller, String caption, String objectKey,
                 String contentType, long sizeBytes, Instant expiresAt) {
        this.seller = seller;
        this.official = seller.hasRole("SUPER_ADMIN");
        this.caption = caption;
        this.objectKey = objectKey;
        this.contentType = contentType;
        this.sizeBytes = sizeBytes;
        this.expiresAt = expiresAt;
        this.backgroundStyle = "ocean";
    }

    public Story(User seller, String caption, String objectKey,
                 String contentType, long sizeBytes, Instant expiresAt,
                 String backgroundStyle) {
        this(seller, caption, objectKey, contentType, sizeBytes, expiresAt);
        this.backgroundStyle = backgroundStyle;
    }

    public String getId() { return id; }
    public User getSeller() { return seller; }
    public String getCaption() { return caption; }
    public String getObjectKey() { return objectKey; }
    public String getContentType() { return contentType; }
    public String getBackgroundStyle() { return backgroundStyle; }
    public long getSizeBytes() { return sizeBytes; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getExpiresAt() { return expiresAt; }
    public boolean isOfficial() { return official; }
}
