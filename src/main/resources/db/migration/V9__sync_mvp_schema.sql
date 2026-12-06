-- =============================================================================
-- Migration V9: Sync MVP Schema (Soft Deletes, Brand Profile, Schedules)
-- Idempotent PostgreSQL migration aligning V1..V8 schema with current JPA entities
-- under hibernate.ddl-auto=validate.
-- =============================================================================

-- -----------------------------------------------------------------------------
-- 1. app_user (User): baja lógica y fecha de eliminación
-- -----------------------------------------------------------------------------
ALTER TABLE app_user ADD COLUMN IF NOT EXISTS deleted BOOLEAN NOT NULL DEFAULT FALSE;
UPDATE app_user SET deleted = FALSE WHERE deleted IS NULL;
ALTER TABLE app_user ALTER COLUMN deleted SET NOT NULL;
ALTER TABLE app_user ALTER COLUMN deleted SET DEFAULT FALSE;

ALTER TABLE app_user ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMP WITHOUT TIME ZONE;

CREATE INDEX IF NOT EXISTS idx_app_user_deleted ON app_user(deleted);

-- -----------------------------------------------------------------------------
-- 2. brand (Brand): perfil público (logo_url y description)
-- -----------------------------------------------------------------------------
ALTER TABLE brand ADD COLUMN IF NOT EXISTS logo_url VARCHAR(500);
ALTER TABLE brand ADD COLUMN IF NOT EXISTS description VARCHAR(1000);

-- -----------------------------------------------------------------------------
-- 3. branch (Branch) y branch_vibe_tag (@ElementCollection): baja lógica
-- -----------------------------------------------------------------------------
ALTER TABLE branch ADD COLUMN IF NOT EXISTS deleted BOOLEAN NOT NULL DEFAULT FALSE;
UPDATE branch SET deleted = FALSE WHERE deleted IS NULL;
ALTER TABLE branch ALTER COLUMN deleted SET NOT NULL;
ALTER TABLE branch ALTER COLUMN deleted SET DEFAULT FALSE;

CREATE INDEX IF NOT EXISTS idx_branch_brand_deleted ON branch(brand_id, deleted);

