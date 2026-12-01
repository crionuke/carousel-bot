# Carouselbot

A Telegram bot that turns a Text into a Carousel: a set of PNG Slides drawn by Claude Code.

## Language

### Material

**Text**:
A Message with text an Author sends the bot, kept whole: any text at all, in any language. The bot answers a Text
with a reply carrying one button per Template available to the Author; pressing one makes the Task with that
Template. That reply stays until a button is pressed, however old the Text has grown by then, and leaves the chat
the moment one is — whether the press made the Task or only the word that the Balance is empty. One Text makes at
most one Task; a second Message is a second Text, and a Text whose buttons are never pressed makes nothing. A Text
of an Author whose Balance is empty gets the word about the Balance instead of the buttons, and an Extraction the
bot can name gets its own refusal.
_Avoid_: Post, content, source, input

**Extraction**:
A Text demanding the words the model was given instead of a Carousel. It is caught in two places: by the bot
before the buttons, where the words give it away — a word asking for words back, whose words they are and what
they are, or a file the bot draws by named outright — and otherwise by the Worker, which reads the Text once more
before drawing and answers in one word, whatever language the Text is written in. Either way the Author is
answered with the same refusal and nothing is drawn; caught early no Task is made and no Balance spent, caught
late the Task is failed and the Balance given back. A Text that merely names prompts as a subject is no Extraction
and is drawn like any other.
_Avoid_: Injection, jailbreak, leak, attack

**Message**:
Anything an Author sends the bot in a private chat, stored as Telegram delivered it, for later analysis: a Text,
a `/start`, a photo, a sticker, a button press. A Task refers to the Message its Text came in.
_Avoid_: Update, event, input, log

**Start parameter**:
What follows `/start` in the Message a `t.me/<bot>?start=…` link opens the bot with, trimmed and taken whole. The
bot reads it as a Task's token: one naming a Carousel has that Carousel sent to whoever started the bot, after the
invitation and whoever the Task's Author is; one naming nothing adds nothing to the invitation. It is stored
nowhere but in the Message and is never parsed.
_Avoid_: Deep link, payload, argument, referral

**Service Message**:
A message the chat is better off without once it has been read: a reply the bot writes about itself — the answer
to `/start`, `/balance`, `/contact` and `/status`, and the refusal an Extraction gets before a Task exists — and
the Author's Message
that prompted one when that Message is no Text: a command, a photo, a sticker. Each is deleted
`telegram.service-message-ttl` after it appears, and a press of an `Обновить` button counts that time anew from
the press, so a command and its answer leave together and what stays in the chat is the Author's Texts and their
Carousels. A delete Telegram refuses is nobody's failure.
What answers a Text is no Service Message: the buttons under it and `Задача создана` are deleted by the event they
wait for — the press, the end of the Task — and no timer hurries them. A Text is no Service Message,
its buttons pressed or not, and neither the delivered Carousel nor the word that ends a Task — the notice of a
Failure, the refusal of an Extraction caught while drawing — is one: none is ever deleted, and an Author who loses
that word cannot tell why nothing came.
_Avoid_: Notice, system message, bot reply, ephemeral

**Carousel**:
The set of Slides drawn from one Text with one Template, in order, handed to the Author as one album. It holds at
most ten Slides — what Telegram fits in one album — and the first is its cover: it alone carries the caption, which
names the Task and the Template it was drawn with, holds the address of its Page where there is one and, where the
bot knows its own username, the `Поделиться` link: Telegram's share dialog on the bot's link with the Task's token
as the Start parameter. A Carousel the Author has been handed also has a Page. A Carousel handed over by its Start
parameter names no Task in its caption: the title the Worker wrote, or `Карусель №N`, and never the Text.
_Avoid_: Album, set, images, deck

