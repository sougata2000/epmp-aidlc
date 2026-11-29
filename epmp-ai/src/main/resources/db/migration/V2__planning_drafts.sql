CREATE TABLE planning_draft (
    id          uuid PRIMARY KEY,
    kind        text NOT NULL CHECK (kind IN ('WBS', 'RISKS')),
    wbs_id      uuid REFERENCES planning_draft (id),
    draft       jsonb NOT NULL,
    created_at  timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CHECK (kind = 'RISKS' OR wbs_id IS NULL)
);
