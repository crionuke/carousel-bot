create table if not exists task (
    id          bigint generated always as identity primary key,
    message_id  bigint                   not null unique references message (id),
    status      text                     not null,
    reason      text,
    taken_at    timestamp with time zone,
    finished_at timestamp with time zone,
    created_at  timestamp with time zone not null default now(),
    updated_at  timestamp with time zone not null default now()
);

create index if not exists task_status on task (status);
