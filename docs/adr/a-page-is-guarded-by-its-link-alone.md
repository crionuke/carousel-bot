# A Page is guarded by its link alone

A Carousel's Page asks nobody who they are. The Task's token — 32 random hex characters, minted when the Carousel
is accepted — is the whole of the access control, and whoever holds the URL sees the Slides. There is no sign-in,
no expiry and no record of who opened it.

That is what the Page is for. An Author hands a Carousel on: to a chat, to a client, to whoever asked for it. A
Telegram login widget would make them authenticate to look at their own pictures and would make the link useless
to everyone they sent it to; a signed URL that expires would rot inside a chat the Author keeps forever. The
unguessable link is the share.

What the link buys is therefore the Slides and their name, and nothing more. The Page never carries the Text.

It does carry the Task's title, but only the line the Worker itself wrote — `Title.written`, not `Task.getTitle`.
The distinction is the whole of the rule: `Title.of` answers with the head of the Text whenever the Worker wrote
no title, so a Page that took that fallback would leak the Text on exactly the Carousels nobody named. A Carousel
the Worker left unnamed is therefore called `Карусель №N` and nothing else. A title the Worker did write is
already in the album caption that carries the link, so a reader who has the address has read it anyway.

The Page names its Task by number beside that title, is `noindex` and is linked from nowhere; the Slides
themselves are drawn to be read by strangers, and the Text is not.

The same token travels inside Telegram: the album's caption and the Page offer `Поделиться`, Telegram's share
dialog on `t.me/<bot>?start=<token>`, and the bot answers that Start parameter with the Carousel as an album into
whoever's chat, its own Author's included. The guard is the same — whoever holds the token gets the Slides — and
so is the title rule: the shared caption carries the line the Worker wrote or `Карусель №N`, never the head of
the Text.
