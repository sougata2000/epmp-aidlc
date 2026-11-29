-- Older installations may already have a 1536-dimensional table when V1 runs.
DO $$
DECLARE
    embedding_type text;
BEGIN
    LOCK TABLE vector_store IN ACCESS EXCLUSIVE MODE;

    SELECT format_type(atttypid, atttypmod)
    INTO embedding_type
    FROM pg_attribute
    WHERE attrelid = 'vector_store'::regclass
      AND attname = 'embedding'
      AND NOT attisdropped;

    IF embedding_type = 'vector(768)' THEN
        RETURN;
    END IF;

    IF embedding_type IS DISTINCT FROM 'vector(1536)' THEN
        RAISE EXCEPTION 'Unexpected vector_store.embedding type: %', embedding_type;
    END IF;

    IF EXISTS (SELECT 1 FROM vector_store) THEN
        RAISE EXCEPTION 'Cannot change vector_store dimensions because it contains existing chunks'
            USING HINT = 'Preserve the existing chunks and re-embed their source documents in a separate 768-dimensional store.';
    END IF;

    ALTER TABLE vector_store ALTER COLUMN embedding TYPE vector(768);
END
$$;
