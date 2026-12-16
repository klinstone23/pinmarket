package com.pinmarket.controller;

import com.pinmarket.dto.FollowDtos.SubscriberResponse;
import com.pinmarket.service.FollowService;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class FollowController {
    private final FollowService follows;

    public FollowController(FollowService follows) {
        this.follows = follows;
    }

    @GetMapping("/follows")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'SELLER')")
    public List<String> followedStores(Authentication authentication) {
        return follows.followedSellerIds(authentication.getName());
    }

    @PostMapping("/follows/{sellerId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'SELLER')")
    public void follow(
        Authentication authentication,
        @PathVariable String sellerId
    ) {
        follows.follow(authentication.getName(), sellerId);
    }

    @DeleteMapping("/follows/{sellerId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'SELLER')")
    public void unfollow(
        Authentication authentication,
        @PathVariable String sellerId
    ) {
        follows.unfollow(authentication.getName(), sellerId);
    }

    @GetMapping("/seller/subscribers")
    @PreAuthorize("hasRole('SELLER')")
    public SubscriberResponse subscribers(Authentication authentication) {
        return follows.subscribers(authentication.getName());
    }
}
