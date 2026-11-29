-- Baseline database objects for epmp-ai (as-is, 2026-11-14).
--
-- Reference only. The executable schema is the Flyway migration
-- `epmp-ai/src/main/resources/db/migration/V1__baseline_vector_store.sql`; start-up schema creation by
-- Spring AI is now off (`initialize-schema: false`). Earlier, Spring AI created the `vector_store` table and an HNSW index (cosine distance) at start-up, using the
-- embedding dimension reported by the configured embedding model (nomic-embed-text).
-- V1 follows Spring AI's documented pgvector DDL (dimension 768). It was not diffed against a database
-- created by Spring AI 2.0.1: do that before production.

CREATE EXTENSION IF NOT EXISTS vector;

-- Table: vector_store (created by Spring AI)
--   id          uuid, primary key
--   content     text    -- chunk text
--   metadata    json    -- documentId, projectId, filename, ingestedAt, chunkNumber, reader metadata
--   embedding   vector  -- dimension from the embedding model
--
-- Planned (see GEN-046): metadata for type, module and access, delivered as a new Flyway migration.
