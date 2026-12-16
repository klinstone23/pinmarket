package com.pinmarket.service;

import com.pinmarket.domain.Role;
import com.pinmarket.domain.SellerProfile;
import com.pinmarket.domain.User;
import com.pinmarket.dto.ApiDtos.AdminRoleRequest;
import com.pinmarket.dto.ApiDtos.UserDto;
import com.pinmarket.repository.RoleRepository;
import com.pinmarket.repository.UserRepository;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserManagementService {
    private static final String OWNER_EMAIL = "nguhdjohkoffiemmanuel@gmail.com";

    private final UserRepository users;
    private final RoleRepository roles;
    private final DtoMapper mapper;

    public UserManagementService(UserRepository users, RoleRepository roles, DtoMapper mapper) {
        this.users = users;
        this.roles = roles;
        this.mapper = mapper;
    }

    @Transactional
    public UserDto setRole(String targetId, AdminRoleRequest request, String actorId) {
        User actor = users.findById(actorId)
            .orElseThrow(() -> new AccessDeniedException("Administrator account not found"));

        boolean superAdmin = actor.hasRole("SUPER_ADMIN");
        if (!superAdmin && !actor.hasRole("ADMIN")) {
            throw new AccessDeniedException("Administrator permission required");
        }

        User target = users.findById(targetId)
            .orElseThrow(() -> new NoSuchElementException("User not found"));

        String targetEmail = target.getEmail().trim().toLowerCase(Locale.ROOT);
        if (OWNER_EMAIL.equals(targetEmail) || target.hasRole("SUPER_ADMIN")) {
            throw new AccessDeniedException(
                "The protected Super Admin account cannot be changed here"
            );
        }

        String requestedRole = request.role();
        if (!superAdmin && (target.hasRole("ADMIN") || "ADMIN".equals(requestedRole))) {
            throw new AccessDeniedException(
                "Only the Super Admin can manage administrator accounts"
            );
        }

        if ("SELLER".equals(requestedRole)) {
            if (request.shopName() == null || request.shopName().isBlank()
                || request.whatsapp() == null || request.whatsapp().isBlank()) {
                throw new IllegalArgumentException(
                    "Seller role requires shop name and WhatsApp"
                );
            }

            if (target.getSeller() == null) {
                target.setSeller(
                    new SellerProfile(request.shopName().trim(), request.whatsapp())
                );
            } else {
                target.getSeller().setShopName(request.shopName().trim());
                target.getSeller().setWhatsapp(request.whatsapp());
            }
        }

        // Do not delete an existing seller profile when changing the user's role.
        target.getRoles().clear();

        Role role = roles.findByName(requestedRole)
            .orElseThrow(() -> new IllegalStateException("Requested role is not configured"));

        target.addRole(role);
        return mapper.user(users.save(target));
    }

    @Transactional(readOnly = true)
    public List<UserDto> list() {
        return users.findAll().stream().map(mapper::user).toList();
    }
}
