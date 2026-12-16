package com.pinmarket.service;

import com.pinmarket.domain.*;
import com.pinmarket.dto.ApiDtos.*;
import org.springframework.stereotype.Component;

@Component
public class DtoMapper {
    public UserDto user(User user) {
        String primary = user.hasRole("SUPER_ADMIN") ? "SUPER_ADMIN"
            : user.hasRole("ADMIN") ? "ADMIN"
            : user.hasRole("SELLER") ? "SELLER" : "CUSTOMER";

        return new UserDto(
            user.getId(),
            user.getName(),
            user.getEmail(),
            primary,
            user.getRoles().stream().map(Role::getName).sorted().toList(),
            user.getVerification() != null,
            seller(user.getSeller())
        );
    }

    public SellerDto seller(SellerProfile profile) {
        if (profile == null) return null;

        return new SellerDto(
            profile.getShopName(),
            profile.getWhatsapp(),
            profile.getDescription(),
            profile.getLogoImage() == null ? null : profile.getLogoImage().getUrl(),
            profile.getCoverImage() == null ? null : profile.getCoverImage().getUrl()
        );
    }

    public ProductDto product(Product product) {
        var images = product.getImages().stream()
            .map(image -> new ProductImageDto(image.getId(), image.getUrl()))
            .toList();

        var owner = product.getOwner();

        return new ProductDto(
            product.getId(),
            product.getName(),
            product.getDescription(),
            product.getPrice(),
            product.isPublished(),
            product.getCreatedAt(),
            new CategoryDto(product.getCategory().getId(), product.getCategory().getName()),
            new PublicUserDto(owner.getId(), owner.getName(), owner.getVerification() != null, seller(owner.getSeller())),
            images,
            images.isEmpty() ? null : images.get(0).url()
        );
    }

    public NotificationDto notification(Notification notification) {
        return new NotificationDto(
            notification.getId(),
            notification.getType(),
            notification.getTitle(),
            notification.getMessage(),
            notification.getProduct() == null ? null : notification.getProduct().getId(),
            notification.getProductName(),
            notification.getProductImageUrl(),
            notification.getProductPrice(),
            notification.getProductLink(),
            notification.getTargetType(),
            notification.getTargetId(),
            notification.getReadAt(),
            notification.getCreatedAt()
        );
    }
}
