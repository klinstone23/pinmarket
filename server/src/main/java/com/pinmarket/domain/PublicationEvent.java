package com.pinmarket.domain;
import jakarta.persistence.*; import java.time.Instant; import java.util.UUID;
@Entity @Table(name="publication_events",uniqueConstraints=@UniqueConstraint(name="uk_publication_product_event",columnNames={"product_id","event_number"}))
public class PublicationEvent {
 @Id @Column(length=36) private String id=UUID.randomUUID().toString();
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="product_id",nullable=false) private Product product;
 @Column(name="event_number",nullable=false) private int eventNumber;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="actor_id",nullable=false) private User actor;
 @Column(name="created_at",insertable=false,updatable=false) private Instant createdAt;
 protected PublicationEvent(){} public PublicationEvent(Product product,int eventNumber,User actor){this.product=product;this.eventNumber=eventNumber;this.actor=actor;}
 public String getId(){return id;} public Product getProduct(){return product;} public int getEventNumber(){return eventNumber;} public User getActor(){return actor;}
}
