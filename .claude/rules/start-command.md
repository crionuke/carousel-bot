---
paths:
  - "carouselbot-service/src/main/java/carouselbot/telegram/UpdatePoller.java"
  - "carouselbot-service/src/main/java/carouselbot/author/*.java"
---

# Start command

- A message is the start command only when its text is exactly `/start` or begins with `/start ` — `/startgroup`
  and every other `/start`-prefixed word is not one and is an ordinary Message.
- What follows `/start ` is not read: nothing stores it, matches it or answers to it.
- The start command from an Admin is answered with `AuthorService.INVITATION`; from any other Author with
  `AuthorService.CLOSED`, the same reply any Text of theirs gets.
- The start command creates nothing an ordinary Message does not: the Author row comes from the contact itself,
  a repeated `/start` re-creates and re-dates nothing.
