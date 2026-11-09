-- =============================================================================
-- Migration V7: Dynamic Menus, Menu Sections and Establishment Types
-- =============================================================================

-- -----------------------------------------------------------------------------
-- 1. Agregar clasificación de tipo de establecimiento a la tabla branch
-- -----------------------------------------------------------------------------
ALTER TABLE branch 
    ADD COLUMN IF NOT EXISTS establishment_type VARCHAR(50) NOT NULL DEFAULT 'BAR';

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'chk_branch_establishment_type'
    ) THEN
        ALTER TABLE branch 
            ADD CONSTRAINT chk_branch_establishment_type 
            CHECK (establishment_type IN ('BAR', 'RESTAURANT', 'CAFE', 'BREWERY', 'BODEGON', 'FAST_FOOD'));
    END IF;
END $$;

-- -----------------------------------------------------------------------------
-- 2. Crear tabla menu (Doble bandera de disponibilidad: manual y horaria)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS menu (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    start_time TIME WITHOUT TIME ZONE,
    end_time TIME WITHOUT TIME ZONE,
    branch_id UUID NOT NULL,
    CONSTRAINT fk_menu_branch FOREIGN KEY (branch_id) REFERENCES branch(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_menu_branch_id ON menu(branch_id);

-- -----------------------------------------------------------------------------
-- 3. Crear tabla menu_section (Secciones / categorías visuales de la carta)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS menu_section (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    order_index INTEGER NOT NULL DEFAULT 0,
    menu_id UUID NOT NULL,
    CONSTRAINT fk_menu_section_menu FOREIGN KEY (menu_id) REFERENCES menu(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_menu_section_menu_id ON menu_section(menu_id);

-- -----------------------------------------------------------------------------
-- 4. Migración de datos existentes en menu_item (Principio Zero Data Loss)
-- -----------------------------------------------------------------------------
DO $$
DECLARE
    r RECORD;
    v_menu_id UUID;
    v_section_id UUID;
BEGIN
    -- Agregar temporalmente la columna menu_section_id como nullable
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'menu_item' AND column_name = 'menu_section_id'
    ) THEN
        ALTER TABLE menu_item ADD COLUMN menu_section_id UUID;
    END IF;

    -- Si menu_item contiene branch_id con datos, migrar hacia la nueva jerarquía
    IF EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'menu_item' AND column_name = 'branch_id'
    ) THEN
        FOR r IN SELECT DISTINCT branch_id FROM menu_item WHERE branch_id IS NOT NULL AND menu_section_id IS NULL LOOP
            v_menu_id := gen_random_uuid();
            v_section_id := gen_random_uuid();

            -- Crear Menú Principal predeterminado para la sucursal
            INSERT INTO menu (id, name, is_active, branch_id)
            VALUES (v_menu_id, 'Menú Principal', TRUE, r.branch_id);

            -- Crear Sección predeterminada dentro del Menú
            INSERT INTO menu_section (id, name, order_index, menu_id)
            VALUES (v_section_id, 'Carta General', 0, v_menu_id);

            -- Reasignar los ítems huérfanos a la nueva sección
            UPDATE menu_item 
            SET menu_section_id = v_section_id 
            WHERE branch_id = r.branch_id AND menu_section_id IS NULL;
        END LOOP;
    END IF;
END $$;

-- -----------------------------------------------------------------------------
-- 5. Ajustar restricciones e integridad relacional en menu_item
-- -----------------------------------------------------------------------------

-- Drop del constraint de unicidad anterior (branch_id, product_id)
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'uk_menu_item_branch_product'
    ) THEN
        ALTER TABLE menu_item DROP CONSTRAINT uk_menu_item_branch_product;
    END IF;
END $$;

-- Eliminar índice compuesto previo si existiera
DROP INDEX IF EXISTS idx_menu_item_search_eligible;

-- Eliminar columna branch_id de menu_item si existe
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'menu_item' AND column_name = 'branch_id'
    ) THEN
        ALTER TABLE menu_item DROP COLUMN branch_id;
    END IF;
END $$;

-- Establecer NOT NULL y FK en menu_section_id
ALTER TABLE menu_item ALTER COLUMN menu_section_id SET NOT NULL;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'fk_menu_item_menu_section'
    ) THEN
        ALTER TABLE menu_item 
            ADD CONSTRAINT fk_menu_item_menu_section 
            FOREIGN KEY (menu_section_id) REFERENCES menu_section(id) ON DELETE CASCADE;
    END IF;
END $$;

-- Nuevo constraint de unicidad: (menu_section_id, product_id)
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'uk_menu_item_section_product'
    ) THEN
        ALTER TABLE menu_item 
            ADD CONSTRAINT uk_menu_item_section_product 
            UNIQUE (menu_section_id, product_id);
    END IF;
END $$;

-- Índices de performance para la nueva jerarquía
CREATE INDEX IF NOT EXISTS idx_menu_item_section_id ON menu_item(menu_section_id);
CREATE INDEX IF NOT EXISTS idx_menu_item_section_eligible ON menu_item(menu_section_id, is_active, is_available, is_out_of_stock);
