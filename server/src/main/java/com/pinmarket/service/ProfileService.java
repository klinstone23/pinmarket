package com.pinmarket.service;

import com.pinmarket.domain.*;
import com.pinmarket.dto.ApiDtos.*;
import com.pinmarket.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Service
public class ProfileService {
    private final UserRepository users;
    private final RoleRepository roles;
    private final ProductImageRepository images;
    private final DtoMapper mapper;

    public ProfileService(
        UserRepository users,
        RoleRepository roles,
        ProductImageRepository images,
        DtoMapper mapper
    ) {
        this.users = users;
        this.roles = roles;
        this.images = images;
        this.mapper = mapper;
    }

    @Transactional
    public UserDto update(String id, ProfileRequest request) {
        User user = users.findById(id).orElseThrow();
        user.setName(request.name().trim());

        // A platform owner can update their name, but cannot become a seller.
        if (user.hasRole("SUPER_ADMIN")) {
            return mapper.user(users.save(user));
        }

        SellerProfile profile = user.getSeller();

        if (profile == null) {
            boolean shopProvided = request.shopName() != null && !request.shopName().isBlank();
            boolean phoneProvided = request.whatsapp() != null && !request.whatsapp().isBlank();

            if (!shopProvided || !phoneProvided) {
                return mapper.user(users.save(user));
            }

            profile = new SellerProfile(request.shopName().trim(), request.whatsapp());
            user.setSeller(profile);
            user.addRole(roles.findByName("SELLER").orElseThrow());
        } else {
            if (request.shopName() != null && !request.shopName().isBlank()) {
                profile.setShopName(request.shopName().trim());
            }
            if (request.whatsapp() != null && !request.whatsapp().isBlank()) {
                profile.setWhatsapp(request.whatsapp());
            }
        }

        if (request.description() != null) {
            String description = request.description().trim();
            profile.setDescription(description.isEmpty() ? null : description);
        }

        if (request.logoImageId() != null) {
            profile.setLogoImage(resolveBoutiqueImage(request.logoImageId(), id));
        }

        if (request.coverImageId() != null) {
            profile.setCoverImage(resolveBoutiqueImage(request.coverImageId(), id));
        }

        return mapper.user(users.save(user));
    }

    private ProductImage resolveBoutiqueImage(String imageId, String userId) {
        if (imageId.isBlank()) return null;

        ProductImage image = images.findById(imageId)
            .orElseThrow(() -> new IllegalArgumentException("Boutique image not found"));

        if (!image.getOwner().getId().equals(userId)) {
            throw new AccessDeniedException("You do not own this boutique image");
        }

        if (image.getProduct() != null) {
            throw new IllegalArgumentException(
                "An image already attached to a product cannot be used as a boutique image"
            );
        }

        return image;
    }
}
