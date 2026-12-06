-- ============================================================================
-- SCRIPT DE PREFLIGHT DE DIAGNÓSTICO (NO DESTRUCTIVO) - FASE 1
-- Objetivo: Identificar inconsistencias en bases de datos PostgreSQL/Supabase
--           existentes antes de aplicar las restricciones de V1.
-- Uso: psql -h <host> -U <user> -d <db> -f scripts/preflight_check_fase1.sql
-- ============================================================================

\echo '=== 1. Reviews con rating NULL o fuera de rango [1..5] ==='
SELECT id, rating, comment, visit_id, menu_item_id
FROM review
WHERE rating IS NULL OR rating < 1 OR rating > 5;

\echo '=== 2. Reviews huérfanas sin visit_id ==='
SELECT id, rating, comment, menu_item_id
FROM review
WHERE visit_id IS NULL;

\echo '=== 3. Reviews huérfanas sin menu_item_id ==='
SELECT id, rating, comment, visit_id
FROM review
WHERE menu_item_id IS NULL;

\echo '=== 4. Reviews duplicadas para una misma combinación (visit_id, menu_item_id) ==='
SELECT visit_id, menu_item_id, COUNT(*) AS duplicados
FROM review
GROUP BY visit_id, menu_item_id
HAVING COUNT(*) > 1;

\echo '=== 5. MenuItems duplicados para una misma combinación (branch_id, product_id) ==='
SELECT branch_id, product_id, COUNT(*) AS duplicados
FROM menu_item
GROUP BY branch_id, product_id
HAVING COUNT(*) > 1;

\echo '=== Resumen de conteos totales de inconsistencias ==='
SELECT
    (SELECT COUNT(*) FROM review WHERE rating IS NULL OR rating < 1 OR rating > 5) AS reviews_rating_invalido,
    (SELECT COUNT(*) FROM review WHERE visit_id IS NULL) AS reviews_sin_visita,
    (SELECT COUNT(*) FROM review WHERE menu_item_id IS NULL) AS reviews_sin_menu_item,
    (SELECT COUNT(*) FROM (
        SELECT 1 FROM review GROUP BY visit_id, menu_item_id HAVING COUNT(*) > 1
    ) sub_dup_reviews) AS grupos_reviews_duplicadas,
    (SELECT COUNT(*) FROM (
        SELECT 1 FROM menu_item GROUP BY branch_id, product_id HAVING COUNT(*) > 1
    ) sub_dup_items) AS grupos_menu_items_duplicados;
