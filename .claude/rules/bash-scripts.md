---
paths:
  - "*.sh"
  - "carouselbot-worker/src/main/docker/*.sh"
  - "carouselbot-worker/src/main/docker/Dockerfile"
---

# Bash scripts

- Every `*.sh` starts with `#!/usr/bin/env bash` and `set -euo pipefail`; curl calls to the service pass
  `--fail-with-body`; a JSON body is read and written with `jq`, never picked apart or escaped by hand. `jq` is
  installed in the Worker's image and is the developer's own to have for the root scripts.
- The root `task_*.sh` scripts call the Task API by hand: they read `SERVICE_URL` from the environment, source
  nothing and print the response with its status code.
- `bot_setup.sh` is the only home of what Telegram shows about the bot — the name, the description, the short
  description and the command list — each in English without a `language_code` and in Russian under `ru`, and
  none of them a copy of a reply text the service sends; the profile photo goes up with them, from `icon.png`
  beside the script.
- The Worker's `poll.sh` reads the Text from `GET /tasks/{id}/text`, never out of the JSON of `GET /tasks/next`.
- Before the drawing, `text.md` goes through a cheap Claude Code run fixed to `haiku` that answers one word. A
  Task whose answer is exactly the refusal word is answered to `POST /tasks/{id}/refusal`, carrying what that run
  spent and no prose, and is never drawn — before the Template is fetched, so it pulls no tar it will not open.
  Any other answer, a run that fails and a log that cannot be read are drawn as usual. The answer itself is sent
  nowhere and logged nowhere: the reason a refused Task carries is the service's own.
- A Task is done when `out/` holds at least one PNG after Claude Code returns, whatever its exit code; otherwise it
  is failed with the tail of Claude Code's stderr as the reason, sent to the service and logged nowhere — the
  service scrubs it, the untouched tail stays in `stderr.log`. What the drawing said is read for the figures
  alone, never to judge the outcome.
- A Task's title is the `result` of a second, cheap Claude Code run over `text.md`, sent with the result; a run
  that fails or answers nothing sends no title — a Task never fails over one.
- The drawing writes `--output-format stream-json` into `claude.jsonl`, its `result` event kept beside it as
  `claude.json`; the screening run writes `--output-format json` into `extraction.json` and the titling run into
  `title.json`. The figures of all three are summed into the cost, the tokens and the duration the answer carries
  — a Failure and a refusal as well as a result, the drawing counted first so the model named is the drawing's.
  A session log holding no `total_cost_usd` is left out of the sum; a Task whose runs yield no figures sends none and is
  answered all the same.
- The script stays silent while `GET /tasks/next` answers 204; a Task logs one line when taken and one when
  answered. Between the two the drawing traces itself off its stream — what the model thought, what it said,
  every tool it called with its input cut short — while `claude.jsonl` keeps the stream whole.
- An answer is sent once: the service's rejection of a result or a Failure is logged with its body and never
  retried — the service has already failed the Task or does not know it.
- Claude Code runs as the `worker` user, never root — `--dangerously-skip-permissions` is refused otherwise — and
  is pinned by version in the `Dockerfile`, as is the Playwright base image.
- Nothing is removed after the answer: the Task directory stays, on success and on Failure alike.
