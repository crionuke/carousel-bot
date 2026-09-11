---
name: generate-carousel
description: Draws the Carousel of one Task — reads text.md in the drawing directory, leaves the Slides in its out/.
---

# Generate carousel

Invoked as `/generate-carousel <drawing directory>`.

## Steps

1. Read `<drawing directory>/text.md` — the Text.
2. TODO: split the Text into at most 10 Slides, the first a title, the last a call.
3. TODO: fill `carousel.html` — one `.slide` with `data-name="<order>-<what>"` per Slide.
4. Render: `node render.mjs <drawing directory>/out` writes each `.slide` as `<data-name>.png`, 1080×1350.
5. Leave the PNG files in `<drawing directory>/out/` and nothing else.
