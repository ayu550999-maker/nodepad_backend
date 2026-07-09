USE notepad;

ALTER TABLE notes
  ADD COLUMN category VARCHAR(60) NULL AFTER content,
  ADD COLUMN tags TEXT NULL AFTER category,
  ADD COLUMN favorite BOOLEAN NOT NULL DEFAULT FALSE AFTER tags,
  ADD COLUMN deleted_at DATETIME NULL AFTER favorite;

CREATE INDEX idx_notes_deleted_at ON notes (deleted_at);
CREATE INDEX idx_notes_favorite ON notes (favorite);
