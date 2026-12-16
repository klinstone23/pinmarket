ALTER TABLE seller_profiles
    ADD COLUMN description TEXT NULL,
    ADD COLUMN logo_image_id CHAR(36) NULL,
    ADD COLUMN cover_image_id CHAR(36) NULL,
    ADD CONSTRAINT fk_seller_logo_image
        FOREIGN KEY (logo_image_id) REFERENCES product_images(id) ON DELETE SET NULL,
    ADD CONSTRAINT fk_seller_cover_image
        FOREIGN KEY (cover_image_id) REFERENCES product_images(id) ON DELETE SET NULL;
