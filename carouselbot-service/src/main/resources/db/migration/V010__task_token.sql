alter table task add column if not exists token text;

update task set token = replace(gen_random_uuid()::text, '-', '') where status = 'DONE' and token is null;

create unique index if not exists task_token on task (token);
