---
title: Книга
order: 10
---

# Emerald

A book on a shelf: bone Playfair Display on emerald cloth, one hairline of gold ruling every Slide like the edge
of a board. The brand and the count stand in gold capitals above, the label lies behind a gold rule below, and on
the cover that rule ends in a circled arrow. The cover carries the Template's one photograph — books in a window,
cut to a medallion; the quote flips the cloth to cream and sets the line in the green, and the call goes a shade
darker with a ring of gold falling out of the corner the type leaves free.

## Kinds

| Kind    | What it holds                                            | Where it stands                                                                        |
|---------|----------------------------------------------------------|----------------------------------------------------------------------------------------|
| `title` | What the Carousel is about, under the medallion          | First, always                                                                          |
| `text`  | One thought and the paragraph that unfolds it            | The body of the Carousel, most Slides                                                  |
| `list`  | A heading and the items the Text itself enumerates       | Where the Text lists; at most one in three                                             |
| `quote` | A line the Carousel is made for, on the cream            | The rhythm: one in every three or four Slides, never two in a row, never first or last |
| `call`  | What to do next, on the darker ground                    | Last, always                                                                           |

## Slots

The Text goes into the elements carrying `data-slot`, and nowhere else. A limit is in lines as the Slide renders
them: a slot over its limit is cut in wording, never in font size. An optional slot the Text has nothing for is
removed with its element.

Every kind

| Slot    | Required | Limit  | What goes here                                                            |
|---------|----------|--------|---------------------------------------------------------------------------|
| `brand` | no       | 1 line | Whose Carousel it is: the channel, the project or the name the Text signs |
| `label` | no       | 1 line | The rubric, the series or a caption, in the footer                        |

`title`

| Slot      | Required | Limit   | What goes here                                                                             |
|-----------|----------|---------|---------------------------------------------------------------------------------------------|
| `kicker`  | no       | 1 line  | The topic or the rubric, a few words in gold italic over the title                         |
| `heading` | yes      | 3 lines | The title of the Carousel; alone on the Slide it is set larger and holds 2 lines           |
| `lede`    | no       | 2 lines | What is inside and why it is worth the swipe                                               |

`text`

| Slot      | Required | Limit   | What goes here                                                                  |
|-----------|----------|---------|-----------------------------------------------------------------------------------|
| `kicker`  | no       | 1 line  | The rubric of the thought, a few words in gold italic over the heading          |
| `heading` | no       | 2 lines | The thought of the Slide, closed by a short gold rule                           |
| `body`    | yes      | 7 lines | The paragraph that unfolds it; alone on the Slide it is set larger              |
| `note`    | no       | 2 lines | An aside at the foot, under a gold rule: an example, a caveat, a source         |

`list`

| Slot      | Required | Limit                      | What goes here                                                                                                |
|-----------|----------|----------------------------|-----------------------------------------------------------------------------------------------------------------|
| `heading` | yes      | 2 lines                    | What the items have in common                                                                                 |
| `items`   | yes      | 3–5 `<li>`, 6 lines in all | The items, one `<li>` each: an `<ol>` counted 01, 02, 03 in gold italic where the Text counts or orders them, a `<ul>` with a gold dash where it does not; a hairline closes every item but the last |
| `note`    | no       | 2 lines                    | An aside at the foot, under a gold rule                                                                       |

`quote`

| Slot     | Required | Limit   | What goes here                                                                  |
|----------|----------|---------|-----------------------------------------------------------------------------------|
| `line`   | yes      | 4 lines | The line itself, under the guillemet; alone on the Slide it is set larger and holds 3 lines |
| `source` | no       | 1 line  | Whose line it is, only where the Text names them                                |

`call`

| Slot      | Required | Limit   | What goes here                                                            |
|-----------|----------|---------|-----------------------------------------------------------------------------|
| `heading` | yes      | 2 lines | The one action the Carousel calls to                                      |
| `line`    | no       | 3 lines | What that action gives                                                    |
| `cta`     | no       | 1 line  | The action as one boxed line of gold capitals, at the foot of the Slide, in the Text's words |
| `note`    | no       | 2 lines | An aside under the box, over a gold rule: a condition, a date, a price    |

## Rules

- Every Slide is a copy of the `<template data-kind="…">` sample of its kind, put in the body in order; the
  samples themselves stay where they are.
- `data-name` is `<order>-<what>`: two digits from `01`, then lowercase ASCII words and digits joined with
  hyphens naming what the Slide shows.
- `.count` carries `<order>/<total>` and is filled on every Slide.
- One thought per Slide: a thought that does not fit the frame is two Slides, never a smaller font.
- `<em>` paints the words a Slide is built around in gold, at most once per Slide, in `lede`, `body`, `items` and
  `line`; the rest of the text carries no markup.
- The medallion is the Template's own picture and belongs to the `title` Slide alone: it is never moved, replaced
  or given a second copy on another kind.
- The `quote` Slide is the cream beat in the emerald run: place one after every three or four other Slides, on a
  line worth the flip of the ground, never two in a row and never as the first or the last Slide.
- In Russian text a preposition or conjunction of one or two letters is followed by `&nbsp;`.
- Nothing but the body is edited: the styles, the picture, the fonts and their licence are the Template's.
