# A Task in work when the Worker asks is abandoned

The Worker is one container running one drawing at a time, and it asks the service for a Task only between
drawings. So a Task still in work at the moment of `GET /tasks/next` has nobody drawing it: the Worker died on it,
or gave up on it without an answer. The service fails every such Task before handing anything out — the Balance
refunded, the Failure notice sent, the creation notice deleted, as after any Failure — on every ask, a 204 included,
so the Author hears of it as soon as the Worker is back and not when the next Task of anyone arrives.

The Task is failed rather than handed out again because a drawing cannot be resumed: Claude Code starts over in an
empty directory, spends the money a second time and may die the same way, while the Author waits with no word. A
Failure is a word, and the Author decides whether to press the button again.

There is no lease, no lock and no timeout: with one Worker the ask itself is the proof that the Task in work was
abandoned, and a second Worker is not a case the stack has.
