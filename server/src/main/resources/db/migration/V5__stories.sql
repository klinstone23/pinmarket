CREATE TABLE stories (
    id CHAR(36) NOT NULL PRIMARY KEY,
    seller_id CHAR(36) NOT NULL,
    caption VARCHAR(300) NOT NULL,
    object_key VARCHAR(512) NOT NULL UNIQUE,
    content_type VARCHAR(100) NOT NULL,
    size_bytes BIGINT NOT NULL,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    expires_at TIMESTAMP(6) NOT NULL,
    INDEX idx_stories_expiry_created (expires_at, created_at),
    INDEX idx_stories_seller_created (seller_id, created_at),
    CONSTRAINT fk_stories_seller FOREIGN KEY (seller_id)
        REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE story_likes (
    story_id CHAR(36) NOT NULL,
    user_id CHAR(36) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (story_id, user_id),
    CONSTRAINT fk_story_likes_story FOREIGN KEY (story_id)
        REFERENCES stories(id) ON DELETE CASCADE,
    CONSTRAINT fk_story_likes_user FOREIGN KEY (user_id)
        REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE story_views (
    story_id CHAR(36) NOT NULL,
    user_id CHAR(36) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (story_id, user_id),
    CONSTRAINT fk_story_views_story FOREIGN KEY (story_id)
        REFERENCES stories(id) ON DELETE CASCADE,
    CONSTRAINT fk_story_views_user FOREIGN KEY (user_id)
        REFERENCES users(id) ON DELETE CASCADE
);
