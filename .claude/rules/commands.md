---
paths:
  - "carouselbot-service/src/main/java/carouselbot/telegram/UpdatePoller.java"
  - "carouselbot-service/src/main/java/carouselbot/author/*.java"
  - "carouselbot-service/src/main/java/carouselbot/balance/*.java"
  - "carouselbot-service/src/main/java/carouselbot/contact/*.java"
---

# Commands

- A Message is a command only when its first word is the command itself or the command with `@` and a bot name —
  `/startgroup` and `/balanced` are ordinary Messages, `/start@carouselbot` is the start command.
- What follows the command is not read: nothing stores it, matches it or answers to it.
- `/start` is answered with `AuthorService.INVITATION`, the same to every Author; `/balance` with the Author's
  Balance, or with `BalanceService.UNLIMITED` for an Admin; `/contact` with `contact.text`, or with
  `ContactService.NO_CONTACT` when the key is unset or blank.
- A command creates nothing an ordinary Message does not: the Author row comes from the contact itself, a repeated
  command re-creates and re-dates nothing.
