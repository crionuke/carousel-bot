create table if not exists service_message (
    id                  bigint generated always as identity primary key,
    chat_id             bigint                   not null,
    telegram_message_id bigint                   not null,
    delete_at           timestamp with time zone not null,
    created_at          timestamp with time zone not null default now(),
    updated_at          timestamp with time zone not null default now()
);

create index if not exists service_message_delete_at on service_message (delete_at);
