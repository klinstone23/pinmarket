package com.pinmarket.domain;
import jakarta.persistence.*; import java.time.Instant; import java.util.UUID;
@Entity @Table(name="product_images")
public class ProductImage {
 @Id @Column(length=36) private String id=UUID.randomUUID().toString();
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="product_id") private Product product;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="owner_id",nullable=false) private User owner;
 @Column(name="object_key",nullable=false,unique=true,length=512) private String objectKey;
 @Column(name="content_type",nullable=false,length=100) private String contentType;
 @Column(name="size_bytes",nullable=false) private long sizeBytes;
 @Column(name="created_at",insertable=false,updatable=false) private Instant createdAt;
 protected ProductImage(){} public ProductImage(User owner,String key,String type,long size){this.owner=owner;objectKey=key;contentType=type;sizeBytes=size;}
 public String getId(){return id;} public Product getProduct(){return product;} public void setProduct(Product v){product=v;} public User getOwner(){return owner;} public String getObjectKey(){return objectKey;} public String getContentType(){return contentType;} public long getSizeBytes(){return sizeBytes;} public String getUrl(){return "/api/uploads/"+id;}
}
