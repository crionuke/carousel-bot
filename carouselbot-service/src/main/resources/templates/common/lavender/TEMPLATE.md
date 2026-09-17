---
title: Лаванда
order: 4
---

# Lavender

A lavender kit: white paper, near-black ink, one pastel accent that paints a highlight, a counter or a whole
ground. One face in two registers — Nunito at its heaviest carries the headline, the quoted line and the button,
the plain weight everything that is read — and every object of the Template is round: the bubbles, the counters,
the plate under a note, the button. The headline is the one loud thing on a Slide and the only thing set in
capitals: the running text is about half its size, the meta line smaller still.

## Kinds

| Kind    | What it holds                                            | Where it stands                                  |
|---------|----------------------------------------------------------|--------------------------------------------------|
| `title` | What the Carousel is about                               | First, always                                    |
| `text`  | One thought and the paragraph that unfolds it            | The body of the Carousel, most Slides            |
| `list`  | A heading and the items the Text itself enumerates       | Where the Text lists; at most one in three       |
| `quote` | A line the Carousel is made for, spoken out of a bubble  | The rhythm: one in every three or four Slides, never two in a row, never first or last |
| `call`  | What to do next                                          | Last, always                                     |

## Slots

The Text goes into the elements carrying `data-slot`, and nowhere else. A limit is in lines as the Slide renders
them: a slot over its limit is cut in wording, never in font size. An optional slot the Text has nothing for is
removed with its element.

Every kind

| Slot    | Required | Limit  | What goes here                                                          |
|---------|----------|--------|-------------------------------------------------------------------------|
| `brand` | no       | 1 line | Whose Carousel it is: the channel, the project or the name the Text signs |
| `label` | no       | 1 line | The rubric, the series or a caption, next to the brand                  |

Both stand in the meta line above the content, in small capitals, and share it with the count: together they are
held to that one line, so a long brand leaves no room for a label.

`title`

| Slot      | Required | Limit   | What goes here                                   |
|-----------|----------|---------|--------------------------------------------------|
| `heading` | yes      | 4 lines | The title of the Carousel; it is set in capitals, which run about eight to a line |
| `lede`    | no       | 3 lines | What is inside and why it is worth the swipe; it is what the bubble holds |

`text`

| Slot      | Required | Limit   | What goes here                                   |
|-----------|----------|---------|--------------------------------------------------|
| `heading` | no       | 2 lines | The thought of the Slide                         |
| `body`    | yes      | 7 lines | The paragraph that unfolds it; alone on the Slide it is set larger |
| `note`    | no       | 2 lines | An aside on the plate in the band below: an example, a caveat, a source |

`list`

| Slot      | Required | Limit                        | What goes here                          |
|-----------|----------|------------------------------|-----------------------------------------|
| `heading` | yes      | 2 lines                      | What the items have in common           |
| `items`   | yes      | 3–5 `<li>`, 6 lines in all   | The items, one `<li>` each: an `<ol>` counted 1, 2, 3 where the Text counts or orders them, a `<ul>` ticked where it only enumerates |
| `note`    | no       | 2 lines                      | An aside under the list                 |

`quote`

| Slot     | Required | Limit   | What goes here                                    |
|----------|----------|---------|---------------------------------------------------|
| `line`   | yes      | 4 lines | The line itself, written out rather than set in capitals |
| `source` | no       | 1 line  | Whose line it is, only where the Text names them; the dash before it is the Template's |

`call`

| Slot      | Required | Limit   | What goes here                                   |
|-----------|----------|---------|--------------------------------------------------|
| `heading` | yes      | 2 lines | The one action the Carousel calls to             |
| `line`    | no       | 3 lines | What that action gives                           |
| `cta`     | no       | 2 lines | The action as one line in the pill button, in the band below, in the Text's words |
| `note`    | no       | 2 lines | An aside under the button: a condition, a date, a price |

## Rules

- Every Slide is a copy of the `<template data-kind="…">` sample of its kind, put in the body in order; the
  samples themselves stay where they are.
- `data-name` is `<order>-<what>`: two digits from `01`, then lowercase ASCII words and digits joined with
  hyphens naming what the Slide shows.
- `.count` carries `<order>/<total>`, two digits each, and is filled on every Slide.
- The grounds are the Template's: a `title` and a `quote` stand on the accent, every other kind on the paper.
- The round objects are the Template's too — the bubble around a `lede` and around a `quote`, the mark in the
  band of a `title`, the counter before a list item, the plate under a `note`, the pill of a `cta`, the dots of
  a `quote`. Each holds whatever the Text brings, and none is added, removed or set at another angle.
- One thought per Slide: a thought that does not fit the Slide is two Slides, never a smaller font.
- `<em>` is the highlight, at most once per Slide, in `heading`, `lede`, `body`, `items` and `line`; the rest of
  the text carries no markup.
- The `quote` Slide is the beat of the run: place one after every three or four other Slides, on a line worth the
  flip of the ground, never two in a row and never as the first or the last Slide.
- In Russian text a preposition or conjunction of one or two letters is followed by `&nbsp;`.
- Nothing but the body is edited: the styles, the font and its licence are the Template's.
