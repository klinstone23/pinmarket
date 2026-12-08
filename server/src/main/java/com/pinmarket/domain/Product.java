package com.pinmarket.domain;
import jakarta.persistence.*; import java.time.Instant; import java.util.*;
@Entity @Table(name="products")
public class Product {
 @Id @Column(length=36) private String id=UUID.randomUUID().toString();
 @Column(nullable=false,length=180) private String name;
 @Column(nullable=false,columnDefinition="TEXT") private String description;
 @Column(nullable=false) private long price;
 @Column(nullable=false) private boolean published;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="owner_id",nullable=false) private User owner;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="category_id",nullable=false) private Category category;
 @org.hibernate.annotations.BatchSize(size=50) @OneToMany(mappedBy="product",cascade=CascadeType.ALL,orphanRemoval=true) @OrderBy("createdAt ASC") private List<ProductImage> images=new ArrayList<>();
 @Column(name="created_at",insertable=false,updatable=false) private Instant createdAt;
 @Column(name="updated_at",insertable=false,updatable=false) private Instant updatedAt;
 protected Product(){}
 public Product(String name,String description,long price,User owner,Category category){this.name=name;this.description=description;this.price=price;this.owner=owner;this.category=category;}
 public String getId(){return id;} public String getName(){return name;} public void setName(String v){name=v;} public String getDescription(){return description;} public void setDescription(String v){description=v;}
 public long getPrice(){return price;} public void setPrice(long v){price=v;} public boolean isPublished(){return published;} public void setPublished(boolean v){published=v;}
 public User getOwner(){return owner;} public Category getCategory(){return category;} public void setCategory(Category v){category=v;} public List<ProductImage> getImages(){return images;} public Instant getCreatedAt(){return createdAt;}
 public void addImage(ProductImage image){images.add(image);image.setProduct(this);}
}
