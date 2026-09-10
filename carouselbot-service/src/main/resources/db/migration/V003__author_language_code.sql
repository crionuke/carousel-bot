alter table author
    add column if not exists language_code text;

update author a
set language_code = latest.language_code
from (select distinct on (author_id) author_id,
             coalesce(payload -> 'message' -> 'from' ->> 'language_code',
                      payload -> 'callback_query' -> 'from' ->> 'language_code') as language_code
      from message
      order by author_id, id desc) as latest
where a.id = latest.author_id
  and latest.language_code is not null;
