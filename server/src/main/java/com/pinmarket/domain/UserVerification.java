package com.pinmarket.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "user_verifications")
public class UserVerification {

    @Id
    @Column(name = "user_id", length = 36)
    private String userId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "granted_by", nullable = false)
    private User grantedBy;

    @Column(name = "verified_at", nullable = false, updatable = false)
    private Instant verifiedAt;

    protected UserVerification() {}

    public UserVerification(User user, User grantedBy) {
        this.user = user;
        this.grantedBy = grantedBy;
        this.verifiedAt = Instant.now();
    }

    public String getUserId() { return userId; }
    public User getUser() { return user; }
    public User getGrantedBy() { return grantedBy; }
    public Instant getVerifiedAt() { return verifiedAt; }
}
