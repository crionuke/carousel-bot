---
paths:
  - "carouselbot-service/src/main/java/**"
  - "carouselbot-service/src/main/resources/templates/**"
---

# UI language

- Every literal shown to an Author — a Telegram message text, a button label, a page heading — is in Russian:
  «Пришли текст», not "Send a text". A Slide's content comes from the Text and is no literal.
- The bot describes itself in one place: a reply text is a `public static final String` on the service that sends
  it, and a test asserts it by that constant, never by a copy of the words.
- Every message the bot sends is a `Card`: the head in bold, the detail under it and, after a blank line, the foot
  where there is one. `Card.of` escapes the head; the detail and the foot are HTML the sender has already
  escaped — a title through `Html.escape` or `Html.link`, `contact.text` through `Html.escape`. Every
  `SendMessageRequest` and `EditMessageTextRequest` goes with `parse_mode=HTML` and the link preview off; there is
  no plain-text reply. No line of a card ends in a full stop.
