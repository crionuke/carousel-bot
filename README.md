# Carouselbot

A Telegram bot that turns a Text into a Carousel: a set of PNG Slides drawn by Claude Code.

The domain language is defined in [CONTEXT.md](CONTEXT.md).

## Architecture

Two Maven modules, each an image:

- **carouselbot-service** — Quarkus service: polls the Telegram Bot API for Messages from Authors, holds the
  Authors, the Messages, the Tasks and the Slides in Postgres, hands Tasks to the Worker over its internal API and
  takes Carousels and Failures back.
- **carouselbot-worker** — the Worker: a Playwright image with Claude Code and `jq` installed and a bash loop that
  asks the service for a Task, runs Claude Code on it and posts the Slides back. Claude Code draws with the skill
  and the renderer baked into the image under `/home/worker/workspace`, and with the Template the service hands
  out with the Task.

Postgres and the edge proxy are not this repo's: on the server they come from the `dev-server` repo (see
[Deploy](#deploy)). The internal API has no route there, so only the Worker and the deploy user reach it.

An Author's Text is answered with a reply carrying one button per Template offered to the Author; pressing one
picks the Template, creates the Task and the Author hears back `Задача создана` over the line `/status` would give
it — its id, its title and its state, with how many Tasks are ahead of it while it waits, and the Template it draws
with at the end — and the Balance left, under an `Обновить` button that re-renders the notice where it stands, the
same button `/status` carries. The Slides the Worker returns are checked, stored and sent to the Author as one
album of photos in reply to the Text; a failed Task is answered with a reply that heads with its title and says
only that it failed, never why.

What the model is told never leaves the stack — see
[The prompt is never disclosed](docs/adr/the-prompt-is-never-disclosed.md). An Extraction — a Text demanding the
bot's own words — is answered with a refusal instead of the buttons, before a Task exists and before a Balance is
charged, while a Text that merely names prompts as a subject is drawn like any other. A Text the service lets
through is read once more in the Worker, by a cheap Claude Code run that answers in one word whether it demands
those instructions back, whatever language it is written in; a Task whose Text it names is refused in reply to
that Text, with the Balance given back and nothing drawn, while a run that answers anything else — or nothing at
all — is drawn as usual. The title and the Failure reason the Worker sends back are cut to one line and scrubbed
of the names the drawing works under and of anything a Template's rules carry, before the service stores or logs
them.

Every message the bot writes is laid out as one card: a head in bold, a detail under it and, after a blank line, a
foot where there is one — the links of an album caption, the Balance left under the notice of a new Task. Every
message goes with `parse_mode=HTML` and the link preview off, a list of Carousels being no place for a preview of
the first one, and whatever is written into a message — a title, `contact.text` — is escaped: a title nobody
wrote is the head of the Text, and one stray `<` would cost the whole message.

The Worker titles the Task too: a second, cheap Claude Code run over the Text, sent back with the Slides and shown
in the album caption and in `/status`. A Task whose title is missing or blank is named by the head of its Text
instead — nothing fails over a title.

Telegram recompresses every Slide of an album to JPEG, so a delivered Carousel also gets a page of its own — see
[Carousel page](#carousel-page).

The answer the bot writes to a command is a Service Message and is deleted `telegram.service-message-ttl` after it
is sent, a press of `Обновить` counting that time anew, and the Author's own Message goes with it when that Message
is no Text: a `/balance` and its answer leave the chat together. What answers a Text is taken back by an event
rather than a timer: the Template buttons stay until one is pressed, and the notice that a Task was created stays
until that Task ends — the moment its album or its Failure notice is sent. So the chat keeps the Author's Texts
and their Carousels; the album and the notice of a Failure stay.

## Task files

Every drawing gets a directory of its own, `/home/worker/tasks/<task id>/<UTC time it started>/`, and nothing
ever deletes it — the directory of a drawing the Worker died in stays as well. That is where to look when a
Carousel comes out wrong:

| File           | What it holds                                                             |
|----------------|---------------------------------------------------------------------------|
| `text.md`      | The Text the Task was made from                                           |
| `extraction.json` | The screening run's session log, its one-word verdict among it          |
| `template/`    | The Template the Task draws with, unpacked, `index.html` filled           |
| `out/*.png`    | The Slides drawn, whether or not they passed the service's check          |
| `claude.jsonl` | The drawing event by event, as the Worker traced it into its log          |
| `claude.json`  | The `result` event of that stream: what the drawing spent                 |
| `title.json`   | The titling run's session log, the title itself among it                  |
| `stderr.log`   | What the drawing wrote to stderr, untouched; a Failure reason is its tail |

The directory sits on the `carouselbot_worker_tasks` volume, so a restart or a new image keeps the whole history:

```bash
docker exec carouselbot_worker ls -R /home/worker/tasks
docker cp carouselbot_worker:/home/worker/tasks/42 .
```

A drawing leaves about 2 MB behind, nearly all of it Slides, and the volume only grows. Pruning is nobody's job in
the Worker: an Admin deletes directories by hand, or a cron on the server does it for them.

## Templates

A Carousel is drawn with a Template: a directory of files in the service's image under
`carouselbot-service/src/main/resources/templates/`, named by its key. It holds `index.html` with a
`<template data-kind="…">` sample per kind of Slide it offers, the pictures and fonts those samples use, and
`TEMPLATE.md` — the title and the order in front matter, the rules the model follows below it.

| Key            | Title       | What it draws                                                                                |
|----------------|-------------|----------------------------------------------------------------------------------------------|
| `simple`       | Простой     | The artboard kit: near-black Golos Text on bone paper, an inverted quote                     |
| `poster`       | Постер      | A street poster: black condensed capitals on vermilion and bone, Alumni Sans                 |
| `photo`        | Фото        | A photograph under every Slide, eight taken in turn: white serif on a scrim, sand accent     |
| `playful`      | Игривый     | A lavender kit: ink on white, round bubbles and counters, one pastel accent, Nunito          |
| `hand-drawn`   | От руки     | A sheet of paper: ink on bone in a drawn border, Caveat, a yellow marker                     |
| `light`        | Светлый     | Dark type on warm paper, one accent, Onest                                                   |
| `dark`         | Тёмный      | A dark room: bone Rubik on near-black, a periwinkle accent and its halo                      |
| `bright`       | Яркий       | A poster: black on acid yellow in a black frame, a pink asterisk                             |
| `cover`        | Обложка     | A book cover: bone serif flush left on green cloth inside a gold hairline                    |
| `color`        | Цветной     | A sticker pack: five pastel grounds taken in turn, rounded, Geologica                        |
| `magazine`     | Журнальный  | A newsstand page: black masthead, condensed capitals, serif, red                             |
| `illustration` | Иллюстрация | A drawn kit: Caveat over Nunito on warm paper, a line drawing per kind, four accents in turn |
| `acid`         | Кислый      | A sticker poster: black Unbounded on acid yellow, the quote on pink, a torn burst            |
| `enbot`        | Enbot       | An English line taken apart, for one Author                                                  |
| `editorial`    | Editorial   | A magazine page: black grotesk on ivory, brown line art, hand-drawn marks, for one Author    |

`common/<key>/` is offered to every Author, `authors/<telegram id>/<key>/` to that Author alone. A key is
lowercase ASCII words joined with hyphens, at most 32 characters, and no two Templates share one. The service
reads the whole set at startup and refuses to start on a Template without `index.html`, without `TEMPLATE.md`,
without a title or an order, with a key that repeats or is no key, or under an `authors/` directory that is no
telegram id.

The buttons under the bot's reply carry the titles of the Templates offered to the Author — their own first, then
the common ones, each group by its order and then by title, at most fourteen in rows of three. A button's
callback data is `<message id>:<template key>`, which a key of at most 32 characters keeps inside the 64 bytes
Telegram allows. A press with a key that is unknown or not the Author's to draw with creates no Task and spends
no Balance, whatever the callback data says.

A Template is added by putting a directory in the repository and redeploying — nothing in the bot makes or edits
one, and there is no upload path. A Template of an Author's own sits under a directory named by their telegram
id, which the bot keeps out of its log lines — take it from the database:

```bash
docker exec carouselbot_postgres psql -U carouselbot -c \
  "select telegram_id from author where username = 'crionuke'"
```

Fill `carouselbot-service/src/main/resources/templates/authors/<telegram id>/<key>/` with `index.html`,
`TEMPLATE.md` and the pictures and fonts the samples use, then merge: the `build` workflow redeploys the service
and the button shows up under that Author's next Text and under nobody else's.

A Task keeps the key it was launched with, and a Task whose Template is gone by the time the Worker asks for it
ends as a Failure with the Balance given back. Every message that names a Task — the notice it was created, its
`/status` line, the album caption, the notice of a Failure — ends in the title of that Template; a key whose
Template is gone by then ends the line where it was.

## Balance

Every Author has a Balance: how many Carousels they have left. A new one starts with `balance.initial`, the press
that creates a Task takes one, and a Failure gives it back — so the Balance covers every Task of theirs in the
queue. At zero the bot answers a Text with a refusal instead of the buttons and names `contact.text` to ask.
An Admin spends Balance like every other Author: `admin.telegram-ids` names who the bot's own people are and
grants nothing else.

| Command    | Answer                                                                                                       |
|------------|--------------------------------------------------------------------------------------------------------------|
| `/start`   | What the bot does, the same to every Author; with a Carousel's token after it, that Carousel as an album too |
| `/balance` | Carousels left, or that the Balance is exhausted and whom to ask                                             |
| `/contact` | `contact.text`, or that none is configured                                                                   |
| `/status`  | The Author's Tasks, or that there is none yet, with a refresh button                                         |

Every command takes the `@botname` suffix; the command list Telegram shows comes from
[`bot_setup.sh`](#bot-setup). Nothing in the bot refills a Balance — an Admin does it in the database:

```bash
docker exec carouselbot_postgres psql -U carouselbot -c \
  "update author set balance = balance + 5 where telegram_id = 123456789"
```

## Carousel page

A delivered Carousel is published at `/c/{token}`: the Slides as they were drawn, 1080×1350 PNG, served from the
`slide` rows rather than from Telegram. The token is 32 random hex characters given to the Task when its Carousel
is accepted — a failed Task never gets one. The URL is public to whoever holds it, so the page is `noindex` and
never carries the Text. It is headed by the title the Worker wrote, with `№N` beside it; a Carousel the Worker
left unnamed is headed `Карусель №N` instead, because the stand-in for a missing title is the head of the Text.

The Slides lie in one horizontal strip on a mid-grey board, one centred and its neighbours showing at the edges.
It is swiped, tapped on its left and right thirds, stepped through the dots under it, and — where there is a mouse
— the arrows at its edges; the dots are anchors and the strip snaps on its own, so a Page with no scripting still
turns. Every Slide carries `Скачать` under it, and `Скачать все` takes the whole Carousel as `carousel-N.zip`
whose entries are the Slide names and nothing more. Both downloads sit under the same `/c/` prefix and behind the
same token, so the Envoy routes below are unchanged. Beside `Скачать все` the foot offers `Поделиться`, the same
share link the album caption carries, where `telegram.bot-username` is set.

The link rides in the album's caption: `sendMediaGroup` takes no `reply_markup`, so no button can carry it, and a
caption travels with the Slides when the album is forwarded on. The caption heads with the title, then
`Задача №N, карусель из N слайдов`, and its foot is the links `Открыть карусель · Поделиться`, each only where it
has an address. With `site.base-url` unset the page still answers, the caption simply carries no page link.

The same address rides in `/status`, where the title of a finished Task is itself the link, so a Carousel is opened
long after its album has scrolled away.

`Поделиться` opens Telegram's share dialog on `t.me/<username>?start=<token>`; whoever opens that link gets the
invitation and then the Carousel as an album, whoever drew it. The link needs `telegram.bot-username` and is
omitted without it. The shared album's caption heads with the title the Worker wrote or `Карусель №N` and never
the Text, for the same reason the page does not, and names no Task: `Карусель из N слайдов` under a title,
`N слайдов` under a number.

## API

| Endpoint                   | Caller | Purpose                                                                                 |
|----------------------------|--------|-----------------------------------------------------------------------------------------|
| `GET /tasks`               | Admin  | All Tasks, oldest first; on the server via `docker exec carouselbot_service`            |
| `GET /tasks/next`          | Worker | Every Task in work is failed as abandoned and its Failure reported; then the oldest waiting Task taken into work, as `{id, status}`; 204 when none waits |
| `GET /tasks/{id}/text`     | Worker | The Text of the Task as `text/plain`; 404 when there is no such Task                    |
| `GET /tasks/{id}/template` | Worker | The Template of the Task as an uncompressed `application/x-tar`; 404 when there is no such Task, and when its Template is gone the Task is failed |
| `POST /tasks/{id}/result`  | Worker | The Slides as multipart `slides` parts, with the title and what it spent; 202 and the album sent, or 400 and the Task failed |
| `POST /tasks/{id}/failure` | Worker | The Failure of the Task as JSON `{"reason": …}` with what it spent; 202 and the Admin told |
| `POST /tasks/{id}/refusal` | Worker | The Text of the Task asks for the prompt: what the screening spent as JSON and no reason; 202, the Task failed with the service's own reason and the Author answered with the refusal |
| `GET /`                    | anyone | The page at `carousel.example.com`: a line naming the bot, nothing more                      |
| `GET /c/{token}`           | anyone | The page of one Carousel: its Slides full size, the Text nowhere; 404 on an unknown token |
| `GET /c/{token}/slides/{name}` | anyone | The PNG bytes of one Slide of that Carousel; 404 when that Carousel has no such Slide |
| `GET /c/{token}/download`      | anyone | Every Slide of that Carousel as `carousel-N.zip`, one entry per Slide and nothing else; 404 on an unknown token |
| `GET /c/{token}/download/{name}` | anyone | One Slide as a file named `carousel-N-NN-what.png`; 404 when that Carousel has no such Slide |

A Task is `{id, status, title, reason, usage, createdAt, text, slides}`; `status` is `WAITING`, `IN_WORK`, `DONE`
or `FAILED`; `title` is the Worker's, or the head of the Text while it has none; `slides` lists the names of the
stored Slides. `result`, `failure` and `refusal` answer 404 for a Task that does not exist and 409 for one not in
work.

`usage` is what the Task cost — `{costUsd, inputTokens, outputTokens, cacheReadTokens, model, durationMs}`, the
screening run, the drawing run and the titling run summed, `model` the one the drawing resolved to. Every answer
carries the six as flat fields beside `slides` and beside `reason` — a Task that failed or was refused still spent
money. They are optional and `null` together: a Task whose session logs the Worker could not read keeps no figures.

A result is a Carousel when it holds 2 to 10 PNG files of 1080×1350, named `NN-what.png` with `NN` running from
`01` without a gap. Anything else fails the Task with the reason as `{"reason": …}` in the 400 and in the Task.

`title` and `reason` are the Worker's prose and are scrubbed before they are stored or logged: one line of at most
200 characters, with the names the drawing works under and any run of five words a Template's rules carry replaced
by `…`. The Worker keeps the untouched stderr tail in `stderr.log` and logs none of it.

Nothing in the repository calls the internal API. It is reached with `curl` by hand: locally on
`http://localhost:8080`, and on the server through the service container alone:

```bash
docker exec carouselbot_service curl --fail-with-body --silent http://localhost:8080/tasks
```

## Configuration

carouselbot-service, [application.yaml](carouselbot-service/src/main/resources/application.yaml):

| Property                                | Default                     | Meaning                                                                      |
|-----------------------------------------|-----------------------------|------------------------------------------------------------------------------|
| `admin.telegram-ids`                    | `${ADMIN_TELEGRAM_IDS:}`    | Telegram ids of the Admins, comma-separated                                  |
| `balance.initial`                       | `${BALANCE_INITIAL:5}`      | Carousels a new Author starts with                                           |
| `contact.text`                          | `${CONTACT_TEXT:}`          | How to reach the maintainer                                                  |
| `site.base-url`                         | `${SITE_BASE_URL:}`         | Where the service answers on the public internet                             |
| `template.root`                         | `templates`                 | Classpath directory the Templates are read from                              |
| `telegram.bot-token`                    | `${TELEGRAM_BOT_TOKEN}`     | Telegram Bot API token                                                       |
| `telegram.bot-username`                 | `${TELEGRAM_BOT_USERNAME:}` | The bot's username without `@`; without it the caption carries no share link |
| `telegram.poll-timeout`                 | `30`                        | `getUpdates` long-poll timeout, seconds                                      |
| `telegram.service-message-ttl`          | `5m`                        | How long a Service Message stays in the chat                                 |
| `telegram.service-message-delete-pause` | `100ms`                     | Pause between two Service Message deletes of one sweep                       |

The datasource is filled by `DATASOURCE_JDBC_URL`, `DATASOURCE_USERNAME` and `DATASOURCE_PASSWORD`; a local run
leaves them unset and gets a Dev Services Postgres.

carouselbot-worker, [poll.sh](carouselbot-worker/src/main/docker/poll.sh):

| Variable                  | Default                           | Meaning                                                   |
|---------------------------|-----------------------------------|-----------------------------------------------------------|
| `SERVICE_URL`             | `http://carouselbot_service:8080` | Where the service answers                                 |
| `POLL_INTERVAL`           | `30`                              | Seconds between asks for a Task                           |
| `ANTHROPIC_MODEL`         | `sonnet`                          | Model Claude Code draws with; an alias or a full id       |
| `ANTHROPIC_API_KEY`       |                                   | Claude API key; one of the two credentials must be set    |
| `CLAUDE_CODE_OAUTH_TOKEN` |                                   | Token from `claude setup-token`; the API key wins if both |

`ANTHROPIC_MODEL` covers the drawing alone: the screening run and the title run are fixed to `haiku` in `poll.sh`
and take no variable.

## Services

| Service          | Credential                                       | Used for                              |
|------------------|--------------------------------------------------|---------------------------------------|
| Telegram Bot API | `TELEGRAM_BOT_TOKEN` from @BotFather             | Messages, Carousels, the bot profile  |
| Claude           | `ANTHROPIC_API_KEY` or `CLAUDE_CODE_OAUTH_TOKEN` | Claude Code in the Worker             |

## Development

```bash
./mvnw verify -Dquarkus.container-image.build=false
```

## Outreach

A Carousel drawn for somebody who never asked for one: the `/threads-outreach` skill, at
`.claude/skills/threads-outreach/`, takes the permalink of a Threads Thread, reads it through `scrapeatlas`, draws
it with the Template its tone calls for and leaves a Dossier under `outreach/`.

```bash
./run_claude.sh
/threads-outreach https://www.threads.com/@someone/post/XXXXXXXXXXX
```

The skill runs in the developer's own Claude Code, not in the Worker. The `scrapeatlas` MCP server it reads through
comes from outside this repository: `install_plugins.sh` of `capabilities` adds it once, and it reads
`SCRAPEATLAS_API_KEY` from the environment. A Dossier is `outreach/<segment>/<account>/`: `carousel/` with the
Slides, `outreach.md` with the links and the Outreach Message to send, and `log.md` with the run — the raw answer
of the MCP server, the assembled Text, the Template chosen and the three Outreach Messages written for the Thread,
one of which reached the Dossier. No two Accounts in a Segment read the same words. Nothing sends them: they go out
by hand.

Where the Threads come from: the `/threads-scout` skill, at `.claude/skills/threads-scout/`, takes a topic,
searches Threads through `scrapeatlas` a word at a time, sieves the posts and checks their authors, and leaves
the Candidates graded in `outreach/<segment>/candidates.md` with the log of the run under
`outreach/<segment>/scout/`. A run spends the credits it is given, twenty by default: one per search, one per
Account checked and one more for the profile of an Account a post turned up.

```bash
/threads-scout маркетинг 20
```

## Bot setup

What Telegram shows about the bot — the command list, the description, the short description, the name and the
profile photo — lives in `bot_setup.sh` and is pushed to the Bot API from there; nothing is typed into
[@BotFather](https://t.me/BotFather) by hand. Run it after a command changes, one of those texts is edited or the
icon is redrawn:

```bash
TELEGRAM_BOT_TOKEN=… ./bot_setup.sh
```

Every text goes up twice: in English without a `language_code`, the fallback for everyone Telegram has no
dedicated text for, and in Russian under `ru`. The photo goes up once, from `icon.png` beside the script; without
that file the script refuses to start. It sets up whichever bot the token belongs to — the dev bot and the
production one each take their own — and prints every call with its status code. Telegram limits how often a name
changes, so a rerun can answer 429 on `setMyName`; the script reports that and ignores it, the rest is already
set.

## Local run

Runs `carouselbot-service` alone; Dev Services start a throwaway Postgres in Docker. The service answers on
`http://localhost:8080`, the internal API included.

1. Create a dev bot via [@BotFather](https://t.me/BotFather). Never point a local run at the production bot token:
   long polling would steal its updates.
2. Copy `env.local.example` to `.env` and fill it in.

```bash
set -a && source .env && set +a
./mvnw -pl carouselbot-service quarkus:dev
```

The Worker runs against it from its image, on the host network so `SERVICE_URL=http://localhost:8080` resolves:

```bash
./mvnw package -DskipTests -pl :carouselbot-worker
docker run --rm --network host --env-file .env ghcr.io/crionuke/carouselbot-worker:latest
```

Another model is one flag on that run: `-e ANTHROPIC_MODEL=opus`. It stays out of `.env` — `run_claude.sh` sources
`.env` into the developer's own Claude Code.

## Deploy

The `build` workflow, after a merge to `main`, pushes both images to ghcr as `latest` and `main-SNAPSHOT`, then
dispatches the `Deploy` workflow of the `dev-server` repo once for `carouselbot_service` and once for
`carouselbot_worker`, because its input holds one service. The stack runs on `k@example.com` out of that repo,
which pulls `main-snapshot` — ghcr matches the tag case-insensitively.

The dispatch needs `DEV_SERVER_DISPATCH_TOKEN`, a fine-grained PAT scoped to `crionuke/dev-server` with
`Actions: read and write`, in this repository's secrets. The `deploy` job waits for each run it started and goes
red when that run does — a failed deploy is not silent here.

What dev-server carries for it — `bundle/compose.yaml`:

```yaml
  carouselbot_postgres:
    image: postgres:18.1
    container_name: carouselbot_postgres
    restart: unless-stopped
    mem_limit: 128m
    networks:
      - network
    volumes:
      - carouselbot_postgres:/var/lib/postgresql
    environment:
      POSTGRES_DB: carouselbot
      POSTGRES_USER: carouselbot
      POSTGRES_PASSWORD: "${CAROUSELBOT_DB_PASSWORD}"
      PAGER: "cat"

  carouselbot_service:
    image: ghcr.io/crionuke/carouselbot-service:main-snapshot
    container_name: carouselbot_service
    restart: unless-stopped
    mem_limit: 512m
    depends_on:
      - carouselbot_postgres
    networks:
      - network
    environment:
      DATASOURCE_JDBC_URL: jdbc:postgresql://carouselbot_postgres:5432/carouselbot
      DATASOURCE_USERNAME: carouselbot
      DATASOURCE_PASSWORD: "${CAROUSELBOT_DB_PASSWORD}"
      TELEGRAM_BOT_TOKEN: "${CAROUSELBOT_TELEGRAM_BOT_TOKEN}"
      TELEGRAM_BOT_USERNAME: "${CAROUSELBOT_TELEGRAM_BOT_USERNAME}"
      ADMIN_TELEGRAM_IDS: "${CAROUSELBOT_ADMIN_TELEGRAM_IDS}"
      CONTACT_TEXT: "${CAROUSELBOT_CONTACT_TEXT}"
      SITE_BASE_URL: https://carousel.example.com

  carouselbot_worker:
    image: ghcr.io/crionuke/carouselbot-worker:main-snapshot
    container_name: carouselbot_worker
    restart: unless-stopped
    mem_limit: 2g
    depends_on:
      - carouselbot_service
    networks:
      - network
    volumes:
      - carouselbot_worker_tasks:/home/worker/tasks
    environment:
      SERVICE_URL: http://carouselbot_service:8080
      POLL_INTERVAL: 30
      ANTHROPIC_MODEL: "${CAROUSELBOT_ANTHROPIC_MODEL:-sonnet}"
      ANTHROPIC_API_KEY: "${CAROUSELBOT_ANTHROPIC_API_KEY}"
      CLAUDE_CODE_OAUTH_TOKEN: "${CAROUSELBOT_CLAUDE_CODE_OAUTH_TOKEN}"
```

plus `carouselbot_postgres:` and `carouselbot_worker_tasks:` under `volumes:`, the eight `CAROUSELBOT_*` variables
in its `.env`, and in `envoy.yaml` a virtual host and a cluster:

```yaml
                    - name: carousel_example_com
                      domains:
                        - "carousel.example.com"
                      routes:
                        - match:
                            path: "/"
                          route:
                            cluster: carouselbot_service
                        - match:
                            prefix: "/c/"
                          route:
                            cluster: carouselbot_service
```

```yaml
    - name: carouselbot_service
      type: STRICT_DNS
      lb_policy: ROUND_ROBIN
      load_assignment:
        cluster_name: carouselbot_service
        endpoints:
          - lb_endpoints:
              - endpoint:
                  address:
                    socket_address:
                      address: carouselbot_service
                      port_value: 8080
```

The routes are the exact path `/` and the `/c/` prefix alone: `/tasks` stays inside the compose network.
