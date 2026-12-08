package com.pinmarket.domain;
import jakarta.persistence.*; import java.time.Instant; import java.util.UUID;
@Entity @Table(name="categories")
public class Category {
 @Id @Column(length=36) private String id=UUID.randomUUID().toString();
 @Column(nullable=false,unique=true,length=80) private String name;
 @Column(name="created_at",insertable=false,updatable=false) private Instant createdAt;
 protected Category(){} public Category(String name){this.name=name;} public String getId(){return id;} public String getName(){return name;}
}
