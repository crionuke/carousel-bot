# Carouselbot

A Telegram bot that turns any text into a carousel of PNG slides drawn by Claude Code.

An Author sends the bot a Text and picks a Template with a button. A Worker runs Claude Code on the Text, and Claude
Code fills an HTML Template and renders 2 to 10 slides of 1080×1350 with Playwright. The bot sends the slides back as
one Telegram album and also publishes them on a web page with a download and a share link.

## How it works

```text
 Author ──Text──▶ Telegram ◀──long poll── carouselbot-service (Quarkus) ──▶ PostgreSQL
                                                │  ▲                        Authors, Messages,
                                 GET /tasks/next│  │POST /tasks/{id}/result  Tasks, Slides
                                                ▼  │
                                       carouselbot-worker (bash loop)
                                       1. screen the Text   (Claude Code, haiku)
                                       2. draw the slides   (Claude Code, sonnet + Playwright)
                                       3. title the Task    (Claude Code, haiku)
```

The service polls the Telegram Bot API on a virtual thread, charges the Balance and queues a Task. The Worker takes
the Task over an internal API, with the Text and the Template as a tar archive, and posts the slides back as
multipart PNG files. Each call to the internal API carries a shared token, `Authorization: Bearer $WORKER_TOKEN`. The
service checks the slides, stores them in PostgreSQL and sends the album.

## Engineering highlights

- **Prompt-extraction defence in four layers.** A keyword filter in the service refuses a Text that asks for the
  prompt before a Task exists. A cheap `haiku` run in the Worker reads the Text again in any language. The skill
  does not draw its own instructions. The service scrubs titles and failure reasons of file names and of word runs
  from the Template rules. See [the ADR](docs/adr/the-prompt-is-never-disclosed.md).
- **Safe Balance.** The charge is one conditional SQL update (`balance > 0`) in the same transaction as the new
  Task. A failure, a refusal or a bad result gives the unit back.
- **Strict result check.** The service reads the PNG header to check the size, and checks the count and the
  `NN-what.png` names. A Task that is still in work when the Worker asks again is failed as abandoned.
- **Cost tracking.** Each Task stores the USD cost, the tokens, the model and the duration of its Claude Code runs.
- **Bot texts are code.** Each message is a Java record that renders itself through a `switch` with no `default`,
  so a missing translation fails the build. Today the bot talks in Russian only.

## Stack

| Part     | Technology                                                                                           |
|----------|------------------------------------------------------------------------------------------------------|
| Service  | Java 25, Quarkus 3.36, Quarkus REST and REST Client, Hibernate ORM with Panache, Flyway, Qute, Lombok |
| Storage  | PostgreSQL: all state, the PNG slides included                                                       |
| Worker   | Playwright Docker image, Claude Code CLI, Node.js renderer, bash, `jq`                               |
| Tests    | JUnit with `@QuarkusTest`, REST Assured, Awaitility, WireMock for the Telegram Bot API               |
| Delivery | Maven multi-module, Docker images on ghcr.io, GitHub Actions for verify and build                   |

## Run and test

You need Java 25 and Docker. The tests start PostgreSQL with Quarkus Dev Services. To run the bot, make a dev bot with
@BotFather (never the production bot: its long poll would take the production updates), copy `env.local.example` to
`.env` and fill it in.

```bash
./mvnw verify -Dquarkus.container-image.build=false   # all tests, as in the Verify workflow
set -a && source .env && set +a
./mvnw -pl carouselbot-service quarkus:dev            # the service on http://localhost:8080
./mvnw package -DskipTests -pl :carouselbot-worker    # the Worker image
docker run --rm --network host --env-file .env ghcr.io/crionuke/carouselbot-worker:latest
```

## Docs

- [Specification](docs/spec.md): commands, Templates, Balance, Carousel page, API, configuration.
- [CONTEXT.md](CONTEXT.md): the domain language.
- [Architecture decision records](docs/adr/): why the design is as it is.
- [CLAUDE.md](CLAUDE.md) and `.claude/rules/`: the rules for coding agents in this repo.
