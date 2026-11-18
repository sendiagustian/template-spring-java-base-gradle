-- Reference module (domain/note). Timestamps are UTC (hibernate.jdbc.time_zone=UTC).
-- DATETIME(6) instead of MySQL TIMESTAMP: TIMESTAMP ends in 2038 and converts by the session time zone.
-- status holds NoteStatusEnum values; the CHECK list must match the enum exactly (enforced from MySQL 8.0.16).
-- To change the list later: ALTER TABLE notes DROP CHECK ck_notes_status, then add it again in a new migration.
CREATE TABLE notes (
    id         BIGINT        NOT NULL AUTO_INCREMENT PRIMARY KEY,
    owner_id   VARCHAR(100)  NOT NULL,
    title      VARCHAR(150)  NOT NULL,
    content    VARCHAR(2000),
    status     VARCHAR(20)   NOT NULL DEFAULT 'draft',
    created_at DATETIME(6)   NOT NULL,
    updated_at DATETIME(6)   NOT NULL,
    INDEX idx_notes_owner_id (owner_id),
    CONSTRAINT ck_notes_status CHECK (status IN ('draft', 'published', 'archived'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;
