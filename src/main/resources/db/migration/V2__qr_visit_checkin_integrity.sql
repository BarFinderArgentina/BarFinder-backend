-- ============================================================================
-- V2__qr_visit_checkin_integrity.sql
-- Fase 2: Check-In QR Real y Creación de Visit
-- ============================================================================

-- 1. Índice parcial de unicidad para visitas activas por cliente y sucursal.
-- Impide que un cliente tenga más de una visita con status = 'ACTIVE' en la misma sucursal
-- simultáneamente (protección a nivel de base de datos ante doble escaneo y concurrencia).
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_class c
        JOIN pg_namespace n ON n.oid = c.relnamespace
        WHERE c.relname = 'uk_visit_active_customer_branch'
    ) THEN
        CREATE UNIQUE INDEX uk_visit_active_customer_branch
        ON visit (customer_id, branch_id)
        WHERE status = 'ACTIVE';
    END IF;
END $$;
