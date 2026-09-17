---
name: preview-templates
description: Shows every Template in a browser — a live copy where each one draws a sample of every kind of Slide, with its own fonts and pictures, and a page listing them all.
---

# Preview templates

Invoked as `/preview-templates`.

A Template's `index.html` opens as an empty page, and that is no fault of its own: its samples sit inside
`<template data-kind="…">`, and a browser draws nothing that a `<template>` holds — the Worker is what clones a
sample into the body. The preview is a copy of the templates directory, written outside the repository, carrying a
`preview.html` beside every `index.html`: the same file, the Template's own styles, fonts and pictures beside it,
plus one insert that clones every sample into the body. `ALL-TEMPLATES.html` at the top of the copy lists what was
found, each Template's first sample shown in place, scaled down.

Nothing is drawn as a PNG here and nothing is judged. A Template still goes through the Worker's `render.mjs`
before it is merged, as `.claude/rules/templates.md` has it: this is for the eye, not the stress render.

## Steps

1. Build the copy from the repository root:

   ```bash
   python3 .claude/skills/preview-templates/scripts/build_preview.py
   ```

   It prints how many Templates it took, the directory of the copy and the path of `ALL-TEMPLATES.html`. Keep the
   directory — the next step needs it. `--root <dir>` reads another templates directory, `--out <dir>` writes
   somewhere of your choosing; without them it reads the service's own Templates and writes a fresh temporary
   directory. Every Template of `common/` and of every `authors/<telegram id>/` is taken as it is found, so a
   Template added since is in the copy without a word here.

2. Serve it with the `local-preview` skill, naming the contents rather than the directory — `start <dir>` alone
   would nest everything one level down and leave the listing without the index page:

   ```bash
   python3 ~/.claude/skills/local-preview/scripts/local_preview.py start "<dir>/ALL-TEMPLATES.html" "<dir>/common" "<dir>/authors"
   ```

   A templates directory with no author Templates has no `authors/`; leave that path out. Where the skill is not
   there at all, serve the copy plainly — `python3 -m http.server --directory "<dir>" --bind 0.0.0.0` — and say
   that this preview carries no token and stops with the process.

3. Answer with the full URL of `ALL-TEMPLATES.html`, token and all, and with the URL of the root beside it: that
   is where `local-preview` puts its **Stop preview** button. Say what the pages are — the first sample of every
   Template on the index, every kind of Slide at 1080×1350 behind «все слайды», the rules behind «правила».

4. Stop it when asked: `local_preview.py stop <id>`, or `stop all`, which also deletes what was served. The copy
   under `--out` is the preview's alone; nothing of it belongs in the repository.
