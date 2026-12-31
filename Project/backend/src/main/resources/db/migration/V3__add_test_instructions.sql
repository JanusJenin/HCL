-- Phase 5: Add optional exam instructions column to test table without altering existing data
ALTER TABLE test
    ADD COLUMN instructions TEXT NULL;
