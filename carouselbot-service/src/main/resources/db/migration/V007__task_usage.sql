alter table task
    add column if not exists cost_usd          numeric(12, 6),
    add column if not exists input_tokens      bigint,
    add column if not exists output_tokens     bigint,
    add column if not exists cache_read_tokens bigint,
    add column if not exists model             text,
    add column if not exists duration_ms       bigint;
