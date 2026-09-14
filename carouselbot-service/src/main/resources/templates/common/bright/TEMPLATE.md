---
title: 🔥 Яркий
order: 3
---

# Bright

Black type on acid yellow inside a black frame, hot pink for the one object, Unbounded: a poster in a feed, on one
grid — the brand line above, the count below, the content flush left between them. Unbounded is wide: a line of
the title holds about thirteen characters, and a word longer than that is hyphenated, so a title is short words.

## Kinds

| Kind    | What it holds                                            | Where it stands                                  |
|---------|----------------------------------------------------------|--------------------------------------------------|
| `title` | What the Carousel is about                               | First, always                                    |
| `text`  | One thought and the paragraph that unfolds it            | The body of the Carousel, most Slides            |
| `list`  | A heading and the items the Text itself enumerates       | Where the Text lists; at most one in three       |
| `quote` | The one line the Carousel is made for, painted in accent | Once, at the turn of the Text; never two in a row |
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
| `kicker`  | no       | 1 line  | The topic or the rubric, a few words             |
| `heading` | yes      | 3 lines | The title of the Carousel                        |
| `lede`    | no       | 2 lines | What is inside and why it is worth the swipe     |

`text`

| Slot      | Required | Limit   | What goes here                                   |
|-----------|----------|---------|--------------------------------------------------|
| `heading` | no       | 2 lines | The thought of the Slide                         |
| `body`    | yes      | 6 lines | The paragraph that unfolds it                    |
| `note`    | no       | 2 lines | An aside under it: an example, a caveat, a source |

`list`

| Slot      | Required | Limit                        | What goes here                          |
|-----------|----------|------------------------------|-----------------------------------------|
| `heading` | yes      | 2 lines                      | What the items have in common           |
| `items`   | yes      | 3–5 `<li>`, 8 lines in all   | The items, one `<li>` each              |
| `note`    | no       | 2 lines                      | An aside under the list                 |

`quote`

| Slot     | Required | Limit   | What goes here                                    |
|----------|----------|---------|---------------------------------------------------|
| `line`   | yes      | 4 lines | The line itself                                   |
| `source` | no       | 1 line  | Whose line it is, only where the Text names them  |

`call`

| Slot      | Required | Limit   | What goes here                                   |
|-----------|----------|---------|--------------------------------------------------|
| `heading` | yes      | 2 lines | The one action the Carousel calls to             |
| `line`    | no       | 3 lines | What that action gives                           |
| `note`    | no       | 2 lines | An aside under it: a condition, a date, a price  |
| `cta`     | no       | 1 line  | The action as a button label, the Text's words   |

## Rules

- Every Slide is a copy of the `<template data-kind="…">` sample of its kind, put in the body in order; the
  samples themselves stay where they are.
- `data-name` is `<order>-<what>`: two digits from `01`, then lowercase ASCII words and digits joined with
  hyphens naming what the Slide shows.
- `.count` carries `<order>/<total>` and is filled on every Slide.
- One thought per Slide: a thought that does not fit the frame is two Slides, never a smaller font.
- `<em>` paints the words a Slide is built around as a black block with yellow type, at most once per Slide, in
  `lede`, `body`, `items` and `line`; the rest of the text carries no markup. On the `quote` Slide the block
  gives way to pink type.
- In Russian text a preposition or conjunction of one or two letters is followed by `&nbsp;`.
- Nothing but the body is edited: the styles, the font and its licence are the Template's.
