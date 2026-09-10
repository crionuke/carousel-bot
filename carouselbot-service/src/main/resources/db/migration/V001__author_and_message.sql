create table if not exists author (
    id                  bigint generated always as identity primary key,
    telegram_id         bigint                   not null unique,
    chat_id             bigint                   not null,
    username            text,
    first_name          text,
    last_name           text,
    created_at          timestamp with time zone not null default now(),
    updated_at          timestamp with time zone not null default now()
);

create table if not exists message (
    id                  bigint generated always as identity primary key,
    author_id           bigint                   not null references author (id),
    chat_id             bigint                   not null,
    telegram_message_id bigint,
    text                text,
    payload             jsonb                    not null,
    created_at          timestamp with time zone not null default now(),
    updated_at          timestamp with time zone not null default now()
);

create index if not exists message_author_id on message (author_id);
