---
title: Тёмный
order: 6
---

# Dark

A dark room: bone type on near-black paper, one periwinkle accent and nothing else coloured, Rubik. Every Slide
is on one grid — the meta line above, the object of the kind below, the content flush left and centred between
them. The headline is the one strong thing on a Slide: the running text is about a third of its size, the meta
line a tenth of it and set in small capitals. The accent carries the whole of it — the word an `<em>` paints, the
mark before a list item, the bar under a quoted line, the button of a `call` — and on `title` and `quote` it
falls once more as a halo out of the corner the content leaves empty, the Template's one decorative object.

## Kinds

| Kind    | What it holds                                            | Where it stands                                  |
|---------|----------------------------------------------------------|--------------------------------------------------|
| `title` | What the Carousel is about                               | First, always                                    |
| `text`  | One thought and the paragraph that unfolds it            | The body of the Carousel, most Slides            |
| `list`  | A heading and the items the Text itself enumerates       | Where the Text lists; at most one in three       |
| `quote` | A line the Carousel is made for, alone under the halo   | The rhythm: one in every three or four Slides, never two in a row, never first or last |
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
held to that one line.

`title`

| Slot      | Required | Limit   | What goes here                                   |
|-----------|----------|---------|--------------------------------------------------|
| `heading` | yes      | 3 lines | The title of the Carousel; alone on the Slide it is set a fifth larger, so a title alone is a few words |
| `lede`    | no       | 3 lines | What is inside and why it is worth the swipe     |

`text`

| Slot      | Required | Limit   | What goes here                                   |
|-----------|----------|---------|--------------------------------------------------|
| `heading` | no       | 2 lines | The thought of the Slide                         |
| `body`    | yes      | 8 lines | The paragraph that unfolds it; alone on the Slide it is set larger |
| `note`    | no       | 2 lines | An aside in the band below, over a rule: an example, a caveat, a source |

`list`

| Slot      | Required | Limit                        | What goes here                          |
|-----------|----------|------------------------------|-----------------------------------------|
| `heading` | yes      | 2 lines                      | What the items have in common           |
| `items`   | yes      | 3–5 `<li>`, 8 lines in all   | The items, one `<li>` each on a card of its own: an `<ol>` numbered 01, 02, 03 where the Text counts or orders them, a `<ul>` marked with a dot where it only enumerates |
| `note`    | no       | 2 lines                      | An aside under the list                 |

`quote`

| Slot     | Required | Limit   | What goes here                                    |
|----------|----------|---------|---------------------------------------------------|
| `line`   | yes      | 4 lines | The line itself; alone on the Slide it is set a fifth larger |
| `source` | no       | 1 line  | Whose line it is, only where the Text names them; the dash before it is the Template's |

`call`

| Slot      | Required | Limit   | What goes here                                   |
|-----------|----------|---------|--------------------------------------------------|
| `heading` | yes      | 2 lines | The one action the Carousel calls to             |
| `line`    | no       | 3 lines | What that action gives                           |
| `cta`     | no       | 2 lines | The action as one line in a box, in the band below, in the Text's words |
| `note`    | no       | 2 lines | An aside under the box: a condition, a date, a price |

## Rules

- Every Slide is a copy of the `<template data-kind="…">` sample of its kind, put in the body in order; the
  samples themselves stay where they are.
- `data-name` is `<order>-<what>`: two digits from `01`, then lowercase ASCII words and digits joined with
  hyphens naming what the Slide shows.
- `.count` carries `<order>/<total>`, two digits each, and is filled on every Slide.
- The object in the band below the content is the Template's: the arrow of a `title`, the bar of a `quote`. It
  stays whatever the Text brings.
- One thought per Slide: a thought that does not fit the frame is two Slides, never a smaller font.
- `<em>` paints the words a Slide is built around, at most once per Slide, in `lede`, `body`, `items` and `line`;
  the rest of the text carries no markup.
- The `quote` Slide is the beat of the run: place one after every three or four other Slides, on a line worth a
  whole frame to itself, never two in a row and never as the first or the last Slide.
- In Russian text a preposition or conjunction of one or two letters is followed by `&nbsp;`.
- Nothing but the body is edited: the styles, the font and its licence are the Template's.
