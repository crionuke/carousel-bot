---
name: threads-outreach
description: Turns a Threads Thread into a Dossier — reads the Thread, draws a Carousel from it and leaves the Slides, the Outreach Message and the log in outreach/<segment>/<account>/.
---

# Threads outreach

Invoked as `/threads-outreach <permalink>`.

One run covers one Thread: it is read through the `scrapeatlas` MCP server, drawn as a Carousel with one of the
Templates of this repository and left as a Dossier under `outreach/` — the Slides, the Outreach Message to send
with them and the log of the run. Nothing is sent anywhere: the run ends with files on disk.

## The log

`outreach/<segment>/<account>/log.md` is written as the run goes, not at its end: a run that dies halfway leaves
behind what it had reached. It opens with the UTC time of the run and the permalink, and every step below names
what it appends — the answer of the MCP server included, whole and unedited, so a Dossier is judged later without
asking for the Thread again.

## Steps

1. Take the link from the prompt. A `threads.com` or a `threads.net` permalink is accepted; the query string and
   the fragment are dropped. Anything else ends the run with one line saying so.
2. Read the Thread through the `scrapeatlas` MCP server, with the tool that gets one Threads post, passing the
   permalink as its `url`. One call answers with the post, its comments and the posts above it — the whole Thread.
   Append the answer to the log.
3. Assemble the Text: the caption of the post, then the comments of its own author in the order they were
   posted — a Thread continues in the self-replies of the one who opened it. Comments of anyone else are left
   out. Append the Text to the log.
4. `<account>` is the Account: the author's username, without the `@` and in lower case. `<segment>` is the
   Segment it belongs to — read the existing directories under `outreach/` first and reuse the one that fits,
   naming a new one only where none does: lowercase ASCII words joined with hyphens, at most 32 characters, the
   shape a Template's `<key>` has. Append both, and the reason for a new Segment, to the log.
5. Choose the Template the Thread reads like: every `TEMPLATE.md` under
   `carouselbot-service/src/main/resources/templates/common/` opens with the design it carries, and the tone of
   the Thread picks among them. Append the key and the one line of why to the log.
6. Make a drawing directory under the scratchpad, as the Worker's `poll.sh` does: the Text as `text.md`, a copy
   of the Template's directory as `template/`, and an empty `out/`. Then draw it by
   `carouselbot-worker/src/main/docker/workspace/.claude/skills/generate-carousel/SKILL.md` — how a Text becomes
   Slides is written there and is not repeated here — and render from the Worker's workspace:

   ```bash
   cd carouselbot-worker/src/main/docker/workspace && node render.mjs <drawing directory>/template <drawing directory>/out
   ```

   Append the drawing directory, the kind of every Slide and what the renderer said to the log.
7. Copy the PNG files from `out/` into `outreach/<segment>/<account>/carousel/`, under the names the drawing gave
   them, and append the list to the log.
8. Write the Outreach Message: the few lines that go with the Slides. It is written for this Thread and copied
   from nowhere — not from this file, not from a Dossier that exists.

   Read first what has gone out before: the `## Сообщение` section of every `outreach/*/*/outreach.md`. Those are
   the words an Account's neighbours have already read, and the new ones share with them no opening, no turn and
   no closing.

   What holds:

   - Russian and «ты», the voice of one person who read the Thread and made something out of it. No greeting by
     name, no compliment that would fit any Thread, no mention of the bot, no link, no price, no question.
   - It opens on what only this Thread holds: its subject, the count of things it lists, the one turn in it worth
     drawing. «Увидел твой тред» opens nothing — it fits every Thread there is.
   - It ends by handing the Carousel over and asking for nothing back.
   - At most 300 characters, and at most two emoji: 👇 where the Slides follow, and one at the close.

   Write three and keep one. Append all three to the log, and one line on why the one that goes into the Dossier
   reads better for this Thread than the other two.
9. Write `outreach/<segment>/<account>/outreach.md`:

   ```markdown
   # <account>

   - Аккаунт: https://www.threads.com/@<account>
   - Тред: <permalink>

   ## Сообщение

   <the Outreach Message>
   ```

10. Answer with the directory of the Dossier, the Slides in it and the Outreach Message to send. Nothing else.
