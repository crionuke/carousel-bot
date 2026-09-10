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
