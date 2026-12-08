package com.pinmarket.domain;
import jakarta.persistence.*; import java.time.Instant; import java.util.UUID;
@Entity @Table(name="notifications",uniqueConstraints=@UniqueConstraint(name="uk_notification_customer_event",columnNames={"user_id","publication_event_id"}),indexes=@Index(name="idx_notifications_user_read_created",columnList="user_id,read_at,created_at"))
public class Notification {
 @Id @Column(length=36) private String id=UUID.randomUUID().toString();
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="user_id",nullable=false) private User user;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="publication_event_id",nullable=false) private PublicationEvent publicationEvent;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="product_id",nullable=false) private Product product;
 @Column(nullable=false,length=180) private String title; @Column(nullable=false,length=500) private String message;
 @Column(name="product_name",nullable=false,length=180) private String productName;
 @Column(name="product_image_url",length=1024) private String productImageUrl;
 @Column(name="product_price",nullable=false) private long productPrice;
 @Column(name="product_link",nullable=false,length=1024) private String productLink;
 @Column(name="read_at") private Instant readAt; @Column(name="created_at",insertable=false,updatable=false) private Instant createdAt;
 protected Notification(){}
 public Notification(User user,PublicationEvent event,Product product,String link){this.user=user;publicationEvent=event;this.product=product;title="New on PinMarket";productName=product.getName();productImageUrl=product.getImages().isEmpty()?null:product.getImages().get(0).getUrl();productPrice=product.getPrice();productLink=link;message=productName+" is now available for "+productPrice+" FCFA.";}
 public String getId(){return id;} public User getUser(){return user;} public Product getProduct(){return product;} public String getTitle(){return title;} public String getMessage(){return message;} public String getProductName(){return productName;} public String getProductImageUrl(){return productImageUrl;} public long getProductPrice(){return productPrice;} public String getProductLink(){return productLink;} public Instant getReadAt(){return readAt;} public Instant getCreatedAt(){return createdAt;} public void markRead(){if(readAt==null)readAt=Instant.now();}
}
