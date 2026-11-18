-- Sample data for the reference module (domain/note); delete together with the module.
-- Idempotent: each row is inserted only when no note with the same owner and title exists yet.
-- Timestamps are UTC in epoch milliseconds, the form the SQLite JDBC driver writes for TIMESTAMP columns.
INSERT INTO notes (owner_id, title, content, status, created_at, updated_at)
SELECT 'demo-user', 'Welcome', 'Sample note created by the seeder.', 'published',
       CAST(strftime('%s', 'now') AS INTEGER) * 1000, CAST(strftime('%s', 'now') AS INTEGER) * 1000
WHERE NOT EXISTS (SELECT 1 FROM notes WHERE owner_id = 'demo-user' AND title = 'Welcome');

INSERT INTO notes (owner_id, title, content, status, created_at, updated_at)
SELECT 'demo-user', 'Draft idea', NULL, 'draft',
       CAST(strftime('%s', 'now') AS INTEGER) * 1000, CAST(strftime('%s', 'now') AS INTEGER) * 1000
WHERE NOT EXISTS (SELECT 1 FROM notes WHERE owner_id = 'demo-user' AND title = 'Draft idea');
