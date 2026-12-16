package com.pinmarket.controller;

import com.pinmarket.dto.ApiDtos.*;
import com.pinmarket.service.SuperAdminService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/super-admin")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class SuperAdminController {

    private final SuperAdminService service;

    public SuperAdminController(SuperAdminService service) {
        this.service = service;
    }

    @GetMapping("/dashboard")
    public SuperAdminDashboardDto dashboard() {
        return service.dashboard();
    }

    @GetMapping("/users")
    public List<VerificationUserDto> users(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String role) {
        return service.users(q, role);
    }

    @GetMapping("/verified")
    public List<VerificationUserDto> verifiedUsers() {
        return service.verifiedUsers();
    }

    @GetMapping("/audit")
    public List<VerificationAuditDto> auditHistory() {
        return service.auditHistory();
    }

    @PutMapping("/users/{id}/verification")
    public VerificationUserDto setVerification(
            Authentication authentication,
            @PathVariable String id,
            @Valid @RequestBody VerificationRequest request) {
        return service.setVerification(
            authentication.getName(), id, request.verified()
        );
    }
}
