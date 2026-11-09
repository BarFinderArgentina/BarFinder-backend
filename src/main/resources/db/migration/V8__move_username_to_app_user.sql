-- =============================================================================
-- Migration V8: Move username from customer to base table app_user
-- =============================================================================

-- 1. Add username column to app_user if not exists
ALTER TABLE app_user ADD COLUMN IF NOT EXISTS username VARCHAR(255);

-- 2. Migrate existing usernames from customer to app_user (if column exists)
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 
        FROM information_schema.columns 
        WHERE table_schema = 'public' 
          AND table_name = 'customer' 
          AND column_name = 'username'
    ) THEN
        EXECUTE '
            UPDATE app_user u
            SET username = c.username
            FROM customer c
            WHERE u.id = c.id AND c.username IS NOT NULL
        ';
    END IF;
END $$;

-- 3. Update the currently registered owner if present
UPDATE app_user
SET username = 'dueno_bar'
WHERE email = 'yanifadu@gmail.com' AND username IS NULL;

-- 4. Add unique constraint on app_user(username)
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'uk_app_user_username'
    ) THEN
        ALTER TABLE app_user ADD CONSTRAINT uk_app_user_username UNIQUE (username);
    END IF;
END $$;

-- 5. Drop constraint and column from customer table
ALTER TABLE customer DROP CONSTRAINT IF EXISTS uk_irnrrncatp2fvw52vp45j7rlw;
ALTER TABLE customer DROP COLUMN IF EXISTS username;
