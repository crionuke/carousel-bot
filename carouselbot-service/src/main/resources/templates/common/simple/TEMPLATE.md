---
title: Простой
order: 1
---

# Simple

A plain sheet: near-black type on warm grey card, a hairline under the meta line of every Slide and one earth-red
accent that floods the quote and fills the button. Golos Text at one scale throughout — the headline is quiet and
the running text over half its size, so a Slide reads as a written note and not as a poster. The content stands
flush left at the top of the frame and the air of the Slide falls under it, over the mark of the Template: a small
square in the accent.

## Kinds

| Kind    | What it holds                                            | Where it stands                                  |
|---------|----------------------------------------------------------|--------------------------------------------------|
| `title` | What the Carousel is about                               | First, always                                    |
| `text`  | One thought and the paragraph that unfolds it            | The body of the Carousel, most Slides            |
| `list`  | A heading and the items the Text itself enumerates       | Where the Text lists; at most one in three       |
| `quote` | A line the Carousel is made for, on the accent           | The rhythm: one in every three or four Slides, never two in a row, never first or last |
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

Both stand in the meta line over the hairline, in small capitals, and share it with the count: together they are
held to that one line.

`title`

| Slot      | Required | Limit   | What goes here                                   |
|-----------|----------|---------|--------------------------------------------------|
| `heading` | yes      | 4 lines | The title of the Carousel, about fourteen characters to a line |
| `lede`    | no       | 3 lines | What is inside and why it is worth the swipe     |

`text`

| Slot      | Required | Limit    | What goes here                                  |
|-----------|----------|----------|-------------------------------------------------|
| `heading` | no       | 2 lines  | The thought of the Slide                        |
| `body`    | yes      | 10 lines | The paragraph that unfolds it; alone on the Slide it is set a shade larger |
| `note`    | no       | 2 lines  | An aside in the band below, over a rule: an example, a caveat, a source |

`list`

| Slot      | Required | Limit                         | What goes here                         |
|-----------|----------|-------------------------------|----------------------------------------|
| `heading` | yes      | 2 lines                       | What the items have in common          |
| `items`   | yes      | 3–5 `<li>`, 10 lines in all   | The items, one `<li>` each: an `<ol>` numbered 01, 02, 03 where the Text counts or orders them, a `<ul>` squared where it only enumerates |
| `note`    | no       | 2 lines                       | An aside under the list                |

`quote`

| Slot     | Required | Limit   | What goes here                                    |
|----------|----------|---------|---------------------------------------------------|
| `line`   | yes      | 6 lines | The line itself, centred in the accent            |
| `source` | no       | 1 line  | Whose line it is, only where the Text names them; the dash before it is the Template's |

`call`

| Slot      | Required | Limit   | What goes here                                   |
|-----------|----------|---------|--------------------------------------------------|
| `heading` | yes      | 3 lines | The one action the Carousel calls to             |
| `line`    | no       | 3 lines | What that action gives                           |
| `cta`     | no       | 2 lines | The action as one line on the accent block in the band below, in the Text's words |
| `note`    | no       | 2 lines | An aside under the block: a condition, a date, a price |

## Rules

- Every Slide is a copy of the `<template data-kind="…">` sample of its kind, put in the body in order; the
  samples themselves stay where they are.
- `data-name` is `<order>-<what>`: two digits from `01`, then lowercase ASCII words and digits joined with
  hyphens naming what the Slide shows.
- `.count` carries `<order>/<total>`, two digits each, and is filled on every Slide.
- The objects of the Slide are the Template's: the hairline under the meta line, the mark of a `title` and a
  `quote`, the rule over a `note`, the block of a `cta`. Each holds whatever the Text brings, and none is added
  or removed.
- The type is one scale on every Slide and never grows to fill the frame — a short heading is a short heading and
  the air under it is the composition. A `body` standing alone is the one exception, set a shade larger.
- One thought per Slide: a thought that does not fit the frame is two Slides, never a smaller font.
- `<em>` paints the words a Slide is built around, at most once per Slide, in `lede`, `body`, `items` and `line`;
  the rest of the text carries no markup.
- The `quote` Slide is the beat of the run: place one after every three or four other Slides, on a line worth the
  flood of the accent, never two in a row and never as the first or the last Slide.
- In Russian text a preposition or conjunction of one or two letters is followed by `&nbsp;`.
- Nothing but the body is edited: the styles, the font and its licence are the Template's.
