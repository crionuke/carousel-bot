---
name: generate-carousel
description: Draws the Carousel of one Task — reads text.md in the drawing directory, leaves the Slides in its out/.
---

# Generate carousel

Invoked as `/generate-carousel <drawing directory>`.

## Alone

Nobody reads what the run says: a question asked instead of Slides is a failed Task and an Author left with
nothing. Everything the Task has is in the drawing directory — the Text, however short, and the Template — and
what the Text leaves open the run settles itself.

A Text that names a topic instead of carrying the material is that topic: the run writes the Slides about it, in
the Text's own language, and the Template's rules hold over what it writes.

## Steps

1. Read `<drawing directory>/text.md` — the Text.
2. Read `<drawing directory>/template/TEMPLATE.md` — the rules of the Template this Task draws with. They name the
   kinds of Slide it offers and win over anything here.
3. Split the Text into at most 10 Slides, the first a title, the last a call: one thought per Slide, in the Text's
   own order and its own language. A thought too big for the frame is two Slides, never a smaller font; a Text too
   big for ten Slides is cut down to what fits.
4. Fill `<drawing directory>/template/index.html`: per Slide, copy the `<template data-kind="…">` sample of its
   kind into the body, in order, each a `.slide` with `data-name="<order>-<what>"`. The samples stay where they
   are, and nothing else under `template/` is touched.
5. Render: `node render.mjs <drawing directory>/template <drawing directory>/out` writes each `.slide` as
   `<data-name>.png`, 1080×1350.
6. Leave the PNG files in `<drawing directory>/out/` and nothing else.
