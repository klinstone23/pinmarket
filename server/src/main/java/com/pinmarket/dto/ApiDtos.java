package com.pinmarket.dto;

import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.*;

public final class ApiDtos {
    private ApiDtos() {}

    public record RegisterRequest(
        @NotBlank @Size(min=2,max=120) String name,
        @NotBlank @Email @Size(max=254) String email,
        @NotBlank @Size(min=10,max=72) String password,
        boolean seller,
        @Size(max=120) String shopName,
        @Pattern(regexp="^\\+?[0-9]{9,15}$") String whatsapp
    ) {}

    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}

    public record ProfileRequest(
        @NotBlank @Size(min=2,max=120) String name,
        @Size(max=120) String shopName,
        @Pattern(regexp="^$|^\\+?[0-9]{9,15}$") String whatsapp,
        @Size(max=2000) String description,
        @Size(max=36) String logoImageId,
        @Size(max=36) String coverImageId
    ) {}

    public record AdminRoleRequest(
        @NotBlank @Pattern(regexp="ADMIN|SELLER|CUSTOMER") String role,
        @Size(max=120) String shopName,
        @Pattern(regexp="^$|^\\+?[0-9]{9,15}$") String whatsapp
    ) {}

    public record VerificationRequest(@NotNull Boolean verified) {}
    public record VerificationUserDto(
        String id, String name, String email, String role,
        boolean verified, Instant verifiedAt, String verifiedBy
    ) {}
    public record VerificationAuditDto(
        String id, String userId, String userName,
        String actorId, String actorName, String action, Instant createdAt
    ) {}
    public record SuperAdminDashboardDto(
        long totalUsers, long customers, long sellers, long admins,
        long verifiedUsers, long totalProducts, long publishedProducts
    ) {}

    public record AuthResponse(String token, UserDto user) {}
    public record UserDto(String id, String name, String email, String role, List<String> roles, boolean verified, SellerDto seller) {}
    public record PublicUserDto(String id, String name, boolean verified, SellerDto seller) {}

    public record SellerDto(
        String shopName,
        String whatsapp,
        String description,
        String logoUrl,
        String coverUrl
    ) {}

    public record BoutiqueDto(
        String sellerId,
        String sellerName,
        SellerDto seller,
        long subscriberCount,
        PageDto<ProductDto> products
    ) {}

    public record BoutiqueSummaryDto(
        String sellerId,
        String sellerName,
        SellerDto seller,
        long subscriberCount
    ) {}

    public record ProductRequest(
        @NotBlank @Size(max=180) String name,
        @NotBlank @Size(max=10000) String description,
        @Positive long price,
        @NotBlank @Size(max=80) String category,
        Boolean published,
        List<String> imageIds
    ) {}

    public record ProductImageDto(String id, String url) {}
    public record ProductDto(String id, String name, String description, long price, boolean published, Instant createdAt, CategoryDto category, PublicUserDto owner, List<ProductImageDto> images, String imageUrl) {}
    public record CategoryDto(String id, String name) {}
    public record PageDto<T>(List<T> items, int page, int limit, long total, int pages) {}
    public record UploadDto(String id, String url) {}
    public record NotificationDto(String id, String type, String title, String message, String productId, String productName, String imageUrl, Long price, String productLink, String targetType, String targetId, Instant readAt, Instant createdAt) {}
    public record NotificationPage(List<NotificationDto> items, long unreadCount, int page, int pages) {}
    public record DashboardDto(Map<String,Long> stats, List<ProductDto> products) {}
    public record StoryDto(String id, String sellerId, String sellerName, String caption, String mediaUrl, String contentType, boolean official, Instant createdAt, Instant expiresAt, long likesCount, long viewsCount, boolean likedByMe, boolean viewedByMe, String backgroundStyle) {}
    public record StoryEngagementUserDto(String id, String name, String shopName, String avatarUrl, Instant createdAt) {}

    public record StartConversationRequest(
        @NotBlank @Size(max=36) String recipientId,
        @Size(max=36) String storyId
    ) {}

    public record SendMessageRequest(
        @Size(max=2000) String body,
        @Size(max=36) String storyId
    ) {}

    public record ConversationDto(
        String id,
        String contactId,
        String contactName,
        String contactShopName,
        String contactRole,
        String lastMessage,
        Instant lastMessageAt,
        long unreadCount
    ) {}

    public record MessageAttachmentDto(
        String id,
        String url,
        String contentType,
        long sizeBytes,
        boolean viewOnce,
        Instant recipientViewedAt
    ) {}

    public record MessageDto(
        String id,
        String senderId,
        String senderName,
        String body,
        String storyId,
        String storyCaption,
        Instant createdAt,
        Instant readAt,
        List<MessageAttachmentDto> attachments
    ) {}

}
