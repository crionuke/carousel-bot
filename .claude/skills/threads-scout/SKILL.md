---
name: threads-scout
description: Finds Threads Accounts worth a Carousel on a topic — searches through scrapeatlas, sieves the posts and the authors and leaves the Candidates and the log in outreach/<segment>/.
disable-model-invocation: true
---

# Threads scout

Invoked as `/threads-scout <topic> [<budget>]`.

One run covers one topic: a handful of searches through the `scrapeatlas` MCP server, a sieve over the posts and
the authors they turn up, and the Candidates left in `outreach/<segment>/candidates.md` for `/threads-outreach`
to draw from. Nothing is sent anywhere. The `<budget>` is how many credits the run may spend, `20` by default;
every successful call of the server costs one, a failure none.

The server answers one call at a time: five in parallel come back `429` and `502`. Where it is not attached to
the session — `install_plugins.sh` of the `capabilities` repository never ran — the same tools answer over
HTTP: JSON-RPC `tools/call` at `https://api.scrapeatlas.com/mcp`, with the `Authorization` header carrying
`SCRAPEATLAS_API_KEY` from the environment and `Accept: application/json, text/event-stream`. Every tool answers
with one `text` content whose JSON carries `httpStatus`, `body` and `creditsRemaining`.

## The log

`outreach/<segment>/scout/<run>.md` is written as the run goes, not at its end; `<run>` is the UTC time the run
started, `YYYYmmdd-HHMMSS`. It opens with the topic, the budget and the time, and every step below names what
it appends. A search answer is 300 KB and is not kept whole: the log keeps the sieve — one line per post and
per account, kept or dropped, with the reason — and the figures a grade rests on.

## Steps

1. Take the topic and the budget from the prompt. Read `outreach/` first: its directories are the Segments and
   the Accounts approached so far, and the `candidates.md` of the Segment, where it exists, is what this run
   merges into. `<segment>` is the one the topic belongs to; a new one is named only where none fits —
   lowercase ASCII words joined with hyphens, at most 32 characters, the shape a Template's `<key>` has. Append
   the Segment, and the reason for a new one, to the log.
2. Write the queries, each a single word in the language the audience writes. Threads' search matches a phrase
   as written: two words return nothing where each alone returns a page. Two kinds:
   - four to six **subject words** for `threadsSearch` — the topic's own word and its neighbours (`маркетинг`,
     `воронка`, `реклама`, `бренд`);
   - one or two **role words** for `threadsSearchUsers` — what the author calls themself in a bio
     (`маркетолог`, `таргетолог`). A role word in Latin letters (`smm`) turns up every language at once.
   Append them to the log.
3. Run the subject words through `threadsSearch` with `recent` `false` — the top ranking; the recent one is
   replies in other people's threads — and `trim` `false`. One call is one page, about twenty posts, and there
   is no next page: more come from another word. A word answering `502 unsupported_page` twice is replaced by
   another; those calls are free. Run the role words through `threadsSearchUsers` with `limit` `10`. Keep
   half the budget for step 5.
4. Sieve. A post is kept when all hold:
   - `text_post_app_info.is_reply` is `false` — a root post, not a reply in someone's thread;
   - `caption.text` is at least 300 characters — a Threads post holds 500 at most, so a Text of 500–3000 is
     either a full post or a chain of them, and `self_thread_count` does not tell: it reads `0` on threads of
     eight;
   - the text teaches: a post that hires, sells, asks the audience or recommends someone else's course is
     dropped here, before it costs a credit — the top ranking is mostly those.
   An account from `threadsSearchUsers` is kept when its `follower_count` is 300–20 000 and its `biography`
   names the topic in the author's own words rather than a service on sale.
   An Account with a Dossier under `outreach/` or a row in the Segment's `candidates.md` is dropped either way.
   Append every post — Account, `url`, `like_count`, `direct_reply_count`, the length and the first line — and
   every account — handle, followers, the head of the bio — to the log with whether it was kept and, dropped,
   why. One Account is one Candidate however many times it turned up; the kept post of theirs with the most
   likes and replies is its Thread for now.
5. Order the Candidates — the ones from posts by the likes and replies of their Thread, then the ones from
   bios by followers — and check them in that order until the budget is spent:
   - `threadsProfile` by handle, for a Candidate from a post: `follower_count` and `biography`. Above 50 000
     followers the Candidate is out at once and costs no second credit. A Candidate from a bio has both already.
   - `threadsUserPosts` by handle: `posts` are the root posts of the first page — four, as a rule — and
     `selfThreadPosts` their continuations, each belonging to the last root post of the author before it by
     `taken_at`. A Thread is its root post's `caption.text` and its continuations' in that order; the
     Candidate's Thread is the longest one that teaches, the one from the search included.
   Append the figures to the log — followers, root posts and the days they span, carousels among them, the
   Thread with its length, likes and replies — never the answers whole.
6. Grade every checked Candidate on the seven marks, each one line in the log with the figure it rests on:
   - **Topic**: the Thread teaches something — marketing, SMM, design, career, HR, education, business,
     startups, finance, psychology, languages, relocation, or a subject like these — rather than sells, jokes
     or asks.
   - **Structure**: the Thread is a list, a how-to, a set of observations, a selection, or a story with a
     conclusion, and reads as Slides.
   - **Length**: the Thread runs 500–3000 characters.
   - **Activity**: the root posts of the first page span two weeks or less — four posts in a fortnight is two
     a week. Four posts in a day pass the mark and say nothing more.
   - **Reaction**: the Thread has at least 10 likes or at least 5 replies.
   - **Carousels**: at most one post of the first page is a carousel — `media_type` `8`, or `carousel_media`
     set.
   - **Size**: 300–20 000 followers.
   A Candidate with every mark is `A`, one mark short is `B`, two short is `C`, three or more is out. Topic is
   never the mark that is short: a Thread off topic is out whatever the rest.
7. Write `outreach/<segment>/candidates.md` — the rows of this run merged into those already there, `A` first,
   then `B`, then `C`, the outs left out; a row is one Account and is never repeated:

   ```markdown
   # <segment>

   | Оценка | Аккаунт | Подписчики | Постов/нед | Каруселей | Тред | Знаков | Лайки/ответы | Почему |
   |--------|---------|------------|------------|-----------|------|--------|--------------|--------|
   | A | [<account>](https://www.threads.com/@<account>) | 4 200 | 5 | 0/4 | [<code>](<url>) | 1 800 | 42/11 | <one line: the subject of the Thread and the mark it is short of, where it is> |
   ```

   Append the credits the run spent, by tool, and what `creditsRemaining` reads at the end to the log, with
   what the run showed about the queries — which words answered, what the ranking was made of — for the next
   run on the Segment to start from.
8. Answer with the Segment, the Candidates of this run by grade and the permalink of every `A` Thread, ready for
   `/threads-outreach`. Nothing else.
