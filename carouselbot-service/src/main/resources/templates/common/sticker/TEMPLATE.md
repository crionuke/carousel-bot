---
title: Стикер
order: 9
---

# Sticker

A risograph print in two loud colours: black Oswald on acid yellow-green, the quote flipped to hot pink, the running
text in Golos Text on bone, and a dot screen laid over every ground so the colour reads as ink on paper. The title
and the call are posters, the text and the list are pages, and a torn burst of the other colour hangs off the corner
the type leaves free. Every small object of the Template is the same ink — the kicker pill, the swipe arrow, the
action — black with acid type, white with pink type on the quote. Oswald is condensed: a line of a title holds about
thirteen characters, and a longer word is hyphenated, so a title reads best in short words.

## Kinds

| Kind    | What it holds                                      | Where it stands                                                                        |
|---------|----------------------------------------------------|----------------------------------------------------------------------------------------|
| `title` | What the Carousel is about, on the acid            | First, always                                                                          |
| `text`  | One thought and the paragraph that unfolds it      | The body of the Carousel, most Slides                                                  |
| `list`  | A heading and the items the Text itself enumerates | Where the Text lists; at most one in three                                             |
| `quote` | A line the Carousel is made for, on the pink       | The rhythm: one in every three or four Slides, never two in a row, never first or last |
| `call`  | What to do next, on the acid                       | Last, always                                                                           |

## Slots

The Text goes into the elements carrying `data-slot`, and nowhere else. A limit is in lines as the Slide renders
them: a slot over its limit is cut in wording, never in font size. An optional slot the Text has nothing for is
removed with its element.

Every kind

| Slot    | Required | Limit  | What goes here                                                                     |
|---------|----------|--------|-------------------------------------------------------------------------------------|
| `brand` | no       | 1 line | Whose Carousel it is: the channel, the project or the name the Text signs          |
| `label` | no       | 1 line | The rubric, the series or a caption, in the footer; every kind but `quote`, where the burst takes the corner |

`title`

| Slot      | Required | Limit   | What goes here                                                                                          |
|-----------|----------|---------|----------------------------------------------------------------------------------------------------------|
| `kicker`  | no       | 1 line  | The topic or the rubric, a few words in the pill over the title                                         |
| `heading` | yes      | 3 lines | The title of the Carousel; alone on the Slide it is set a fifth larger, so a title alone is a few words  |
| `lede`    | no       | 2 lines | What is inside and why it is worth the swipe                                                            |

`text`

| Slot      | Required | Limit   | What goes here                                                          |
|-----------|----------|---------|---------------------------------------------------------------------------|
| `heading` | no       | 2 lines | The thought of the Slide                                                |
| `body`    | yes      | 8 lines | The paragraph that unfolds it; alone on the Slide it is set larger, at the optical centre |
| `note`    | no       | 2 lines | An aside at the foot, under a rule in the accent: an example, a caveat, a source |

`list`

| Slot      | Required | Limit                      | What goes here                                                                                         |
|-----------|----------|----------------------------|----------------------------------------------------------------------------------------------------------|
| `heading` | yes      | 2 lines                    | What the items have in common                                                                          |
| `items`   | yes      | 3–5 `<li>`, 7 lines in all | The items, one `<li>` each: a `<ul>` with round bullets, or an `<ol>` counted 1, 2, 3 in circles where the Text counts or orders them |
| `note`    | no       | 2 lines                    | An aside at the foot, under a rule in the accent                                                       |

`quote`

| Slot     | Required | Limit   | What goes here                                               |
|----------|----------|---------|---------------------------------------------------------------|
| `line`   | yes      | 4 lines | The line itself; alone on the Slide it is set a fifth larger |
| `source` | no       | 1 line  | Whose line it is, only where the Text names them            |

`call`

| Slot      | Required | Limit   | What goes here                                                  |
|-----------|----------|---------|------------------------------------------------------------------|
| `heading` | yes      | 2 lines | The one action the Carousel calls to                            |
| `line`    | no       | 3 lines | What that action gives                                          |
| `note`    | no       | 2 lines | An aside under a rule in the accent: a condition, a date, a price |
| `cta`     | no       | 1 line  | The action as one block of ink with an arrow, closing the Slide, in the Text's words |

## Rules

- Every Slide is a copy of the `<template data-kind="…">` sample of its kind, put in the body in order; the
  samples themselves stay where they are.
- `data-name` is `<order>-<what>`: two digits from `01`, then lowercase ASCII words and digits joined with
  hyphens naming what the Slide shows.
- `.count` carries `<order>/<total>` and is filled on every Slide.
- One thought per Slide: a thought that does not fit the frame is two Slides, never a smaller font.
- `<em>` sets the words a Slide is built around in the pill's colours, at most once per Slide, in `lede`, `body`,
  `items` and `line`; the rest of the text carries no markup.
- The `quote` Slide is the pink beat in the acid run: place one after every three or four other Slides, on a line
  worth the flip of the ground, never two in a row and never as the first or the last Slide.
- In Russian text a preposition or conjunction of one or two letters is followed by `&nbsp;`.
- Nothing but the body is edited: the styles, the fonts and their licence are the Template's.
