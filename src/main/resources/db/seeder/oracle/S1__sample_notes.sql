-- Sample data for the reference module (domain/note); delete together with the module.
-- Idempotent: each row is inserted only when no note with the same owner and title exists yet. Timestamps are UTC.
INSERT INTO notes (owner_id, title, content, status, created_at, updated_at)
SELECT 'demo-user', 'Welcome', 'Sample note created by the seeder.', 'published',
       SYS_EXTRACT_UTC(SYSTIMESTAMP), SYS_EXTRACT_UTC(SYSTIMESTAMP)
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM notes WHERE owner_id = 'demo-user' AND title = 'Welcome');

INSERT INTO notes (owner_id, title, content, status, created_at, updated_at)
SELECT 'demo-user', 'Draft idea', NULL, 'draft', SYS_EXTRACT_UTC(SYSTIMESTAMP), SYS_EXTRACT_UTC(SYSTIMESTAMP)
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM notes WHERE owner_id = 'demo-user' AND title = 'Draft idea');
