---
paths:
  - "carouselbot-worker/src/main/docker/*.sh"
  - "carouselbot-worker/src/main/docker/Dockerfile"
---

# Worker scripts

- Every `*.sh` starts with `#!/usr/bin/env bash` and `set -euo pipefail`; curl calls to the service pass
  `--fail-with-body`; scripts do not use `jq` — what they need of a JSON body they take with `sed`.
- A Task is done when `out/` holds at least one PNG after Claude Code returns, whatever its exit code; otherwise it
  is failed with the tail of Claude Code's stderr as the reason. The script never reads Claude Code's own output.
- The script stays silent while `GET /tasks/next` answers 204; a Task logs one line when taken and one when
  answered.
- Claude Code runs as the `worker` user, never root — `--dangerously-skip-permissions` is refused otherwise — and
  is pinned by version in the `Dockerfile`, as is the Playwright base image.
- The Task directory is removed after the answer, on success and on Failure alike.
