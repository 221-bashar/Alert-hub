# Code review

How we review each other's pull requests. About 20–30 minutes per PR.

## The flow

```mermaid
flowchart TD
    A["1 · Read the Jira card + the contract"] --> B["2 · Read the description + file list"]
    B --> C["3 · Read the diff twice:<br/>big picture, then the checklist"]
    C --> D["4 · Run it: one request that works,<br/>one that should fail"]
    D --> E["5 · Trace one method by hand"]
    E --> F["6 · Write comments:<br/>must: · nit: · question:"]
    F --> G{"Any must:?"}
    G -- yes --> H["Request changes"]
    H --> I["Author fixes + replies<br/>(Fixed in abc123, or why not)"]
    I -- re-review --> C
    G -- no --> J["Approve"]
    J --> K["Author merges:<br/>green build, squash, Jira card to Done"]
```

To run a PR locally:

```
git fetch
git switch <their-branch>
docker compose up -d
```

Run the service, try the requests, then `git switch main` again.

## What to check

Go through the areas in this order: the first ones catch the bugs that matter most.

| Area | Ask yourself |
|---|---|
| Contract | Same paths, status codes and field names as `docs/api-contracts.md`? |
| Layers | Controller only handles HTTP, the service holds the logic, the repository only does data access? |
| Not found / invalid | Missing id, empty list, `null`: 404 or 400 through `ErrorResponse`, never a 500 with a stack trace? |
| Security | Permission checked? `userId` or `ownerId` taken from the token, never from the request? No passwords or keys in code, responses or logs? |
| Entities | `@Column` rules match the contract (unique, not null)? `Long` ids? Validation annotations on DTOs, not entities? |
| Tests | At least one success and one failure test per service method? Do they assert something? |
| Kafka / Feign | Topic names from `KafkaTopics`? What happens if the other service is down? |
| Files | Only the author's own folder? No `.env`, `target/` or IDE files? |
| Clean code | Clear names, no copy-pasted blocks, no leftover `System.out.println` or commented-out code? |

## How to write comments

Start every comment with a label, so the author knows its weight.

| Label | Means | Example |
|---|---|---|
| `must:` | Blocks the merge | must: ownerId should come from the token, otherwise a user could create actions for someone else. |
| `nit:` | Small, optional | nit: mention the time zone under Scheduler. |
| `question:` | Not sure, so ask | question: is it intentional that GET returns all actions? |

| Do | Don't |
|---|---|
| Talk about the code: "This method returns null when…" | Talk about the person |
| Explain why, with the effect | Just say "wrong" or "bad" |
| Suggest a direction | Rewrite the author's code |
| Say what's good too | Only list problems |
| Write it in your own words | Paste text you can't explain |

## Review template

Paste into GitHub's "Finish your review" box, fill it in, then pick **Approve** or **Request changes**.

```
Thanks <name>! <one specific thing that's good>.

must: <the problem> — <what goes wrong because of it>. <a suggested direction>
nit: <a small, optional thing>
question: <something you're not sure about>

Tested: <what I ran, which requests I tried, including one that should fail>
```
## Using AI in reviews

AI may help, as a second pair of eyes:

- Review it yourself first (checklist, run it, trace one method), then ask AI.
- Give it the relevant part of docs/api-contracts.md: it doesn't know our decisions.
- Only post comments you understand and can explain. No pasted AI text.
- Never paste passwords, .env files or API keys into an AI chat.

## Rules

- Review within one working day. A waiting PR blocks a teammate.
- Reviewers come from `.github/CODEOWNERS`: Yara reviews Bashar, Bashar reviews Lian, Lian reviews Yara.
- The author replies to every comment ("Fixed in `abc123`", or why not). The reviewer then re-reviews and resolves.
- More than two replies back and forth? Talk for 5 minutes on Discord. If still stuck, the contract or `docs/conventions.md` decides, then the instructor.
- The author merges, after approval and a green `build`.
- Keep PRs small: 100–300 lines get a real review.
- Not sure about something? Say so ("let me check"). Agreeing with a good counter-argument and resolving the comment is fine too.
