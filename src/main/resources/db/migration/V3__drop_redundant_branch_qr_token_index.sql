-- ============================================================================
-- V3__drop_redundant_branch_qr_token_index.sql
-- Fase 2.1: Eliminación preventiva de índice no único redundante en branch(qr_token)
-- ============================================================================

-- PostgreSQL crea automáticamente un índice único B-tree para respaldar la restricción
-- UNIQUE sobre branch(qr_token). Si existiera un índice secundario no único con nombre
-- 'idx_branch_qr_token', se elimina para evitar duplicación de índices sobre la misma columna.
DROP INDEX IF EXISTS idx_branch_qr_token;
