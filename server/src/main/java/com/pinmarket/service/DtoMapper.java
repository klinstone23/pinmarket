package com.pinmarket.service;
import com.pinmarket.domain.*; import com.pinmarket.dto.ApiDtos.*; import java.util.*; import org.springframework.stereotype.Component;
@Component public class DtoMapper {
 public UserDto user(User u){String primary=u.hasRole("ADMIN")?"ADMIN":u.hasRole("SELLER")?"SELLER":"CUSTOMER";return new UserDto(u.getId(),u.getName(),u.getEmail(),primary,u.getRoles().stream().map(Role::getName).sorted().toList(),u.getSeller()==null?null:new SellerDto(u.getSeller().getShopName(),u.getSeller().getWhatsapp()));}
 public ProductDto product(Product p){var images=p.getImages().stream().map(i->new ProductImageDto(i.getId(),i.getUrl())).toList();var owner=p.getOwner();return new ProductDto(p.getId(),p.getName(),p.getDescription(),p.getPrice(),p.isPublished(),p.getCreatedAt(),new CategoryDto(p.getCategory().getId(),p.getCategory().getName()),new PublicUserDto(owner.getId(),owner.getName(),owner.getSeller()==null?null:new SellerDto(owner.getSeller().getShopName(),owner.getSeller().getWhatsapp())),images,images.isEmpty()?null:images.get(0).url());}
 public NotificationDto notification(Notification n){return new NotificationDto(n.getId(),n.getTitle(),n.getMessage(),n.getProduct()==null?null:n.getProduct().getId(),n.getProductName(),n.getProductImageUrl(),n.getProductPrice(),n.getProductLink(),n.getReadAt(),n.getCreatedAt());}
}
