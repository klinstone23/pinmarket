package com.pinmarket.service;

import com.pinmarket.domain.Story;
import com.pinmarket.domain.User;
import com.pinmarket.dto.ApiDtos.StoryDto;
import com.pinmarket.dto.ApiDtos.StoryEngagementUserDto;
import com.pinmarket.repository.StoryRepository;
import com.pinmarket.repository.UserRepository;
import java.time.Instant;
import java.net.URI;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class StoryService {
    private static final long MAX_IMAGE_SIZE = 5L * 1024 * 1024;
    private static final long MAX_VIDEO_SIZE = 50L * 1024 * 1024;
    private final StoryRepository stories;
    private final UserRepository users;
    private final MinioStorageService storage;
    private final JdbcTemplate jdbc;
    private final String publicStoryBasePath;

    public StoryService(StoryRepository stories, UserRepository users,
                        MinioStorageService storage, JdbcTemplate jdbc,
                        @Value("${app.minio.public-base-path:/minio}") String publicStoryBasePath) {
        this.stories = stories;
        this.users = users;
        this.storage = storage;
        this.jdbc = jdbc;
        this.publicStoryBasePath = publicStoryBasePath;
    }

    @Transactional(readOnly = true)
    public List<StoryDto> feed(String userId) {
        User viewer = user(userId);
        Instant now = Instant.now();
        return stories.findByExpiresAtAfterOrderByCreatedAtAsc(now).stream()
            .map(story -> dto(story, viewer))
            .toList();
    }

    @Transactional
    public StoryDto publish(String userId, MultipartFile media, String caption) {
        User seller = users.findByIdForUpdate(userId)
            .orElseThrow(() -> new NoSuchElementException("Account not found"));
        boolean isSuperAdmin = seller.hasRole("SUPER_ADMIN");
        if (!isSuperAdmin && (!seller.hasRole("SELLER") || seller.getSeller() == null)) {
            throw new AccessDeniedException("Only sellers with a boutique or Super Admin can publish stories");
        }

        String text = caption == null ? "" : caption.trim();
        if (text.isEmpty() || text.length() > 300) {
            throw new IllegalArgumentException("Story caption is required and must be at most 300 characters");
        }

        long activeStories = stories.countBySeller_IdAndExpiresAtAfter(
            seller.getId(), Instant.now()
        );
        if (activeStories >= 25) {
            throw new com.pinmarket.exception.StoryLimitExceededException(
                "You can have up to 25 active Stories. Wait for one to expire or delete one before publishing another."
            );
        }

        if (media == null || media.isEmpty()) {
            throw new IllegalArgumentException("Choose an image or MP4 video for your Story");
        }

        Path videoTemp = null;
        try {
            byte[] header;
            try (InputStream input = media.getInputStream()) {
                header = input.readNBytes(12);
            }

            String type = detectImage(header);
            byte[] imageBytes = null;
            long mediaSize = media.getSize();

            if (type != null) {
                if (mediaSize > MAX_IMAGE_SIZE) {
                    throw new IllegalArgumentException("Choose an image no larger than 5 MB");
                }
                imageBytes = media.getBytes();
            } else if (isMp4(header)) {
                if (mediaSize > MAX_VIDEO_SIZE) {
                    throw new IllegalArgumentException("Choose an MP4 video no larger than 50 MB");
                }
                type = "video/mp4";
                videoTemp = Files.createTempFile("pinmarket-story-", ".mp4");
                media.transferTo(videoTemp);
            } else {
                throw new IllegalArgumentException(
                    "Only valid JPEG, PNG, WebP images and MP4 videos are accepted"
                );
            }

            String key = "stories/" + UUID.randomUUID();
            try {
                if (imageBytes != null) {
                    storage.put(key, type, imageBytes);
                } else {
                    try (InputStream input = Files.newInputStream(videoTemp)) {
                        storage.put(key, type, input, Files.size(videoTemp));
                    }
                }

                Story story = stories.save(new Story(
                    seller, text, key, type, mediaSize,
                    Instant.now().plus(24, ChronoUnit.HOURS)
                ));
                return dto(story, seller);
            } catch (Exception e) {
                try { storage.delete(key); } catch (Exception ignored) {}
                if (e instanceof RuntimeException runtime) throw runtime;
                throw new IllegalStateException("Story publishing failed", e);
            }
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Could not validate or read Story media", e);
        } finally {
            if (videoTemp != null) {
                try { Files.deleteIfExists(videoTemp); } catch (Exception ignored) {}
            }
        }
    }

    @Transactional
    public StoryDto publishText(String userId, String message, String backgroundStyle) {
        User seller = users.findByIdForUpdate(userId)
            .orElseThrow(() -> new NoSuchElementException("Account not found"));

        boolean isSuperAdmin = seller.hasRole("SUPER_ADMIN");
        if (!isSuperAdmin && (!seller.hasRole("SELLER") || seller.getSeller() == null)) {
            throw new AccessDeniedException(
                "Only sellers with a boutique or Super Admin can publish stories"
            );
        }

        String text = message == null ? "" : message.trim();
        if (text.isEmpty() || text.length() > 300) {
            throw new IllegalArgumentException(
                "Text Story is required and must be at most 300 characters"
            );
        }

        Set<String> allowedStyles = Set.of(
            "ocean", "sunset", "violet", "forest", "rose", "dark"
        );
        String style = backgroundStyle == null ? "ocean" : backgroundStyle.trim();
        if (!allowedStyles.contains(style)) {
            throw new IllegalArgumentException("Choose a valid Story background style");
        }

        long activeStories = stories.countBySeller_IdAndExpiresAtAfter(
            seller.getId(), Instant.now()
        );
        if (activeStories >= 25) {
            throw new com.pinmarket.exception.StoryLimitExceededException(
                "You can have up to 25 active Stories. Wait for one to expire or delete one before publishing another."
            );
        }

        Story story = stories.save(new Story(
            seller, text, null, "text/plain", 0,
            Instant.now().plus(24, ChronoUnit.HOURS), style
        ));
        return dto(story, seller);
    }

    private boolean isMp4(byte[] b) {
        return b.length >= 12 &&
            b[4] == 'f' && b[5] == 't' && b[6] == 'y' && b[7] == 'p';
    }

    @Transactional
    public void view(String userId, String storyId) {
        User viewer = user(userId);
        Story story = activeStory(storyId);
        if (story.getSeller().getId().equals(viewer.getId())) return;
        JdbcInsertIgnore.execute(
            jdbc,
            "INSERT IGNORE INTO story_views (story_id, user_id) VALUES (?, ?)",
            "INSERT INTO story_views (story_id, user_id) VALUES (?, ?) ON CONFLICT (story_id,user_id) DO NOTHING",
            storyId, userId
        );
    }

    @Transactional
    public void toggleLike(String userId, String storyId) {
        User viewer = user(userId);
        Story story = activeStory(storyId);
        if (story.getSeller().getId().equals(viewer.getId())) {
            throw new IllegalArgumentException("You cannot like your own story");
        }
        Integer exists = jdbc.queryForObject("""
            SELECT COUNT(*) FROM story_likes WHERE story_id = ? AND user_id = ?
            """, Integer.class, storyId, userId);
        if (exists != null && exists > 0) {
            jdbc.update("DELETE FROM story_likes WHERE story_id = ? AND user_id = ?",
                storyId, userId);
        } else {
            JdbcInsertIgnore.execute(
                jdbc,
                "INSERT IGNORE INTO story_likes (story_id, user_id) VALUES (?, ?)",
                "INSERT INTO story_likes (story_id, user_id) VALUES (?, ?) ON CONFLICT (story_id,user_id) DO NOTHING",
                storyId, userId
            );
        }
    }

    @Transactional(readOnly = true)
    public List<StoryEngagementUserDto> viewers(String userId, String storyId) {
        ownedActiveStory(userId, storyId);
        return engagementUsers("story_views", storyId);
    }

    @Transactional(readOnly = true)
    public List<StoryEngagementUserDto> likers(String userId, String storyId) {
        ownedActiveStory(userId, storyId);
        return engagementUsers("story_likes", storyId);
    }

    private Story ownedActiveStory(String userId, String storyId) {
        Story story = activeStory(storyId);
        if (!story.getSeller().getId().equals(userId)) {
            throw new AccessDeniedException("Only the Story owner can see its viewers and likes");
        }
        return story;
    }

    private List<StoryEngagementUserDto> engagementUsers(String table, String storyId) {
        if (!table.equals("story_views") && !table.equals("story_likes")) {
            throw new IllegalArgumentException("Invalid Story engagement type");
        }

        String sql = """
            SELECT u.id, u.name, sp.shop_name, sp.logo_image_id, e.created_at
            FROM %s e
            JOIN users u ON u.id = e.user_id
            LEFT JOIN seller_profiles sp ON sp.user_id = u.id
            WHERE e.story_id = ?
            ORDER BY e.created_at DESC
            """.formatted(table);

        return jdbc.query(sql, (rs, row) -> {
            String logoId = rs.getString("logo_image_id");
            var createdAt = rs.getTimestamp("created_at").toInstant();
            return new StoryEngagementUserDto(
                rs.getString("id"),
                rs.getString("name"),
                rs.getString("shop_name"),
                logoId == null ? null : "/api/uploads/" + logoId,
                createdAt
            );
        }, storyId);
    }

    @Transactional
    public void delete(String userId, String storyId) {
        Story story = stories.findById(storyId)
            .orElseThrow(() -> new NoSuchElementException("Story not found"));
        if (!story.getSeller().getId().equals(userId)) {
            throw new AccessDeniedException("You can only delete your own stories");
        }
        String key = story.getObjectKey();
        if ("text/plain".equals(story.getContentType())) {
            if (key != null) {
                throw new IllegalStateException(
                    "Text Story unexpectedly references a media object"
                );
            }
            stories.delete(story);
            return;
        }

        if (key == null || !key.startsWith("stories/") ||
            key.length() <= "stories/".length()) {
            throw new IllegalStateException("Refusing to delete an invalid Story object key");
        }
        try {
            storage.delete(key);
            stories.delete(story);
        } catch (Exception e) {
            throw new IllegalStateException("Story deletion failed", e);
        }
    }

    @Transactional(readOnly = true)
    private StoryDto dto(Story story, User viewer) {
        String sellerId = story.getSeller().getId();
        String sellerName = story.getSeller().getSeller() != null
            ? story.getSeller().getSeller().getShopName()
            : story.getSeller().getName();

        long likes = count("story_likes", story.getId());
        long views = count("story_views", story.getId());
        boolean liked = jdbc.queryForObject("""
            SELECT COUNT(*) FROM story_likes WHERE story_id = ? AND user_id = ?
            """, Integer.class, story.getId(), viewer.getId()) > 0;
        boolean viewed = jdbc.queryForObject("""
            SELECT COUNT(*) FROM story_views WHERE story_id = ? AND user_id = ?
            """, Integer.class, story.getId(), viewer.getId()) > 0;

        try {
            return new StoryDto(
                story.getId(), sellerId, sellerName, story.getCaption(),
                story.getObjectKey() == null
                    ? null : publicStoryImageUrl(story.getObjectKey()),
                story.getContentType(), story.isOfficial(),
                story.getCreatedAt(), story.getExpiresAt(),
                likes, views, liked, viewed, story.getBackgroundStyle()
            );
        } catch (Exception e) {
            throw new IllegalStateException("Could not prepare story image URL", e);
        }
    }


    private String publicStoryImageUrl(String objectKey) throws Exception {
        URI signed = URI.create(storage.presigned(objectKey));
        String path = signed.getRawPath();
        String query = signed.getRawQuery();

        if (path == null || query == null) {
            throw new IllegalStateException("Invalid MinIO presigned URL");
        }

        if (publicStoryBasePath == null || publicStoryBasePath.isBlank()) {
            return signed.toString();
        }

        return publicStoryBasePath + path + "?" + query;
    }

    private long count(String table, String storyId) {
        if (!table.equals("story_likes") && !table.equals("story_views")) {
            throw new IllegalArgumentException("Invalid story counter");
        }
        Long result = jdbc.queryForObject(
            "SELECT COUNT(*) FROM " + table + " WHERE story_id = ?",
            Long.class, storyId
        );
        return result == null ? 0 : result;
    }

    private User user(String id) {
        return users.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Account not found"));
    }

    private Story activeStory(String id) {
        return stories.findWithSellerByIdAndExpiresAtAfter(id, Instant.now())
            .orElseThrow(() -> new NoSuchElementException("Story not found or expired"));
    }

    private String detectImage(byte[] b) {
        if (b.length >= 3 && (b[0] & 255) == 255 &&
            (b[1] & 255) == 216 && (b[2] & 255) == 255) return "image/jpeg";
        if (b.length >= 8 && (b[0] & 255) == 137 &&
            b[1] == 80 && b[2] == 78 && b[3] == 71 &&
            b[4] == 13 && b[5] == 10 && b[6] == 26 && b[7] == 10) return "image/png";
        if (b.length >= 12 && b[0] == 'R' && b[1] == 'I' &&
            b[2] == 'F' && b[3] == 'F' && b[8] == 'W' &&
            b[9] == 'E' && b[10] == 'B' && b[11] == 'P') return "image/webp";
        return null;
    }
}
