-- =============================================================================
-- Migration V5: MenuItem Rating Statistics & Confidence Scoring Foundations
-- =============================================================================

-- 1. Add ratings_count column to menu_item
ALTER TABLE menu_item ADD COLUMN IF NOT EXISTS ratings_count BIGINT NOT NULL DEFAULT 0;

-- 2. Index for review.menu_item_id to speed up aggregate queries (AVG, COUNT)
CREATE INDEX IF NOT EXISTS idx_review_menu_item ON review(menu_item_id);

-- 3. Reset existing average_rating and backfill real statistics from review table
UPDATE menu_item
SET average_rating = NULL, ratings_count = 0;

UPDATE menu_item mi
SET
    average_rating = stats.avg_rating,
    ratings_count = stats.rating_count
FROM (
    SELECT
        menu_item_id,
        AVG(rating) AS avg_rating,
        COUNT(id) AS rating_count
    FROM review
    GROUP BY menu_item_id
) stats
WHERE mi.id = stats.menu_item_id;
