---
paths:
  - "carouselbot-service/src/main/java/carouselbot/author/*.java"
  - "carouselbot-service/src/main/java/carouselbot/message/*.java"
  - "carouselbot-service/src/main/java/carouselbot/telegram/*.java"
---

# Author and Message rows

- Every handled update carrying `from` in a private chat — a message or a button press — records the Author before
  anything else: a new row on the first contact, else a refresh of `username`, `firstName`, `lastName` and
  `languageCode` from `from`; an absent field overwrites the stored one with `null`.
- `languageCode` keeps the tag as Telegram sent it — `ru`, `en-US`, `pt-br` — never lowercased and never cut to
  the base language. Nothing the bot says depends on it yet: every Card is rendered in `Language.RU`, the only
  Language there is.
- The refresh writes only when a value differs; an unchanged profile leaves `updated_at` untouched.
- Every recorded Author's update is stored as a Message: `text` as sent (`null` when there is none, and for a
  press), `telegram_message_id` of the Author's message (`null` for a press) and `payload` the whole update as
  Telegram delivered it, untouched — the DTOs drop unknown fields, the payload never does.
- A message from a group or a channel, a press outside a private chat, and an update without a message or a press
  record no Author and no Message.
