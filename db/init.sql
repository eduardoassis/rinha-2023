CREATE EXTENSION IF NOT EXISTS pg_trgm;

CREATE TABLE IF NOT EXISTS pessoas (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    apelido VARCHAR(32) NOT NULL UNIQUE,
    nome VARCHAR(100) NOT NULL,
    nascimento CHAR(10) NOT NULL,
    stack VARCHAR(1024),
    busca_trgm TEXT GENERATED ALWAYS AS (
        LOWER(nome || apelido || COALESCE(stack, ''))
    ) STORED
);

CREATE INDEX CONCURRENTLY IF NOT EXISTS idx_pessoas_busca_trgm ON pessoas USING GIST (busca_trgm gist_trgm_ops(siglen=64));