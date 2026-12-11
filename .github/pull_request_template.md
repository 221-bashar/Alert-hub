## What this PR does

<!-- One or two sentences. Link the issue so the card moves to Done on merge: -->
Closes #

## Service(s) touched

- [ ] Only my own service folder
- [ ] `common-shared` or parent `pom.xml` (keep it small, merge it the same day, announce it in the group chat)
- [ ] Another owner's folder (explain why below)

## Author checklist

- [ ] Rebased on `main` today, and `mvn test` passes locally
- [ ] Service-layer tests for new logic: happy path + at least one failure case
- [ ] Errors go through `@RestControllerAdvice` as `ErrorResponse` (no stack traces in responses)
- [ ] New endpoints have a Swagger `@Operation` and a request in the Postman collection
- [ ] No passwords, tokens or API keys; no hard-coded `localhost` URLs outside `application.yml`
- [ ] Decision made in this PR is written in `docs/decisions.md` (if any)

## How to test it

<!-- Postman request, curl command or test class the reviewer should run -->

## Screenshots / notes for the reviewer

<!-- Optional. Prefix review comments with "must:" (blocks merge) or "nit:" (optional). -->
