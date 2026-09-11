alter table task
    add column if not exists template_key text;

update task
set template_key = 'basic'
where template_key is null;

alter table task
    alter column template_key set not null;
