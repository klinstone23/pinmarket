package com.pinmarket.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.*;
@Entity @Table(name="users")
public class User {
    @Id @Column(length=36) private String id=UUID.randomUUID().toString();
    @Column(nullable=false,length=120) private String name;
    @Column(nullable=false,unique=true,length=254) private String email;
    @Column(name="password_hash",nullable=false,length=100) private String passwordHash;
    @Column(nullable=false) private boolean enabled=true;
    @ManyToMany(fetch=FetchType.EAGER) @JoinTable(name="user_roles",joinColumns=@JoinColumn(name="user_id"),inverseJoinColumns=@JoinColumn(name="role_id")) private Set<Role> roles=new HashSet<>();
    @OneToOne(mappedBy="user",cascade=CascadeType.ALL,orphanRemoval=true,fetch=FetchType.LAZY) private SellerProfile seller;
    @OneToOne(mappedBy="user", fetch=FetchType.LAZY) private UserVerification verification;
    @Column(name="created_at",insertable=false,updatable=false) private Instant createdAt;
    @Column(name="updated_at",insertable=false,updatable=false) private Instant updatedAt;
    protected User() {}
    public User(String name,String email,String passwordHash){this.name=name;this.email=email;this.passwordHash=passwordHash;}
    public String getId(){return id;} public String getName(){return name;} public void setName(String v){name=v;}
    public String getEmail(){return email;} public String getPasswordHash(){return passwordHash;} public void setPasswordHash(String v){passwordHash=v;}
    public boolean isEnabled(){return enabled;} public Set<Role> getRoles(){return roles;} public void addRole(Role r){roles.add(r);}
    public UserVerification getVerification(){return verification;}
    public SellerProfile getSeller(){return seller;} public void setSeller(SellerProfile v){seller=v;if(v!=null)v.setUser(this);}
    public boolean hasRole(String role){return roles.stream().anyMatch(r->r.getName().equals(role));}
}
