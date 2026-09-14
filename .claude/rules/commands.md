---
paths:
  - "carouselbot-service/src/main/java/carouselbot/telegram/UpdatePoller.java"
  - "carouselbot-service/src/main/java/carouselbot/author/*.java"
  - "carouselbot-service/src/main/java/carouselbot/carousel/CarouselService.java"
  - "carouselbot-service/src/main/java/carouselbot/balance/*.java"
  - "carouselbot-service/src/main/java/carouselbot/contact/*.java"
  - "carouselbot-service/src/main/java/carouselbot/status/*.java"
---

# Commands

- A Message is a command only when its first word is the command itself or the command with `@` and a bot name —
  `/startgroup` and `/balanced` are ordinary Messages, `/start@carouselbot` is the start command.
- Only `/start` reads what follows it: the Start parameter, trimmed of surrounding whitespace, looked up whole as
  a Task token through `TaskService.getByToken` — nothing parses it, matches it against a pattern or stores it
  apart from the Message it came in. What follows `/balance`, `/contact` and `/status` is not read.
- `/start` is answered with `AuthorService.INVITATION`, the same to every Author; a Start parameter naming a
  Carousel is then answered with that Carousel as an album into the starter's chat, whoever the Task's Author
  is, the caption naming the title the Worker wrote or `Карусель №N` and never the Text; a Start parameter
  naming nothing adds nothing to the invitation. `/balance` is answered with the Author's
  Balance, or with `BalanceService.UNLIMITED` for an Admin; `/contact` with `contact.text`, or with
  `ContactService.NO_CONTACT` when the key is unset or blank; `/status` with the Author's own Tasks — every
  `WAITING` and `IN_WORK` one, then the three finished last — under one `StatusService.REFRESH` button. A
  `WAITING` Task names how many Tasks are ahead of it, and names nothing where it is first.
- The `/status` answer is a snapshot: the button re-renders that same message and nothing else ever edits it; a
  Task with no title of its own is named by the head of its Text.
- A Task whose Carousel has a Page is named in that line by a link to it — the title itself, and no other word.
  A Task with no Page is named by its title alone, and so is every Task while `site.base-url` is unset. Both
  snapshots go with `parse_mode=HTML` and no link preview, so every title in them is escaped: the title of a
  Task nobody named is the head of the Text, and one stray `<` costs the whole message.
- The notice that a Task was created is the other snapshot, of that Task alone: `StatusService.CREATED` and the
  Balance left, then the same line `/status` would give it, under a `StatusService.REFRESH` button of its own.
  The Task is named by number once, in that line. A press of either button re-dates the deletion of the message
  it sits on, and a press naming a Task of another Author re-renders nothing. The notice of a Task is deleted at
  once when its album or its Failure notice is sent; the TTL covers only the wait.
- Every command the poller answers has a line in both command lists of `bot_setup.sh`; a command added or removed
  lands with those lines.
- A command creates nothing an ordinary Message does not: the Author row comes from the contact itself, a repeated
  command re-creates and re-dates nothing.
