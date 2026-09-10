---
paths:
  - "README.md"
  - "carouselbot-service/src/main/java/**/*Resource.java"
  - "carouselbot-service/src/main/resources/application.yaml"
  - "carouselbot-worker/src/main/docker/Dockerfile"
  - "carouselbot-worker/src/main/docker/poll.sh"
  - "env.local.example"
---

# Root README

- The API table in `README.md` carries exactly one row per endpoint declared in the `*Resource` classes of
  `carouselbot-service`: a new `@GET`/`@POST`/`@PUT`/`@DELETE` method lands with its row, a removed one takes its
  row away.
- The service configuration table in `README.md` mirrors the properties of
  `carouselbot-service/src/main/resources/application.yaml`: same properties, same defaults.
- The Worker variables table in `README.md` carries every variable `poll.sh` reads and every `ENV` of the Worker's
  `Dockerfile`, with the same defaults.
- The dev-server block in `README.md` names every variable of both tables that the server must set.
