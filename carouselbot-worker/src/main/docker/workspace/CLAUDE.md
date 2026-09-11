# Carouselbot worker

This is the workspace Claude Code runs in inside the Worker container. One run draws one Carousel.

- The drawing directory is given in the prompt; it holds `text.md`, the Text, and an empty `out/`.
- The Slides are written to `out/` as `<order>-<what>.png`, 1080×1350 each, at most 10.
- Nothing outside the drawing directory is written; the workspace itself stays as it was built.
