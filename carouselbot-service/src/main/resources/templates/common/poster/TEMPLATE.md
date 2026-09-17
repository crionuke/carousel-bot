---
title: Плакат
order: 2
---

# Poster

A street poster in a feed: black condensed capitals as large as the frame allows, a vermilion ground under the
first Slide and the last, bone paper between them and one Slide flipped to near-black for the quote. Two faces —
Alumni Sans, a narrow grotesque, shouts every headline in capitals; Rubik is read under it. The accent is the
poster's own colour: it floods a ground, paints the square before a list item, the rule over a note and the beat
under a quote, and where it is already the ground the ink takes its place.

## Kinds

| Kind    | What it holds                                            | Where it stands                                  |
|---------|----------------------------------------------------------|--------------------------------------------------|
| `title` | What the Carousel is about                               | First, always                                    |
| `text`  | One thought and the paragraph that unfolds it            | The body of the Carousel, most Slides            |
| `list`  | A heading and the items the Text itself enumerates       | Where the Text lists; at most one in three       |
| `quote` | A line the Carousel is made for, alone on the ink        | The rhythm: one in every three or four Slides, never two in a row, never first or last |
| `call`  | What to do next                                          | Last, always                                     |

## Slots

The Text goes into the elements carrying `data-slot`, and nowhere else. A limit is in lines as the Slide renders
them: a slot over its limit is cut in wording, never in font size. An optional slot the Text has nothing for is
removed with its element.

Every kind

| Slot    | Required | Limit  | What goes here                                                          |
|---------|----------|--------|-------------------------------------------------------------------------|
| `brand` | no       | 1 line | Whose Carousel it is: the channel, the project or the name the Text signs |
| `label` | no       | 1 line | The rubric, the series or a caption, after the brand                    |

Both stand in the meta line over the content, in small capitals, and share it with the count: together they are
held to that one line, so a long brand leaves no room for a label.

`title`

| Slot      | Required | Limit   | What goes here                                   |
|-----------|----------|---------|--------------------------------------------------|
| `heading` | yes      | 3 lines | The title of the Carousel; the largest type the Template sets, about eleven characters to a line, and four lines where it stands alone |
| `lede`    | no       | 3 lines | What is inside and why it is worth the swipe     |

`text`

| Slot      | Required | Limit   | What goes here                                   |
|-----------|----------|---------|--------------------------------------------------|
| `heading` | no       | 2 lines | The thought of the Slide                         |
| `body`    | yes      | 8 lines | The paragraph that unfolds it; alone on the Slide it is set larger |
| `note`    | no       | 2 lines | An aside over a rule in the band below: an example, a caveat, a source |

`list`

| Slot      | Required | Limit                        | What goes here                          |
|-----------|----------|------------------------------|-----------------------------------------|
| `heading` | yes      | 2 lines                      | What the items have in common           |
| `items`   | yes      | 3–5 `<li>`, 6 lines in all   | The items, one `<li>` each: an `<ol>` counted 1, 2, 3 where the Text counts or orders them, a `<ul>` barred where it only enumerates |
| `note`    | no       | 2 lines                      | An aside under the list                 |

`quote`

| Slot     | Required | Limit   | What goes here                                    |
|----------|----------|---------|---------------------------------------------------|
| `line`   | yes      | 4 lines | The line itself, in capitals like every headline  |
| `source` | no       | 1 line  | Whose line it is, only where the Text names them; the dash before it is the Template's |

`call`

| Slot      | Required | Limit   | What goes here                                   |
|-----------|----------|---------|--------------------------------------------------|
| `heading` | yes      | 2 lines | The one action the Carousel calls to             |
| `line`    | no       | 3 lines | What that action gives                           |
| `cta`     | no       | 2 lines | The action as one line on the button in the band below, in the Text's words |
| `note`    | no       | 2 lines | An aside under the button: a condition, a date, a price |

## Rules

- Every Slide is a copy of the `<template data-kind="…">` sample of its kind, put in the body in order; the
  samples themselves stay where they are.
- `data-name` is `<order>-<what>`: two digits from `01`, then lowercase ASCII words and digits joined with
  hyphens naming what the Slide shows.
- `.count` carries `<order>/<total>`, two digits each, and is filled on every Slide.
- The objects of the Slide are the Template's — the plate of a `title`, the rule over a `note`, the squares of a
  list, the beat under a `quote`, the button of a `cta`. Each holds whatever the Text brings, and none is added
  or removed.
- One thought per Slide: a thought that does not fit the frame is two Slides, never a smaller font.
- `<em>` is the highlight, at most once per Slide, in `heading`, `lede`, `body`, `items` and `line`; the rest of
  the text carries no markup. A headline at this size takes one short word, not a phrase.
- The `quote` Slide is the beat of the run: place one after every three or four other Slides, on a line worth
  the flip of the ground, never two in a row and never as the first or the last Slide.
- In Russian text a preposition or conjunction of one or two letters is followed by `&nbsp;`.
- Nothing but the body is edited: the styles, the fonts and their licence are the Template's.
