# CAROUSELBOT

## Layout

Where a file of each kind lives and what it is called. A skill or a rule names the kind — Slide, Task — and
takes the path from here.

| Kind                | Path                                                                                     |
|---------------------|------------------------------------------------------------------------------------------|
| Specification       | `docs/spec.md` (`README.md` is a one-page overview)                                      |
| Worker workspace    | `carouselbot-worker/src/main/docker/workspace/`                                          |
| Worker skill        | `carouselbot-worker/src/main/docker/workspace/.claude/skills/<name>/`                    |
| Developer skill     | `.claude/skills/<name>/`                                                                 |
| Worker poll script  | `carouselbot-worker/src/main/docker/poll.sh`                                             |
| Template            | `carouselbot-service/src/main/resources/templates/{common,authors/<telegram id>}/<key>/` |
| Template, in a Task | `/home/worker/tasks/<task id>/<drawing>/template/` in the Worker                         |
| Slide, in a Task    | `/home/worker/tasks/<task id>/<drawing>/out/<order>-<what>.png` in the Worker            |
| SQL migration       | `carouselbot-service/src/main/resources/db/migration/V<n>__<what>.sql`                   |
| Dossier             | `outreach/<segment>/<account>/`                                                          |
| Slide, in a Dossier | `outreach/<segment>/<account>/carousel/<order>-<what>.png`                               |
| Candidates          | `outreach/<segment>/candidates.md`                                                       |
| Scouting log        | `outreach/<segment>/scout/<run>.md`                                                      |
| Promo text          | `promo/<promo>/text.md`                                                                  |
| Slide, in a Promo   | `promo/<promo>/carousel/<order>-<what>.png`                                              |

- `<order>` is two digits from `01`; `<what>` is lowercase ASCII words and digits joined with hyphens.
- `<drawing>` is the UTC time the drawing started, `YYYYmmdd-HHMMSS`; a Task holds one per drawing. `<run>` is
  the same shape: the UTC time a scouting run started.
- `<key>` is a Template's directory name: lowercase ASCII words joined with hyphens, at most 32 characters.
- `<segment>` and `<promo>` are shaped like a `<key>`; `<account>` is a Threads username in lower case,
  without the `@`.

## Issues

Issues live in GitHub Issues for this repo. No milestones, no due dates.

## Compatibility

- Code changes in place — no deprecated paths, no transitional API shapes.
- The server's data is live: SQL migrations carry existing rows over (see `.claude/rules/sql-migrations.md`).

## Tests

- Before opening a PR run `./mvnw verify -Dquarkus.container-image.build=false` — what the `verify` workflow runs
  on the PR. Without the flag the run also builds both images, which no check looks at.

## Images

- The `build` workflow, after a merge to `main`, pushes `ghcr.io/crionuke/carouselbot-service` and
  `ghcr.io/crionuke/carouselbot-worker`, each tagged `latest` and `main-SNAPSHOT`. Prose alone builds nothing: a
  `.md` file triggers both workflows only where it is shipped — a Template's `TEMPLATE.md`, the Worker's
  workspace — and nowhere else.