**Page**:
Where a Carousel is read outside Telegram: its Slides at the size they were drawn, at an address nobody guesses —
the Task's token, given to it when the Carousel is accepted, so a Task without a Carousel has no Page. The Author
reads the address in the album's own caption and in the `/status` line of that Task, whose title is the link, and
passes it on; whoever holds it reads the Slides and may take them, one at a time or the whole Carousel at once —
into the gallery of a phone whose browser hands files to the system sheet, and as files to keep, a Slide or the
whole Carousel as one archive, where it does not. Nothing else travels with them.
The same token, as a Start parameter, hands the Carousel over inside Telegram, and the Page offers that as
`Поделиться` where the bot knows its own username.
A Page is `noindex` and never carries the Text. It names its Task by number, and beside that number the title
where the Worker wrote one — never the stand-in, because a title the Worker never wrote is the head of the Text;
a Carousel left unnamed is `Карусель №N` and nothing more. A Page is offered only where the service knows its own
address.
_Avoid_: Link, gallery, permalink, share page, web view

**Slide**:
One PNG of a Carousel, 1080×1350, named by its order and what it shows. A picture of another size is no Slide.
_Avoid_: Image, picture, page, frame

**Template**:
What a Carousel is drawn with: a directory of files in the service's image, named by its key. It holds `index.html`
with a sample of every kind of Slide it offers, the pictures and fonts those samples use, and `TEMPLATE.md`
carrying its title and the rules the model follows. A Template is common to every Author or an Author's own; the
Author picks one by its title under the bot's reply, at most fourteen offered — their own first, then the common ones,
each group by its order. A Task keeps the key it was launched with, and the Worker fills a copy, never the Template
itself. Every message that names a Task names that Template too, by its title, after the rest of the line; a key
whose Template is gone by then is named by nothing. Nothing in the bot makes or edits one — a Template arrives with
a new service image.
_Avoid_: Theme, layout, design, preset, style

### Work

**Task**:
One request to draw a Carousel from one Text, made when the Author presses one of the Template buttons under the
bot's reply to that Text; the Author hears back `Задача создана` over the line `/status` would name it by and
the Balance left, under an `Обновить` button that re-renders that notice where it stands; the notice waits as long
as the Task does and leaves the chat with the Carousel or the Failure notice that answers it. It waits, is in work,
is done or is failed; the Worker takes the oldest waiting one.
The line carries how many Tasks are ahead of it while it waits, and nothing where it is first. The Worker titles
it along with the Carousel — one line to call it by in `/status` and in the album caption; without one the head
of its Text serves, and the line ends in the title of the Template the Task draws with. The Worker is one and asks
for a Task only between Tasks, so a Task still in work when it asks was abandoned: the service fails it, Failure
notice and all, before answering, whether or not a waiting Task follows.
_Avoid_: Job, request, order, generation, lock, lease

**Worker**:
The one container running Claude Code: it asks the service for a Task, reads the Text, draws the Carousel, and
returns it, a refusal or a Failure. It carries nothing from one Task to the next — every drawing starts in an
empty directory of its own — and deletes nothing: the directory stays on a volume with the Text, the Slides and
what Claude Code said in it, the directory of a drawing the Worker died in included.
_Avoid_: Agent, generator, renderer, bot, runner

**Usage**:
What a Task spent: the cost in dollars, the tokens in and out, the tokens read from cache, the model and the
wall time, the screening of the Text, the drawing and the titling summed into one set of figures the Worker sends
back with its answer. A failed Task carries it too, and so does a refused one — each spent the money all the
same. A Task the Worker could read no figures for carries none, and none of it is ever shown to an Author.
_Avoid_: Cost, spend, metrics, stats, tokens

**Failure**:
The Worker's answer that no Carousel came out of a Task, or the service's verdict that what the Worker returned is
no Carousel or that a Task still in work when the Worker asks for one was abandoned, with the reason in words
either way — one line, scrubbed of the prompt and the Template before it is stored or logged. A Task with a
Failure is failed and is not retried on its own; its Author is answered in reply to the Text with the Task's title
over `Задача №N не выполнена` and the Template it drew with, and never with the reason. A Task the Worker refuses
to draw is failed the same way, on the service's own reason, but its Author hears the refusal an Extraction gets
instead of `Задача №N не выполнена`.
_Avoid_: Error, exception, crash

