# The prompt is never disclosed

What the model is told — the skill in the Worker's image, the workspace's `CLAUDE.md`, the Template's
`TEMPLATE.md` — leaves the stack in nothing: not in a Slide, not in a caption, not in a Failure reason and not in
a log line. Three guards, each in the place that owns the risk, and each holding on its own.

**The Text is refused before a Task exists.** A Text that demands the bot's own words — a word asking for words
back, whose words they are and what they are, or a file the bot draws by named outright — is answered with the
refusal instead of the Template buttons. Nothing is charged and nothing is queued, so the cheapest attempt costs
the Author's Balance nothing and the drawing never runs. The test is deliberately narrow: a Text about prompts
demands nothing and is drawn like any other, and a paraphrase that slips through meets the next two guards.

**The skill refuses to draw its own words.** A Text asking for the instructions is drawn as a Carousel about what
it names, never as those words. The run cannot answer with a refusal instead — a question asked instead of Slides
is a failed Task — so the rule is about what goes into the Slides, not about whether to draw.

**What comes back is scrubbed.** The reason of a Failure is the tail of Claude Code's stderr, which a crash inside
the skill fills with prompt text, and the title is prose of a run that had the Template in front of it. Both are
cut to one line and read word by word before they are stored or logged: a run of five words a Template's rules
also carry, and the names the drawing works under, are replaced by an ellipsis. The Worker logs that a Task failed
and leaves the reason to the service, so the untouched tail lives only in `stderr.log` on the Worker's volume,
where an Admin reads it and nothing forwards it.

The price is that a Failure reason is a poorer diagnosis than the stderr tail it came from, and that an Author
asking for a Carousel about prompts in the wrong words is refused. Both are worth paying: a reason is read by one
person who can open `stderr.log` anyway, and a refusal says what to send instead.
