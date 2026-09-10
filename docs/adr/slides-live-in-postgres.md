# Slides live in Postgres

A Slide is a row of the `slide` table: its Task, its name and its PNG bytes, kept for as long as the Task. The
service holds no files on disk and mounts no volume: Postgres is the only state the stack carries, and a backup of
it carries the Slides along with the Tasks they belong to.
