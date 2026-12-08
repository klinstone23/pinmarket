package com.pinmarket.controller;
import com.pinmarket.dto.ApiDtos.NotificationPage;import com.pinmarket.service.NotificationService;import java.util.*;import org.springframework.security.access.prepost.PreAuthorize;import org.springframework.security.core.Authentication;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/notifications") @PreAuthorize("hasRole('CUSTOMER')") public class NotificationController {
 private final NotificationService notifications;public NotificationController(NotificationService n){notifications=n;}
 @GetMapping public NotificationPage list(Authentication a,@RequestParam(defaultValue="1") int page,@RequestParam(defaultValue="20") int limit){return notifications.list(a.getName(),page,limit);}
 @GetMapping("/unread-count") public Map<String,Long> count(Authentication a){return Map.of("count",notifications.unread(a.getName()));}
 @PatchMapping("/{id}/read") public void read(Authentication a,@PathVariable String id){notifications.read(a.getName(),id);}
 @PatchMapping("/read-all") public Map<String,Integer> readAll(Authentication a){return Map.of("updated",notifications.readAll(a.getName()));}
}
