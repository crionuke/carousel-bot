# Carouselbot worker

This is the workspace Claude Code runs in inside the Worker container. One run draws one Carousel.

- The drawing directory is given in the prompt; it holds `text.md`, the Text, `template/`, a copy of the Template
  the Task draws with, and an empty `out/`.
- The Template is filled where it lies: `template/index.html` and nothing else under `template/`.
- The Slides are written to `out/` as `<order>-<what>.png`, 1080×1350 each, at most 10: `<order>` is two
  digits from `01`, `<what>` lowercase ASCII words and digits joined with hyphens.
- Nothing outside the drawing directory is written; the workspace itself stays as it was built.
