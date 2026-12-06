-- ============================================================================
-- V4__review_content_lengths.sql
-- Fase 3: Ampliación de columnas comment y photo_url en Review
-- ============================================================================

ALTER TABLE review ALTER COLUMN comment TYPE VARCHAR(1000);
ALTER TABLE review ALTER COLUMN photo_url TYPE VARCHAR(500);
