package com.pinmarket.controller;

import com.pinmarket.dto.ApiDtos.NotificationPage;
import com.pinmarket.service.NotificationService;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
@PreAuthorize("isAuthenticated()")
public class NotificationController {
    private final NotificationService notifications;

    public NotificationController(NotificationService notifications) {
        this.notifications = notifications;
    }

    @GetMapping
    public NotificationPage list(
        Authentication auth,
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "20") int limit
    ) {
        return notifications.list(auth.getName(), page, limit);
    }

    @GetMapping("/unread-count")
    public Map<String, Long> count(Authentication auth) {
        return Map.of("count", notifications.unread(auth.getName()));
    }

    @PatchMapping("/{id}/read")
    public void read(Authentication auth, @PathVariable String id) {
        notifications.read(auth.getName(), id);
    }

    @PatchMapping("/read-all")
    public Map<String, Integer> readAll(Authentication auth) {
        return Map.of("updated", notifications.readAll(auth.getName()));
    }
}
