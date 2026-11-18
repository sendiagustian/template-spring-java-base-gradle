-- Reference module (domain/note). Timestamps are UTC.
-- status holds NoteStatusEnum values; the CHECK list must match the enum exactly. SQLite cannot alter a CHECK later:
-- changing the list needs a table rebuild migration (create new table, copy, rename).
CREATE TABLE notes (
    id         INTEGER PRIMARY KEY AUTOINCREMENT,
    owner_id   VARCHAR(100)  NOT NULL,
    title      VARCHAR(150)  NOT NULL,
    content    VARCHAR(2000),
    status     VARCHAR(20)   NOT NULL DEFAULT 'draft'
        CONSTRAINT ck_notes_status CHECK (status IN ('draft', 'published', 'archived')),
    created_at TIMESTAMP     NOT NULL,
    updated_at TIMESTAMP     NOT NULL
);

CREATE INDEX idx_notes_owner_id ON notes (owner_id);
