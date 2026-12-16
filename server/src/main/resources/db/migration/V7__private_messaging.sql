CREATE TABLE conversations (
    id CHAR(36) NOT NULL PRIMARY KEY,
    participant_a CHAR(36) NOT NULL,
    participant_b CHAR(36) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

    UNIQUE KEY uk_conversation_participants (participant_a, participant_b),
    INDEX idx_conversation_a_updated (participant_a, updated_at),
    INDEX idx_conversation_b_updated (participant_b, updated_at),

    CONSTRAINT chk_conversation_participant_order
        CHECK (participant_a < participant_b),

    CONSTRAINT fk_conversation_participant_a
        FOREIGN KEY (participant_a) REFERENCES users(id) ON DELETE CASCADE,

    CONSTRAINT fk_conversation_participant_b
        FOREIGN KEY (participant_b) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE messages (
    id CHAR(36) NOT NULL PRIMARY KEY,
    conversation_id CHAR(36) NOT NULL,
    sender_id CHAR(36) NOT NULL,
    body VARCHAR(2000) NOT NULL,
    story_id CHAR(36) NULL,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    read_at TIMESTAMP(6) NULL,

    INDEX idx_messages_conversation_created (conversation_id, created_at),
    INDEX idx_messages_sender_created (sender_id, created_at),

    CONSTRAINT chk_message_body_nonempty
        CHECK (CHAR_LENGTH(TRIM(body)) > 0),

    CONSTRAINT fk_message_conversation
        FOREIGN KEY (conversation_id) REFERENCES conversations(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_message_sender
        FOREIGN KEY (sender_id) REFERENCES users(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_message_story
        FOREIGN KEY (story_id) REFERENCES stories(id)
        ON DELETE SET NULL
);
