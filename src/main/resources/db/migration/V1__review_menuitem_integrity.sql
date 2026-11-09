-- =============================================================================
-- Migration V1: Review & MenuItem Domain Integrity Hardening
-- =============================================================================

-- 1. Review: created_at column with automatic timestamp
ALTER TABLE review ADD COLUMN IF NOT EXISTS created_at TIMESTAMP WITHOUT TIME ZONE;
UPDATE review SET created_at = CURRENT_TIMESTAMP WHERE created_at IS NULL;
ALTER TABLE review ALTER COLUMN created_at SET NOT NULL;
ALTER TABLE review ALTER COLUMN created_at SET DEFAULT CURRENT_TIMESTAMP;

-- 2. Review: rating NOT NULL and CHECK 1..5
UPDATE review SET rating = 5 WHERE rating IS NULL OR rating < 1 OR rating > 5;
ALTER TABLE review ALTER COLUMN rating SET NOT NULL;
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'chk_review_rating_range'
    ) THEN
        ALTER TABLE review ADD CONSTRAINT chk_review_rating_range CHECK (rating >= 1 AND rating <= 5);
    END IF;
END $$;

-- 3. Review: visit_id NOT NULL
ALTER TABLE review ALTER COLUMN visit_id SET NOT NULL;

-- 4. Review: menu_item_id NOT NULL
ALTER TABLE review ALTER COLUMN menu_item_id SET NOT NULL;

-- 5. Review: UNIQUE (visit_id, menu_item_id)
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'uk_review_visit_menu_item'
    ) THEN
        ALTER TABLE review ADD CONSTRAINT uk_review_visit_menu_item UNIQUE (visit_id, menu_item_id);
    END IF;
END $$;

-- 6. MenuItem: UNIQUE (branch_id, product_id)
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'uk_menu_item_branch_product'
    ) THEN
        ALTER TABLE menu_item ADD CONSTRAINT uk_menu_item_branch_product UNIQUE (branch_id, product_id);
    END IF;
END $$;
