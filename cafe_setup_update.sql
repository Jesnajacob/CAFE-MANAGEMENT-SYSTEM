-- ============================================================
-- RUN THIS IF YOU ALREADY HAVE THE TABLES FROM BEFORE
-- Adds any missing columns for the new features
-- ============================================================

-- Add is_active column if missing (safe to run multiple times)
BEGIN
  EXECUTE IMMEDIATE 'ALTER TABLE cafe_menu ADD (is_active NUMBER(1) DEFAULT 1)';
  EXCEPTION WHEN OTHERS THEN NULL;
END;
/

-- Add created_at column to cafe_users if missing
BEGIN
  EXECUTE IMMEDIATE 'ALTER TABLE cafe_users ADD (created_at DATE DEFAULT SYSDATE)';
  EXCEPTION WHEN OTHERS THEN NULL;
END;
/

-- Set all existing menu items as active
UPDATE cafe_menu SET is_active = 1 WHERE is_active IS NULL;
COMMIT;

SELECT 'Setup complete!' AS status FROM DUAL;
