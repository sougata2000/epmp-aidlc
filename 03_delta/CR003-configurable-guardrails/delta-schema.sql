-- Delta migration: V<nnn>__<description>.sql
-- Delta requirement: <DELTA IDs>
-- Compatibility window: <window>

ALTER TABLE <entity_name>
    ADD COLUMN <new_column> VARCHAR(100);

-- Prefer expand -> migrate/backfill -> switch -> contract.
-- Do not combine an incompatible destructive change with the consuming deployment.
-- Provide validation query, estimated duration, locking impact and rollback/forward-fix.

