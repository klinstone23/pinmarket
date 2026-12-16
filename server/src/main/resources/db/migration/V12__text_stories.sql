ALTER TABLE stories
    MODIFY COLUMN object_key VARCHAR(512) NULL,
    ADD COLUMN background_style VARCHAR(32) NOT NULL DEFAULT 'ocean';
