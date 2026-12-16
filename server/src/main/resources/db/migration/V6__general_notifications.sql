-- General notification support.
-- Existing product-publication notifications are preserved.

ALTER TABLE notifications
    MODIFY publication_event_id CHAR(36) NULL,
    MODIFY product_id CHAR(36) NULL,
    MODIFY product_name VARCHAR(180) NULL,
    MODIFY product_price BIGINT NULL,
    MODIFY product_link VARCHAR(1024) NULL;

ALTER TABLE notifications
    ADD COLUMN notification_type VARCHAR(50)
        NOT NULL DEFAULT 'PRODUCT_PUBLISHED',
    ADD COLUMN target_type VARCHAR(40) NULL,
    ADD COLUMN target_id VARCHAR(100) NULL,
    ADD COLUMN actor_id CHAR(36) NULL,
    ADD INDEX idx_notifications_user_type_created
        (user_id, notification_type, created_at),
    ADD INDEX idx_notifications_target
        (target_type, target_id),
    ADD CONSTRAINT fk_notifications_actor
        FOREIGN KEY (actor_id) REFERENCES users(id)
        ON DELETE SET NULL;