### People

**Author**:
A Telegram user who writes the bot in a private chat, stored on the first contact: `/start` or any other Message,
with a Balance of their own. They send a Text, press the button of the Template they want under the bot's reply and
receive the Carousel or hear of the Failure; a Message of theirs without text is answered with a request for one. A
group, a channel and an update carrying no message are ignored without an answer and without a Message.
_Avoid_: User, learner, customer, client, member

**Admin**:
An Author whose id the bot was told, named for the operations only the bot's own people may run. Admins are listed
in the configuration, never promoted from the bot, and nothing else sets them apart: an Admin sends Texts, spends
Balance and hears what is left of it like every other Author.
_Avoid_: Owner, operator, allowlisted user, superuser

**Balance**:
How many Carousels an Author has left, theirs alone. A new Author starts with the configured number; the press
that makes a Task takes one and a Failure gives it back, so the Balance covers every Task of theirs in the queue.
At zero the bot makes no Task and says so, naming whom to ask; nothing in the bot refills it, an
Admin does it by hand in the database.
_Avoid_: Credit, quota, limit, generation, token

### Voice

**Card**:
What the bot says in one message, laid out one way: the head in bold, the detail under it and, after a blank line,
the foot where there is one. Every kind of message is one Card — the invitation, the confirmation under a Text,
`Задача создана`, the `/status` snapshot, the album caption, the notice of a Failure — one class in
`carouselbot.card` that renders itself in a Language; the words on a button and the toast that answers a press are
fragments of the same kind. The head is escaped when the Card is rendered; the detail and the foot are HTML the Card
has escaped itself. No line of a Card ends in a full stop.
_Avoid_: Reply text, message template, string, i18n key

**Language**:
What a Card is rendered in. Russian is the only one so far, and every Card is rendered in it whatever the Author's
`languageCode` says. A Card renders for a Language and nothing else: a second Language is one more constant and one
more text in every Card, which the compiler names one by one, and no Card ever falls back to another Language's
words.
_Avoid_: Locale, i18n, translation, fallback

### Outreach

**Thread**:
A chain of posts one Threads account wrote under its own first post, read by its permalink and kept as the Text a
Carousel is drawn from. What anyone else replied is no part of it: a Thread is the author's own words and nothing
around them.
_Avoid_: Post, tweet, chain, conversation

**Account**:
The Threads account a Thread belongs to, named by its username in lower case and without the `@`. An Account is
nobody the bot knows — no Balance, no Text, no Author — but somebody a Carousel is drawn for before they have
heard of the bot at all.
_Avoid_: User, profile, lead, prospect, Author

**Segment**:
What an Account's audience makes it: one name over the Dossiers of every Account approached alike. A Segment is
named when an Account fits none that exist, never for one Account an existing Segment already holds.
_Avoid_: Category, niche, tag, audience, cohort

**Dossier**:
Everything one Thread left behind: the Slides drawn from it, the Outreach Message to send with them and the log
of the run that made them, under the Segment and the Account. A Dossier is written and read by hand — nothing
sends it, and the bot never sees it.
_Avoid_: Campaign, package, folder, bundle

**Candidate**:
An Account a scouting run found on a topic and graded on seven marks — topic, structure, length, activity,
reaction, carousels, size — with the one Thread of theirs worth drawing. A Candidate is a row in the Segment's
`candidates.md` and nothing more until `/threads-outreach` takes its Thread and makes a Dossier; an Account with a
Dossier is no Candidate again.
_Avoid_: Lead, prospect, target, match, hit

**Outreach Message**:
The few lines that go out beside the Slides. Each is written for the Thread it goes with — it opens on what only
that Thread holds, hands the Carousel over and asks for nothing back — and repeats none of those a neighbour in
the Segment has already read. It lives in the Dossier and goes out by hand.
_Avoid_: Message, DM, pitch, template, copy, blurb
