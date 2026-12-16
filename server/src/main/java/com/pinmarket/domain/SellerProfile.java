package com.pinmarket.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "seller_profiles")
public class SellerProfile {
    @Id
    @Column(length = 36)
    private String id = UUID.randomUUID().toString();

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "shop_name", nullable = false, length = 120)
    private String shopName;

    @Column(nullable = false, length = 20)
    private String whatsapp;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "logo_image_id")
    private ProductImage logoImage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cover_image_id")
    private ProductImage coverImage;

    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private Instant updatedAt;

    protected SellerProfile() {}

    public SellerProfile(String shopName, String whatsapp) {
        this.shopName = shopName;
        this.whatsapp = whatsapp;
    }

    public String getId() { return id; }
    public User getUser() { return user; }
    public void setUser(User value) { user = value; }

    public String getShopName() { return shopName; }
    public void setShopName(String value) { shopName = value; }

    public String getWhatsapp() { return whatsapp; }
    public void setWhatsapp(String value) { whatsapp = value; }

    public String getDescription() { return description; }
    public void setDescription(String value) { description = value; }

    public ProductImage getLogoImage() { return logoImage; }
    public void setLogoImage(ProductImage value) { logoImage = value; }

    public ProductImage getCoverImage() { return coverImage; }
    public void setCoverImage(ProductImage value) { coverImage = value; }
}
