-- ==============================================================================
-- V6__search_multi_item_foundation.sql
-- FASE 5: Multi-Item Search & Consistency Ranking Foundation
-- ==============================================================================

-- 1. Agregar columna normalized_name a product para matching portable y eficiente
ALTER TABLE product ADD COLUMN IF NOT EXISTS normalized_name VARCHAR(255);

-- 2. Backfill inicial para filas existentes de product
UPDATE product
SET normalized_name = LOWER(TRIM(name))
WHERE normalized_name IS NULL;

-- 3. Índices de optimización para Search Multi-Item
CREATE INDEX IF NOT EXISTS idx_product_normalized_name ON product(normalized_name);
CREATE INDEX IF NOT EXISTS idx_menu_item_search_eligible ON menu_item(branch_id, is_active, is_available, is_out_of_stock);
