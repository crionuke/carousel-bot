# The bot's texts are code

What the bot says lives in `carouselbot.card`: one record per kind of message, each rendering itself for a
`Language` through a `switch` with no `default`. There is no message bundle, no `.properties` file per locale and
no lookup by key.

Quarkus offers the other way — a Qute `@MessageBundle` with `msg_en.properties` beside `msg.properties` — and it
resolves a text at runtime: a key missing in one locale falls back to the default one, and nobody hears of it until
an Author reads a Russian line in an English reply. The bot's texts are not flat strings either: a caption is a
title, a count of Slides and the links there are; a status line is a title, a link where there is a Page, a status
and a time phrase; a Balance is a number and a plural form. Each of those is already code, and a bundle would hold
the fragments while the composing stayed in Java.

So a text is a branch of a switch. A second Language is one more constant, and the compiler names every record
that has no text for it yet; a Language nobody wrote a text for does not build. The price is that whoever
translates edits Java, not a properties file — worth paying while every text is written by hand and by one person,
and a missing one must fail the build rather than surface in a chat.
