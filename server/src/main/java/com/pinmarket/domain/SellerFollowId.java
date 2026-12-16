package com.pinmarket.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class SellerFollowId implements Serializable {
    @Column(name = "follower_id", length = 36)
    private String followerId;

    @Column(name = "seller_id", length = 36)
    private String sellerId;

    protected SellerFollowId() {}

    public SellerFollowId(String followerId, String sellerId) {
        this.followerId = followerId;
        this.sellerId = sellerId;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof SellerFollowId that)) return false;
        return Objects.equals(followerId, that.followerId)
            && Objects.equals(sellerId, that.sellerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(followerId, sellerId);
    }
}
