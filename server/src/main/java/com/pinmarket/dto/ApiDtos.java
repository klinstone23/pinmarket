package com.pinmarket.dto;

import jakarta.validation.constraints.*; import java.time.Instant; import java.util.*;
public final class ApiDtos {
 private ApiDtos(){}
 public record RegisterRequest(@NotBlank @Size(min=2,max=120) String name,@NotBlank @Email @Size(max=254) String email,@NotBlank @Size(min=10,max=72) String password,boolean seller,@Size(max=120) String shopName,@Pattern(regexp="^\\+?[0-9]{9,15}$") String whatsapp){}
 public record LoginRequest(@NotBlank @Email String email,@NotBlank String password){}
 public record ProfileRequest(@NotBlank @Size(min=2,max=120) String name,@Size(max=120) String shopName,@Pattern(regexp="^$|^\\+?[0-9]{9,15}$") String whatsapp){}
 public record AdminRoleRequest(@NotBlank @Pattern(regexp="ADMIN|SELLER|CUSTOMER") String role,@Size(max=120) String shopName,@Pattern(regexp="^$|^\\+?[0-9]{9,15}$") String whatsapp){}
 public record AuthResponse(String token,UserDto user){}
 public record UserDto(String id,String name,String email,String role,List<String> roles,SellerDto seller){}
 public record PublicUserDto(String id,String name,SellerDto seller){}
 public record SellerDto(String shopName,String whatsapp){}
 public record ProductRequest(@NotBlank @Size(max=180) String name,@NotBlank @Size(max=10000) String description,@Positive long price,@NotBlank @Size(max=80) String category,Boolean published,List<String> imageIds){}
 public record ProductImageDto(String id,String url){}
 public record ProductDto(String id,String name,String description,long price,boolean published,Instant createdAt,CategoryDto category,PublicUserDto owner,List<ProductImageDto> images,String imageUrl){}
 public record CategoryDto(String id,String name){}
 public record PageDto<T>(List<T> items,int page,int limit,long total,int pages){}
 public record UploadDto(String id,String url){}
 public record NotificationDto(String id,String title,String message,String productId,String productName,String imageUrl,long price,String productLink,Instant readAt,Instant createdAt){}
 public record NotificationPage(List<NotificationDto> items,long unreadCount,int page,int pages){}
 public record DashboardDto(Map<String,Long> stats,List<ProductDto> products){}
}
