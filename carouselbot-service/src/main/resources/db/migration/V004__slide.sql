create table if not exists slide (
    id         bigint generated always as identity primary key,
    task_id    bigint                   not null references task (id),
    name       text                     not null,
    content    bytea                    not null,
    created_at timestamp with time zone not null default now(),
    updated_at timestamp with time zone not null default now(),
    unique (task_id, name)
);

create index if not exists slide_task_id on slide (task_id);
