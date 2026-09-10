---
paths:
  - "carouselbot-service/src/main/java/carouselbot/author/*.java"
  - "carouselbot-service/src/main/java/carouselbot/telegram/*.java"
---

# Author and Message rows

- Every handled message carrying `from` in a private chat records the Author before anything else: a new row on
  the first contact, else a refresh of `username`, `firstName` and `lastName` from `from`; an absent field
  overwrites the stored one with `null`.
- The refresh writes only when a value differs; an unchanged profile leaves `updated_at` untouched.
- Every recorded Author's message is stored as a Message: `text` as sent (`null` when there is none) and `payload`
  the whole update as Telegram delivered it, untouched — the DTOs drop unknown fields, the payload never does.
- A message from a group or a channel, and an update without a message, records no Author and no Message.
