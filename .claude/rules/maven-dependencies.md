---
paths:
  - "**/pom.xml"
---

# Maven dependencies

- The Telegram Bot API is called through the Quarkus REST Client with the project's own DTOs; no Telegram SDK is
  declared: `quarkus-rest-client-jackson`, not `org.telegram:telegrambots-*` or `com.github.pengrad:java-telegram-bot-api`.
- `carouselbot-worker` declares no Java dependencies: its `pom.xml` exists to build the image with the rest.
