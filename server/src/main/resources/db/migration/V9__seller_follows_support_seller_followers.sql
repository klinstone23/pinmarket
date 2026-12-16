-- Preserve existing customer follows while allowing seller accounts to follow too.
ALTER TABLE seller_follows
    DROP FOREIGN KEY fk_seller_follows_customer;

ALTER TABLE seller_follows
    CHANGE COLUMN customer_id follower_id CHAR(36) NOT NULL;

ALTER TABLE seller_follows
    ADD CONSTRAINT fk_seller_follows_follower
    FOREIGN KEY (follower_id) REFERENCES users (id) ON DELETE CASCADE;
