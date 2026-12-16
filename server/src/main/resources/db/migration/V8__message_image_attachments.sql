ALTER TABLE messages
    DROP CHECK chk_message_body_nonempty;

CREATE TABLE message_attachments (
    id CHAR(36) NOT NULL PRIMARY KEY,
    message_id CHAR(36) NOT NULL,
    owner_id CHAR(36) NOT NULL,
    object_key VARCHAR(512) NOT NULL,
    content_type VARCHAR(100) NOT NULL,
    size_bytes BIGINT NOT NULL,
    view_once BOOLEAN NOT NULL DEFAULT FALSE,
    recipient_viewed_at TIMESTAMP(6) NULL,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    UNIQUE KEY uk_message_attachment_object (object_key),
    INDEX idx_message_attachments_message (message_id),
    INDEX idx_message_attachments_owner (owner_id),

    CONSTRAINT chk_message_attachment_size
        CHECK (size_bytes > 0 AND size_bytes <= 5242880),

    CONSTRAINT fk_message_attachment_message
        FOREIGN KEY (message_id) REFERENCES messages(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_message_attachment_owner
        FOREIGN KEY (owner_id) REFERENCES users(id)
        ON DELETE CASCADE
);
