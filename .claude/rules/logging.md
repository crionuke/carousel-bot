---
paths:
  - "carouselbot-service/src/main/java/**/*.java"
  - "carouselbot-service/src/main/resources/application.yaml"
---

# Logging

- Every significant action — an incoming Telegram update (also an ignored one), a Text received, a Task handed
  out, a Carousel or a Failure taken back, an album sent — logs one `info` line; a rejected request (4xx) and a
  Failure log `warn`.
- Polling stays silent while nothing happens: an empty `getUpdates` and a `GET /tasks/next` with no Task log
  nothing; a polling failure logs `error` once and `info` on recovery, not every retry.
- An Author is named by nothing in the message; the telegram id lives in MDC only.
- Every unit of work — an HTTP request, one Telegram update — runs under MDC `traceId` and `telegramId` (empty
  when unknown), set through `Trace`/`TraceFilter`; the console format is
  `%d{yyyy-MM-dd HH:mm:ss} %-5p [%X{traceId}] [%X{telegramId}] [%c{2.}] (%t) %s%e%n`.
- `quarkus.http.access-log` stays off.
