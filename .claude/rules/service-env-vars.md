---
paths:
  - "carouselbot-service/src/main/resources/application*.yaml"
  - "env.local.example"
  - "docs/spec.md"
---

# Service environment variables

- A variable the service reads is named for the path of the configuration key it fills: upper snake, dots and
  hyphens as underscores, the `quarkus` prefix dropped — `DATASOURCE_JDBC_URL` for `quarkus.datasource.jdbc-url`,
  `TELEGRAM_BOT_TOKEN` for `telegram.bot-token`, `ADMIN_TELEGRAM_IDS` for `admin.telegram-ids`, not `BOT_TOKEN`.
- The same name fills that key everywhere — every profile, `env.local.example`, the dev-server block in
  `docs/spec.md`; one key never has a second name.
