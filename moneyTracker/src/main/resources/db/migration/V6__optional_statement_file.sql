-- Originals can be deleted after parsing (app.storage.retain-originals=false),
-- leaving the statement metadata and transactions without a stored file.
ALTER TABLE statements ALTER COLUMN file_url DROP NOT NULL;
