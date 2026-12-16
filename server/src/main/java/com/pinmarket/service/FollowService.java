package com.pinmarket.service;

import com.pinmarket.domain.User;
import com.pinmarket.domain.SellerFollow;
import com.pinmarket.dto.FollowDtos.SubscriberDto;
import com.pinmarket.dto.FollowDtos.SubscriberResponse;
import com.pinmarket.repository.SellerFollowRepository;
import com.pinmarket.repository.UserRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FollowService {
    private final SellerFollowRepository follows;
    private final UserRepository users;
    private final NotificationService notificationService;

    public FollowService(SellerFollowRepository follows, UserRepository users,
                         NotificationService notificationService) {
        this.follows = follows;
        this.users = users;
        this.notificationService = notificationService;
    }

    @Transactional
    public void follow(String followerId, String sellerId) {
        User follower = users.findById(followerId)
            .orElseThrow(() -> new IllegalArgumentException("Follower not found"));

        User seller = users.findById(sellerId)
            .orElseThrow(() -> new IllegalArgumentException("Seller not found"));

        if (!follower.hasRole("CUSTOMER") && !follower.hasRole("SELLER")) {
            throw new IllegalArgumentException(
                "Only customer and seller accounts can follow shops"
            );
        }
        if (!seller.hasRole("SELLER") || seller.getSeller() == null) {
            throw new IllegalArgumentException("This account is not a seller");
        }
        if (followerId.equals(sellerId)) {
            throw new IllegalArgumentException("You cannot follow your own shop");
        }

        if (!follows.existsByFollower_IdAndSeller_Id(followerId, sellerId)) {
            follows.save(new SellerFollow(follower, seller));
            notificationService.create(
                seller,
                "NEW_FOLLOWER",
                "New follower",
                follower.getName() + " followed your shop.",
                "USER",
                followerId,
                follower
            );
        }
    }

    @Transactional
    public void unfollow(String followerId, String sellerId) {
        User follower = users.findById(followerId)
            .orElseThrow(() -> new IllegalArgumentException("Follower not found"));

        if (!follower.hasRole("CUSTOMER") && !follower.hasRole("SELLER")) {
            throw new IllegalArgumentException(
                "Only customer and seller accounts can follow shops"
            );
        }

        follows.findByFollower_IdAndSeller_Id(followerId, sellerId)
            .ifPresent(follows::delete);
    }

    @Transactional(readOnly = true)
    public List<String> followedSellerIds(String followerId) {
        return follows.findByFollower_IdOrderByCreatedAtDesc(followerId)
            .stream()
            .map(follow -> follow.getSeller().getId())
            .toList();
    }

    @Transactional(readOnly = true)
    public SubscriberResponse subscribers(String sellerId) {
        User seller = users.findById(sellerId)
            .orElseThrow(() -> new IllegalArgumentException("Seller not found"));

        if (!seller.hasRole("SELLER") || seller.getSeller() == null) {
            throw new IllegalArgumentException("This account is not a seller");
        }

        List<SubscriberDto> subscribers =
            follows.findBySeller_IdOrderByCreatedAtDesc(sellerId)
                .stream()
                .map(follow -> {
                    User follower = follow.getFollower();
                    String role = follower.hasRole("SELLER") ? "SELLER" : "CUSTOMER";
                    return new SubscriberDto(
                        follower.getId(),
                        follower.getName(),
                        role,
                        follow.getCreatedAt()
                    );
                })
                .toList();

        return new SubscriberResponse(subscribers.size(), subscribers);
    }
}
