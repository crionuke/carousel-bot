---
paths:
  - "carouselbot-service/src/main/resources/db/migration/*.sql"
---

# SQL migrations

- Every table carries `created_at timestamp with time zone not null default now()` and
  `updated_at timestamp with time zone not null default now()`.
- A migration preserves existing rows: a schema change carries the data over (`alter table`,
  `insert … select`). A populated table or column is dropped only in the change that deletes the code owning it,
  never merely restructured away.
- A migration file merged to `main` is never edited; a schema change is a new file with the next version number:
  `V002__run.sql`, not an altered `V001__schema.sql`.
