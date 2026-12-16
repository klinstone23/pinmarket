package com.pinmarket.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "seller_follows")
public class SellerFollow {
    @EmbeddedId
    private SellerFollowId id;

    @MapsId("followerId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "follower_id", nullable = false)
    private User follower;

    @MapsId("sellerId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_id", nullable = false)
    private User seller;

    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    protected SellerFollow() {}

    public SellerFollow(User follower, User seller) {
        this.follower = follower;
        this.seller = seller;
        this.id = new SellerFollowId(follower.getId(), seller.getId());
    }

    public User getFollower() { return follower; }
    public User getSeller() { return seller; }
    public Instant getCreatedAt() { return createdAt; }
}
