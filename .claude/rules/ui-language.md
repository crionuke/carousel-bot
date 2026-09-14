---
paths:
  - "carouselbot-service/src/main/java/**"
  - "carouselbot-service/src/test/java/carouselbot/card/**"
  - "carouselbot-service/src/main/resources/templates/**"
---

# UI language

- Everything the bot says in chat is a class in `carouselbot.card`, one per kind of message, that renders itself
  for a `Language`: `render(Language)` for a whole message, `text(Language)` for a fragment — a status line, a
  plural, the links under a caption, a callback toast — and for a `Label`, the words on a button. Every text is a
  `switch (language)` with no `default`: a second Language is a constant and a text in every class, which the
  compiler names one by one; no class ever falls back to another Language's words. A Slide's content comes from
  the Text and is no literal; a Template's title comes from its `TEMPLATE.md`.
- `RU` is the only Language so far and every sender passes `Language.RU`. No text lives on a service, and no
  literal shown to an Author is rendered anywhere but in its Card.
- A test asserts a text by rendering the same record, never by a copy of the words; only the card package's own
  tests spell the words out, so the plural forms and the time phrases are pinned in one place.
- Every message the bot sends is a `Card`: the head in bold, the detail under it and, after a blank line, the foot
  where there is one. `render` escapes the head; the detail and the foot are HTML the Card has escaped itself — a
  title through `Html.escape` or `Html.link`, `contact.text` through `Html.escape`. Every `SendMessageRequest` and
  `EditMessageTextRequest` goes with `parse_mode=HTML` and the link preview off; there is no plain-text reply. No
  line of a card ends in a full stop; the `AlreadyCreated` toast is no Card.
- Every literal on a page — a heading, a button — is in Russian: «Скачать», not "Download".
