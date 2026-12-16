CREATE TABLE user_verifications (
    user_id CHAR(36) NOT NULL PRIMARY KEY,
    granted_by CHAR(36) NOT NULL,
    verified_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    INDEX idx_user_verifications_granted_by (granted_by),
    INDEX idx_user_verifications_verified_at (verified_at),

    CONSTRAINT fk_user_verifications_user
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,

    CONSTRAINT fk_user_verifications_granted_by
        FOREIGN KEY (granted_by) REFERENCES users(id) ON DELETE RESTRICT
);

CREATE TABLE verification_audit_logs (
    id CHAR(36) NOT NULL PRIMARY KEY,
    user_id CHAR(36) NOT NULL,
    actor_id CHAR(36) NOT NULL,
    action VARCHAR(16) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    INDEX idx_verification_audit_user_created (user_id, created_at),
    INDEX idx_verification_audit_actor_created (actor_id, created_at),

    CONSTRAINT chk_verification_audit_action
        CHECK (action IN ('GRANTED', 'REVOKED')),

    CONSTRAINT fk_verification_audit_user
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE RESTRICT,

    CONSTRAINT fk_verification_audit_actor
        FOREIGN KEY (actor_id) REFERENCES users(id) ON DELETE RESTRICT
);
