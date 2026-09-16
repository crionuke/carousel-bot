---
title: Иллюстрация
order: 12
---

# Illustration

A drawn kit: a hand in Caveat over Nunito on warm paper, and on every Slide but the list a line drawing of its
kind — the one decorative object, drawn in the ink with the accent, its tint and one warm tone. Four accents —
yellow, blue, coral, green — are taken by the Slide's place in the body, so a run of Slides of one kind still
changes colour and the Worker sets none. One grid: the brand and the count above, the label under a hairline
below, the content flush left and centred between them. The drawing is what gives way when the Text is long —
the type keeps its size — so the limits here are shorter than a Template without one.

## Kinds

| Kind    | What it holds                                            | Where it stands                                  |
|---------|----------------------------------------------------------|--------------------------------------------------|
| `title` | What the Carousel is about                               | First, always                                    |
| `text`  | One thought and the paragraph that unfolds it            | The body of the Carousel, most Slides            |
| `list`  | A heading and the items the Text itself enumerates       | Where the Text lists; at most one in three       |
| `quote` | A line the Carousel is made for, on a ground of the accent | The rhythm: one in every three or four Slides, never two in a row, never first or last |
| `call`  | What to do next                                          | Last, always                                     |

## Slots

The Text goes into the elements carrying `data-slot`, and nowhere else. A limit is in lines as the Slide renders
them: a slot over its limit is cut in wording, never in font size. An optional slot the Text has nothing for is
removed with its element.

Every kind

| Slot    | Required | Limit  | What goes here                                                          |
|---------|----------|--------|-------------------------------------------------------------------------|
| `brand` | no       | 1 line | Whose Carousel it is: the channel, the project or the name the Text signs |
| `label` | no       | 1 line | The rubric, the series or a caption, in the footer                      |

`title`

| Slot      | Required | Limit   | What goes here                                   |
|-----------|----------|---------|--------------------------------------------------|
| `heading` | yes      | 3 lines | The title of the Carousel; the hand is wide, so a line holds about fifteen characters, and without a `lede` it is set larger still — a title alone is a few words |
| `lede`    | no       | 3 lines | What is inside and why it is worth the swipe     |

`text`

| Slot      | Required | Limit   | What goes here                                   |
|-----------|----------|---------|--------------------------------------------------|
| `heading` | no       | 2 lines | The thought of the Slide                         |
| `body`    | yes      | 5 lines | The paragraph that unfolds it; alone on the Slide it is set larger and holds eight |
| `note`    | no       | 2 lines | An aside under it: an example, a caveat, a source |

`list`

| Slot      | Required | Limit                        | What goes here                          |
|-----------|----------|------------------------------|-----------------------------------------|
| `heading` | yes      | 2 lines                      | What the items have in common           |
| `items`   | yes      | 3–5 `<li>`, 6 lines in all   | The items, one `<li>` each: a `<ul>` with a disc of the accent before each, or an `<ol>` numbered in the hand inside that disc where the Text counts or orders them |
| `note`    | no       | 2 lines                      | An aside under the list                 |

`quote`

| Slot     | Required | Limit   | What goes here                                    |
|----------|----------|---------|---------------------------------------------------|
| `line`   | yes      | 4 lines | The line itself; alone on the Slide it is set larger |
| `source` | no       | 1 line  | Whose line it is, only where the Text names them  |

`call`

| Slot      | Required | Limit   | What goes here                                   |
|-----------|----------|---------|--------------------------------------------------|
| `heading` | yes      | 2 lines | The one action the Carousel calls to             |
| `line`    | no       | 3 lines | What that action gives                           |
| `note`    | no       | 2 lines | An aside under it: a condition, a date, a price  |
| `cta`     | no       | 1 line  | The action as one line in the pill, in the Text's words |

## Rules

- Every Slide is a copy of the `<template data-kind="…">` sample of its kind, put in the body in order; the
  samples themselves stay where they are.
- `data-name` is `<order>-<what>`: two digits from `01`, then lowercase ASCII words and digits joined with
  hyphens naming what the Slide shows.
- `.count` carries `<order>/<total>` and is filled on every Slide.
- One thought per Slide: a thought that does not fit the frame is two Slides, never a smaller font.
- The drawings are the Template's: a kind's `.figure` is left as it stands, never moved, recoloured or swapped
  between kinds, and no Slide is given a second one.
- `<em>` runs the words a Slide is built around through with the accent — the paper on the `quote` ground — at
  most once per Slide, in `heading`, `lede`, `body`, `items` and `line`; the rest of the text carries no markup.
  In the hand — the `title`, the `line` — a word or two of it is the whole effect, never the whole line.
- In Russian text a preposition or conjunction of one or two letters is followed by `&nbsp;`.
- Nothing but the body is edited: the styles, the fonts and their licence are the Template's.
