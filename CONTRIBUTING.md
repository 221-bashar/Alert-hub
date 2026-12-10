# How we work on Alert Hub

Short rules so three people can work in one repo without conflicts.

## 1. Ownership

Each service folder has one owner (see `.github/CODEOWNERS`).
Change only your own folder. Need something in another service? Open an issue and tag its owner.

| Owner    | Folders |
|----------|---------|
| Lead     | `common-shared`, `user-service`, `security-service`, `gateway-service`, `discovery-service`, `.github/`, `docs/`, `README.md`, parent `pom.xml` |
| Member B | `loader-service`, `evaluation-service`, `logger-service`, `docker-compose.yml`, `k8s/` |
| Member C | `metric-service`, `action-service`, `processor-service`, `email-sender-service`, `sms-sender-service`, `postman/` |

`data/` is read-only.

## 2. Daily git routine

```bash
git switch main && git pull
git switch -c feature/<service>-<short-description>   # e.g. feature/loader-github-mapper
# work, commit small and often
git fetch origin && git rebase origin/main            # at least once a day
git push -u origin feature/<service>-<short-description>
# after a rebase, push with:  git push --force-with-lease
```

Then open a pull request on GitHub, fill in the template, and wait for one approval.
Reviewer pairs: Member C reviews the lead, the lead reviews Member B, Member B reviews Member C.
Merge with **Squash and merge**, then delete the branch.

- Branch names: `feature/...`, `fix/...`, `test/...`, `docs/...`
- Commit messages: `feat(loader): map ClickUp worker_id to developer_id`
- A branch lives at most 2 days. A PR stays under about 400 changed lines.
- Never push directly to `main`. Never `git push --force` (use `--force-with-lease` on your own branch only).

## 3. Shared code (`common-shared`, parent `pom.xml`)

These are contracts everyone depends on.
- One small PR per change (for example, one new DTO).
- The lead reviews it and it is merged the same day.
- Announce it in the group chat so everyone rebases.

## 4. When you get a conflict

```bash
git fetch origin
git rebase origin/main
# open each conflicted file, keep the right lines, remove the <<<<<<< ======= >>>>>>> markers
git add <file>
git rebase --continue
mvn test
git push --force-with-lease
```

If the conflict is in someone else's file or in `common-shared`, call its owner before choosing.
Stuck? `git rebase --abort` puts everything back the way it was.

## 5. Every service, as you build it

- Service-layer tests (JUnit 5 + Mockito)
- One `@RestControllerAdvice` returning the shared `ErrorResponse`
- Swagger: `springdoc-openapi-starter-webmvc-ui`, an `@Operation` on each endpoint

Tip: Spring Initializr generates a `contextLoads()` test with `@SpringBootTest`. It tries to connect to the
database and Kafka, so it fails in CI. Delete it, or replace it with plain Mockito service tests.

## 6. Secrets

Never commit passwords, app passwords or API keys. Read them from environment variables:

```yaml
spring:
  mail:
    password: ${MAIL_PASSWORD}
```

Put local values in a `.env` file (already in `.gitignore`). If a secret is ever pushed, tell the lead and
replace the secret immediately. Deleting the commit is not enough.

## 7. Board

A card is **Done** only when its PR is merged into `main`.
Write `Closes #<issue number>` in the PR description so the card moves automatically.

## 8. Decisions

Any decision about the spec or the design goes into `docs/decisions.md` the same day: one line plus the reason.