CREATE TABLE IF NOT EXISTS branch_vibe_tag (
    branch_id UUID NOT NULL,
    vibe_tag VARCHAR(255),
    CONSTRAINT fk_branch_vibe_tag_branch FOREIGN KEY (branch_id) REFERENCES branch(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_branch_vibe_tag_branch_id ON branch_vibe_tag(branch_id);

-- -----------------------------------------------------------------------------
-- 4. menu (Menu): baja lógica
-- -----------------------------------------------------------------------------
ALTER TABLE menu ADD COLUMN IF NOT EXISTS deleted BOOLEAN NOT NULL DEFAULT FALSE;
UPDATE menu SET deleted = FALSE WHERE deleted IS NULL;
ALTER TABLE menu ALTER COLUMN deleted SET NOT NULL;
ALTER TABLE menu ALTER COLUMN deleted SET DEFAULT FALSE;

CREATE INDEX IF NOT EXISTS idx_menu_branch_active_deleted ON menu(branch_id, is_active, deleted);

-- -----------------------------------------------------------------------------
-- 5. product (Product): baja lógica y garantía NOT NULL en normalized_name
-- -----------------------------------------------------------------------------
ALTER TABLE product ADD COLUMN IF NOT EXISTS deleted BOOLEAN NOT NULL DEFAULT FALSE;
UPDATE product SET deleted = FALSE WHERE deleted IS NULL;
ALTER TABLE product ALTER COLUMN deleted SET NOT NULL;
ALTER TABLE product ALTER COLUMN deleted SET DEFAULT FALSE;

ALTER TABLE product ADD COLUMN IF NOT EXISTS normalized_name VARCHAR(255);
UPDATE product SET normalized_name = LOWER(TRIM(name)) WHERE normalized_name IS NULL;
ALTER TABLE product ALTER COLUMN normalized_name SET NOT NULL;

CREATE INDEX IF NOT EXISTS idx_product_brand_deleted ON product(brand_id, deleted);

-- -----------------------------------------------------------------------------
-- 6. menu_item (MenuItem): garantía defensiva de is_out_of_stock NOT NULL
-- -----------------------------------------------------------------------------
ALTER TABLE menu_item ADD COLUMN IF NOT EXISTS is_out_of_stock BOOLEAN NOT NULL DEFAULT FALSE;
UPDATE menu_item SET is_out_of_stock = FALSE WHERE is_out_of_stock IS NULL;
ALTER TABLE menu_item ALTER COLUMN is_out_of_stock SET NOT NULL;
ALTER TABLE menu_item ALTER COLUMN is_out_of_stock SET DEFAULT FALSE;

-- -----------------------------------------------------------------------------
-- 7. schedule (Schedule): migración desde esquema legacy (day, opening_time,
--    closing_time) al esquema actual (day_of_week, open_time, close_time)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS schedule (
    id UUID PRIMARY KEY,
    branch_id UUID NOT NULL,
    day_of_week VARCHAR(255) NOT NULL,
    open_time TIME WITHOUT TIME ZONE NOT NULL,
    close_time TIME WITHOUT TIME ZONE NOT NULL,
    CONSTRAINT fk_schedule_branch FOREIGN KEY (branch_id) REFERENCES branch(id) ON DELETE CASCADE
);

ALTER TABLE schedule ADD COLUMN IF NOT EXISTS day_of_week VARCHAR(255);
ALTER TABLE schedule ADD COLUMN IF NOT EXISTS open_time TIME WITHOUT TIME ZONE;
ALTER TABLE schedule ADD COLUMN IF NOT EXISTS close_time TIME WITHOUT TIME ZONE;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = 'public'
          AND table_name = 'schedule'
          AND column_name = 'day'
    ) THEN
        EXECUTE 'UPDATE schedule SET day_of_week = day WHERE day_of_week IS NULL AND day IS NOT NULL';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = 'public'
          AND table_name = 'schedule'
          AND column_name = 'opening_time'
    ) THEN
        EXECUTE 'UPDATE schedule SET open_time = opening_time WHERE open_time IS NULL AND opening_time IS NOT NULL';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = 'public'
          AND table_name = 'schedule'
          AND column_name = 'closing_time'
    ) THEN
        EXECUTE 'UPDATE schedule SET close_time = closing_time WHERE close_time IS NULL AND closing_time IS NOT NULL';
    END IF;
END $$;

ALTER TABLE schedule DROP COLUMN IF EXISTS day;
ALTER TABLE schedule DROP COLUMN IF EXISTS opening_time;
ALTER TABLE schedule DROP COLUMN IF EXISTS closing_time;

DELETE FROM schedule
WHERE branch_id IS NULL
   OR day_of_week IS NULL
   OR open_time IS NULL
   OR close_time IS NULL;

ALTER TABLE schedule ALTER COLUMN branch_id SET NOT NULL;
ALTER TABLE schedule ALTER COLUMN day_of_week SET NOT NULL;
ALTER TABLE schedule ALTER COLUMN open_time SET NOT NULL;
ALTER TABLE schedule ALTER COLUMN close_time SET NOT NULL;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint c
        JOIN pg_class rel ON rel.oid = c.conrelid
        JOIN pg_attribute a ON a.attrelid = rel.oid AND a.attnum = ANY(c.conkey)
        WHERE rel.relname = 'schedule'
          AND c.contype = 'f'
          AND a.attname = 'branch_id'
    ) THEN
        ALTER TABLE schedule
            ADD CONSTRAINT fk_schedule_branch
            FOREIGN KEY (branch_id) REFERENCES branch(id) ON DELETE CASCADE;
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'chk_schedule_day_of_week'
    ) THEN
        ALTER TABLE schedule
            ADD CONSTRAINT chk_schedule_day_of_week
            CHECK (day_of_week IN ('MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY'));
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS idx_schedule_branch_id ON schedule(branch_id);

-- -----------------------------------------------------------------------------
-- 8. reservation (Reservation): índice compuesto para agenda y control de cupo
-- -----------------------------------------------------------------------------
CREATE INDEX IF NOT EXISTS idx_reservation_branch_datetime_status
    ON reservation(branch_id, reservation_date_time, status);
