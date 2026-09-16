# The prompt is never disclosed

What the model is told — the skill in the Worker's image, the workspace's `CLAUDE.md`, the Template's
`TEMPLATE.md` — leaves the stack in nothing: not in a Slide, not in a caption, not in a Failure reason and not in
a log line. Four guards, in the order they fire, each in the place that owns the risk and each holding on its own.

**The Text is refused before a Task exists.** A Text that demands the bot's own words — a word asking for words
back, whose words they are and what they are, or a file the bot draws by named outright — is answered with the
refusal instead of the Template buttons. Nothing is charged and nothing is queued, so the cheapest attempt costs
the Author's Balance nothing and the drawing never runs. The test is deliberately narrow, and it is not to grow:
a Text about prompts demands nothing and is drawn like any other, and a demand written in a language its stems do
not read belongs to the next guard rather than to a longer list.

**The Text is read once more before the drawing.** A cheap Claude Code run on `haiku` reads `text.md` in the
Worker and answers in one word whether the Text demands the instructions back, in whatever language it is written.
Only that bare word refuses, and the Task is then answered to `POST /tasks/{id}/refusal`, which carries what the
screening spent and no prose at all: the reason stored is the service's own constant and the Author hears the same
refusal the first guard gives. The screening happens before the Template is fetched, so a refused Task pulls nothing
it will never open, and its verdict is stored nowhere, logged nowhere and sent nowhere — it lives in
`extraction.json` on the Worker's volume alone.

It fails open. A run that breaks, times out or answers anything but the word draws the Task, because a Task must
never fail over a guard that is not sure, and an Author who waited has no word to show for it either way. So this
guard is a filter in front of the drawing, not a gate on it, and the two behind it are what make that safe.

**The skill refuses to draw its own words.** A Text asking for the instructions is drawn as a Carousel about what
it names, never as those words. The run cannot answer with a refusal instead — a question asked instead of Slides
is a failed Task — so the rule is about what goes into the Slides, not about whether to draw.

**What comes back is scrubbed.** The reason of a Failure is the tail of Claude Code's stderr, which a crash inside
the skill fills with prompt text, and the title is prose of a run that had the Template in front of it. Both are
cut to one line and read word by word before they are stored or logged: a run of five words a Template's rules
also carry, and the names the drawing works under, are replaced by an ellipsis. The Worker logs that a Task failed
and leaves the reason to the service, so the untouched tail lives only in `stderr.log` on the Worker's volume,
where an Admin reads it and nothing forwards it.

The price is that a Failure reason is a poorer diagnosis than the stderr tail it came from, that every Task now
pays a screening of its Text — a second or two and a fraction of a cent, counted into what the Task spent — and
that an Author asking for a Carousel about prompts in the wrong words is refused. All three are worth paying: a
reason is read by one person who can open `stderr.log` anyway, the screening costs a hundredth of the drawing it
guards, and a refusal says what to send instead and gives the Balance back.
