package com.pinmarket.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "notifications",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_notification_customer_event",
        columnNames = {"user_id", "publication_event_id"}
    ),
    indexes = @Index(
        name = "idx_notifications_user_read_created",
        columnList = "user_id,read_at,created_at"
    )
)
public class Notification {
    @Id
    @Column(length = 36)
    private String id = UUID.randomUUID().toString();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "publication_event_id")
    private PublicationEvent publicationEvent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;

    @Column(name = "notification_type", nullable = false, length = 50)
    private String type;

    @Column(nullable = false, length = 180)
    private String title;

    @Column(nullable = false, length = 500)
    private String message;

    @Column(name = "product_name", length = 180)
    private String productName;

    @Column(name = "product_image_url", length = 1024)
    private String productImageUrl;

    @Column(name = "product_price")
    private Long productPrice;

    @Column(name = "product_link", length = 1024)
    private String productLink;

    @Column(name = "target_type", length = 40)
    private String targetType;

    @Column(name = "target_id", length = 100)
    private String targetId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_id")
    private User actor;

    @Column(name = "read_at")
    private Instant readAt;

    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    protected Notification() {}

    // Existing product-publication notification constructor.
    public Notification(User user, PublicationEvent event, Product product, String link) {
        this.user = user;
        this.publicationEvent = event;
        this.product = product;
        this.type = "PRODUCT_PUBLISHED";
        this.title = "New on PinMarket";
        this.productName = product.getName();
        this.productImageUrl = product.getImages().isEmpty()
            ? null : product.getImages().get(0).getUrl();
        this.productPrice = product.getPrice();
        this.productLink = link;
        this.message = productName + " is now available for "
            + productPrice + " FCFA.";
        this.targetType = "PRODUCT";
        this.targetId = product.getId();
        this.actor = event.getActor();
    }

    // General notification constructor for follows, stories and messages.
    public Notification(
        User recipient,
        String type,
        String title,
        String message,
        String targetType,
        String targetId,
        User actor
    ) {
        this.user = recipient;
        this.type = type;
        this.title = title;
        this.message = message;
        this.targetType = targetType;
        this.targetId = targetId;
        this.actor = actor;
    }

    public String getId() { return id; }
    public User getUser() { return user; }
    public PublicationEvent getPublicationEvent() { return publicationEvent; }
    public Product getProduct() { return product; }
    public String getType() { return type; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public String getProductName() { return productName; }
    public String getProductImageUrl() { return productImageUrl; }
    public Long getProductPrice() { return productPrice; }
    public String getProductLink() { return productLink; }
    public String getTargetType() { return targetType; }
    public String getTargetId() { return targetId; }
    public User getActor() { return actor; }
    public Instant getReadAt() { return readAt; }
    public Instant getCreatedAt() { return createdAt; }

    public void markRead() {
        if (readAt == null) readAt = Instant.now();
    }
}
