CREATE TABLE seller_follows (
    customer_id CHAR(36) NOT NULL,
    seller_id CHAR(36) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (customer_id, seller_id),
    INDEX idx_seller_follows_seller_created (seller_id, created_at),

    CONSTRAINT fk_seller_follows_customer
        FOREIGN KEY (customer_id) REFERENCES users(id) ON DELETE CASCADE,

    CONSTRAINT fk_seller_follows_seller
        FOREIGN KEY (seller_id) REFERENCES users(id) ON DELETE CASCADE
);
