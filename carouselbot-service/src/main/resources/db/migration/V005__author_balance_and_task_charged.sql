-- Existing Authors are backfilled with five Carousels; the column default is dropped right after, so a new
-- Author's Balance comes from `balance.initial` alone. Every existing Task is an Admin's and was never charged.
alter table author
    add column if not exists balance integer not null default 5;

alter table author
    alter column balance drop default;

alter table task
    add column if not exists charged boolean not null default false;

alter table task
    alter column charged drop default;
