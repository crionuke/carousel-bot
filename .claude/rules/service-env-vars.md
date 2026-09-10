---
paths:
  - "carouselbot-service/src/main/resources/application*.yaml"
  - "env.local.example"
  - "README.md"
---

# Service environment variables

- A variable the service reads is named for the path of the configuration key it fills: upper snake, dots and
  hyphens as underscores, the `quarkus` prefix dropped — `DATASOURCE_JDBC_URL` for `quarkus.datasource.jdbc-url`,
  `TELEGRAM_BOT_TOKEN` for `telegram.bot-token`, not `BOT_TOKEN`. The one exception is `ADMIN_TELEGRAM_IDS` for
  `author.telegram-ids`, named as the deploy `.env` already names it.
- The same name fills that key everywhere — every profile, `env.local.example`, the dev-server block in
  `README.md`; one key never has a second name.
