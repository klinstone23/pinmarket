package com.pinmarket.domain;
import jakarta.persistence.*;
import java.time.Instant; import java.util.UUID;
@Entity @Table(name="seller_profiles")
public class SellerProfile {
 @Id @Column(length=36) private String id=UUID.randomUUID().toString();
 @OneToOne(fetch=FetchType.LAZY) @JoinColumn(name="user_id",nullable=false,unique=true) private User user;
 @Column(name="shop_name",nullable=false,length=120) private String shopName;
 @Column(nullable=false,length=20) private String whatsapp;
 @Column(name="created_at",insertable=false,updatable=false) private Instant createdAt;
 @Column(name="updated_at",insertable=false,updatable=false) private Instant updatedAt;
 protected SellerProfile(){} public SellerProfile(String shopName,String whatsapp){this.shopName=shopName;this.whatsapp=whatsapp;}
 public String getId(){return id;} public User getUser(){return user;} public void setUser(User v){user=v;}
 public String getShopName(){return shopName;} public void setShopName(String v){shopName=v;} public String getWhatsapp(){return whatsapp;} public void setWhatsapp(String v){whatsapp=v;}
}
