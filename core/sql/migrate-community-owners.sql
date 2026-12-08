-- Run in eridt with the backend stopped when upgrading an existing database.
-- For a new database, run after both services have created their tables.
BEGIN;

ALTER TABLE suberidt_memberships
    ADD COLUMN IF NOT EXISTS is_owner BOOLEAN NOT NULL DEFAULT FALSE;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM pg_attribute
        WHERE attrelid = 'suberidt'::regclass AND attname = 'owner_id' AND NOT attisdropped
    ) THEN
        INSERT INTO suberidt_memberships (suberidt_id, user_id, joined_at, is_owner)
        SELECT id, owner_id, CURRENT_TIMESTAMP, TRUE
        FROM suberidt
        WHERE owner_id IS NOT NULL
        ON CONFLICT (suberidt_id, user_id) DO UPDATE SET is_owner = TRUE;
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conrelid = 'suberidt_memberships'::regclass AND conname = 'fk_memberships_user'
    ) THEN
        ALTER TABLE suberidt_memberships
            ADD CONSTRAINT fk_memberships_user FOREIGN KEY (user_id) REFERENCES users (id);
    END IF;
END $$;

CREATE UNIQUE INDEX IF NOT EXISTS suberidt_memberships_one_owner
    ON suberidt_memberships (suberidt_id) WHERE is_owner;

ALTER TABLE suberidt
    DROP COLUMN IF EXISTS owner_id,
    DROP COLUMN IF EXISTS owner_name;

COMMIT;
