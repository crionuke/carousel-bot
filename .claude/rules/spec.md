---
paths:
  - "docs/spec.md"
  - "README.md"
  - "carouselbot-service/src/main/java/**/*Resource.java"
  - "carouselbot-service/src/main/resources/application.yaml"
  - "carouselbot-worker/src/main/docker/Dockerfile"
  - "carouselbot-worker/src/main/docker/poll.sh"
  - "env.local.example"
---

# Specification

- The API table in `docs/spec.md` carries exactly one row per endpoint declared in the `*Resource` classes of
  `carouselbot-service`: a new `@GET`/`@POST`/`@PUT`/`@DELETE` method lands with its row, a removed one takes its
  row away.
- The service configuration table in `docs/spec.md` mirrors the properties of
  `carouselbot-service/src/main/resources/application.yaml`: same properties, same defaults.
- The Worker variables table in `docs/spec.md` carries every variable `poll.sh` reads and every `ENV` of the Worker's
  `Dockerfile`, with the same defaults.
- The dev-server block in `docs/spec.md` names every variable of both tables that the server must set.
- `README.md` is a one-page overview. Its endpoint names and run commands match `docs/spec.md`.
