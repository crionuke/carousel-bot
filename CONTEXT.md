# Carouselbot

A Telegram bot that turns a Text into a Carousel: a set of PNG Slides drawn by Claude Code.

## Language

### Material

**Text**:
What an Author sends the bot in one message, kept whole: any text at all, in any language. One Text yields one
Carousel; a second message is a second Text.
_Avoid_: Post, message, content, source, input

**Carousel**:
The set of Slides drawn from one Text, in order, handed to the Author as one album. It holds at most ten Slides —
what Telegram fits in one album — and the first is a title.
_Avoid_: Album, set, images, deck

**Slide**:
One PNG of a Carousel, 1080×1350, named by its order and what it shows. A picture of another size is no Slide.
_Avoid_: Image, picture, page, frame

### Work

**Task**:
One request to draw a Carousel from one Text. It waits, is in work, is done or is failed; the Worker takes the
oldest waiting one. The Worker is one, so a Task in work is the Worker's own: after a restart the Worker gets that
Task back, not the next waiting one.
_Avoid_: Job, request, order, generation, lock, lease

**Worker**:
The one container running Claude Code: it asks the service for a Task, draws the Carousel, and returns it or a
Failure. It holds nothing between Tasks — every Task starts in an empty directory that is removed after the
answer.
_Avoid_: Agent, generator, renderer, bot, runner

**Failure**:
The Worker's answer that no Carousel came out of a Task, with the reason in words. A Task answered with a Failure
is failed and is not retried on its own.
_Avoid_: Error, exception, crash

### People

**Author**:
A Telegram user whose id the bot was told, the only kind of user it listens to: sends a Text, receives the
Carousel or hears of the Failure. Anyone else's message is ignored without an answer.
_Avoid_: User, admin, learner, customer, client
