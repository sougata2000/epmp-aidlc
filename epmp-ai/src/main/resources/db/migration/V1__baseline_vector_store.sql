-- V1 baseline: vector_store for epmp-ai.
-- Mirrors the DDL Spring AI's pgvector store generates when initialize-schema=true
-- (documented Spring AI pgvector schema; dimension 768 = nomic-embed-text).
-- Idempotent (IF NOT EXISTS) so it can run against a database Spring AI already initialised.
-- Verify against a database created by Spring AI 2.0.1 before production (see 02_service/BASELINE-VERSION.md).
CREATE EXTENSION IF NOT EXISTS vector;
CREATE EXTENSION IF NOT EXISTS hstore;
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE IF NOT EXISTS vector_store (
    id        uuid DEFAULT uuid_generate_v4() PRIMARY KEY,
    content   text,
    metadata  json,
    embedding vector(768)
);

CREATE INDEX IF NOT EXISTS spring_ai_vector_index
    ON vector_store USING hnsw (embedding vector_cosine_ops);
