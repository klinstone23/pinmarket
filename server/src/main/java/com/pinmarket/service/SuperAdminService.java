package com.pinmarket.service;

import com.pinmarket.domain.User;
import com.pinmarket.domain.UserVerification;
import com.pinmarket.domain.VerificationAuditLog;
import com.pinmarket.dto.ApiDtos.*;
import com.pinmarket.repository.*;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SuperAdminService {

    private final UserRepository users;
    private final ProductRepository products;
    private final UserVerificationRepository verifications;
    private final VerificationAuditLogRepository auditLogs;

    public SuperAdminService(
            UserRepository users,
            ProductRepository products,
            UserVerificationRepository verifications,
            VerificationAuditLogRepository auditLogs) {
        this.users = users;
        this.products = products;
        this.verifications = verifications;
        this.auditLogs = auditLogs;
    }

    @Transactional(readOnly = true)
    public SuperAdminDashboardDto dashboard() {
        return new SuperAdminDashboardDto(
            users.count(),
            users.countByRoles_Name("CUSTOMER"),
            users.countByRoles_Name("SELLER"),
            users.countByRoles_Name("ADMIN"),
            verifications.count(),
            products.count(),
            products.countByPublishedTrue()
        );
    }

    @Transactional(readOnly = true)
    public List<VerificationUserDto> users(String query, String role) {
        String term = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        String selectedRole = role == null ? "" : role.trim().toUpperCase(Locale.ROOT);

        if (!selectedRole.isEmpty()
                && !List.of("CUSTOMER", "SELLER", "ADMIN", "SUPER_ADMIN")
                    .contains(selectedRole)) {
            throw new IllegalArgumentException("Unsupported account role");
        }

        return users.findAll().stream()
            .filter(user -> term.isEmpty()
                || user.getName().toLowerCase(Locale.ROOT).contains(term)
                || user.getEmail().toLowerCase(Locale.ROOT).contains(term))
            .filter(user -> selectedRole.isEmpty() || user.hasRole(selectedRole))
            .map(this::mapUser)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<VerificationUserDto> verifiedUsers() {
        return verifications.findAllByOrderByVerifiedAtDesc().stream()
            .map(v -> mapUser(v.getUser()))
            .toList();
    }

    @Transactional(readOnly = true)
    public List<VerificationAuditDto> auditHistory() {
        return auditLogs.findTop200ByOrderByCreatedAtDesc().stream()
            .map(log -> new VerificationAuditDto(
                log.getId(),
                log.getUser().getId(),
                log.getUser().getName(),
                log.getActor().getId(),
                log.getActor().getName(),
                log.getAction(),
                log.getCreatedAt()
            ))
            .toList();
    }

    @Transactional
    public VerificationUserDto setVerification(
            String actorId, String targetId, boolean verified) {

        User actor = users.findById(actorId)
            .orElseThrow(() -> new AccessDeniedException("Super Admin account not found"));

        if (!actor.hasRole("SUPER_ADMIN")) {
            throw new AccessDeniedException("Super Admin permission required");
        }

        User target = users.findById(targetId)
            .orElseThrow(() -> new NoSuchElementException("User not found"));

        if (!target.hasRole("CUSTOMER") && !target.hasRole("SELLER")) {
            throw new IllegalArgumentException(
                "Only customer and seller accounts can receive a blue badge"
            );
        }

        var current = verifications.findById(targetId);

        if (verified && current.isEmpty()) {
            verifications.save(new UserVerification(target, actor));
            auditLogs.save(new VerificationAuditLog(target, actor, "GRANTED"));
        } else if (!verified && current.isPresent()) {
            verifications.delete(current.get());
            auditLogs.save(new VerificationAuditLog(target, actor, "REVOKED"));
        }

        return mapUser(target);
    }

    private VerificationUserDto mapUser(User user) {
        var verification = verifications.findById(user.getId()).orElse(null);

        String role = user.hasRole("SUPER_ADMIN") ? "SUPER_ADMIN"
            : user.hasRole("ADMIN") ? "ADMIN"
            : user.hasRole("SELLER") ? "SELLER" : "CUSTOMER";

        return new VerificationUserDto(
            user.getId(),
            user.getName(),
            user.getEmail(),
            role,
            verification != null,
            verification == null ? null : verification.getVerifiedAt(),
            verification == null ? null : verification.getGrantedBy().getName()
        );
    }
}
