---
paths:
  - "carouselbot-service/src/main/resources/templates/common/**"
  - "carouselbot-service/src/main/resources/templates/authors/**"
---

# Templates

A Template is an editorial design system, not a design for one Text: it holds whatever a Text brings — a
one-line heading or a three-line one, a body with or without a note, five Slides or ten — and every Slide of
every Carousel comes out of the same system.

## Structure

- `index.html` carries one `<template data-kind="…">` sample per kind of Slide. A Slide is a copy of its sample
  put in the body; the body is the only thing the Worker edits, the styles and the font are the Template's.
- `TEMPLATE.md` opens with front matter: `title:`, the name as the button shows it — no emoji, no icon — and
  `order:`, the Template's place among the buttons of its group.
- The Text goes into the elements carrying `data-slot` and nowhere else. A slot the Text has nothing for is
  removed with its element, and the composition holds without it: the rest stays where it was.
- A limit is in lines as the Slide renders them and lives in `TEMPLATE.md` next to whether the slot is required.
  The Worker cuts wording to fit, never the font size, so a limit is set where the type fits the grid.
- `.count` carries `<order>/<total>` on every Slide, in the same place whatever the total.
- The styles know nothing of the Text: no topic, language or wording is baked into them.
- `common/dark` is `common/light` with its palette tokens swapped; a diff between the two files is those tokens
  alone.

## The system

- **One grid.** A safe area, a band above and a band below, the content between them on one set of spacing
  tokens that every kind of Slide shares.
- **Hierarchy.** The main text is the one focus of the Slide; brand, metadata, note and decor yield to it in
  size, weight and contrast whatever the length of the text.
- **One accent per Slide.** A neutral paper, a near-black ink, one secondary grey and one accent — a saturated
  colour or the ink itself — with its tints derived by `color-mix`, so a theme is a set of tokens and the tints
  follow. `<em>` paints in the accent and is the one highlight.
- **Editorial composition.** Content flush left, air above it or below it by kind. The free space is composed,
  not left over: a low-contrast background shape gives it weight where the Template has one, the bands and the
  measure where it has none.
- **A photographic ground is scrimmed, not decorated.** Where a Template stands its type on a picture, the
  picture is a file of the Template and which Slide gets which follows from the Slide's place in the Carousel,
  never from the Text; a scrim mixed from the paper takes it down to the contrast the kind's text needs, and the
  picture is that Slide's one decorative object.
- **Secondary UI as objects.** The brand, the metadata and the count are objects of the Template, not runs of
  text: each small, in a fixed place on every kind. What the object is — a pill, a label behind a rule, a dot, a
  boxed line — is the Template's own.
- **Soft depth on secondary UI alone,** where a Template uses depth at all: a gradient on a button, a halo on a
  figure. Type stays flat.
- **Restraint.** One decorative object at most, one highlight, one accent: a Slide reads at a glance in a feed.
- **Stress-render before merging.** Every kind at its limits, with every optional slot removed, and with a word
  too long to fit the measure, through the Worker's `render.mjs`, in every theme the Template ships.
