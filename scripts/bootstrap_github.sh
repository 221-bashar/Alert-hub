#!/usr/bin/env bash
# Creates the labels, sprint milestones and starter issues for Alert Hub.
#
# Needs the GitHub CLI, logged in:   gh auth login
# Run once, from inside your cloned repo:
#     bash scripts/bootstrap_github.sh
# or name the repo explicitly:
#     bash scripts/bootstrap_github.sh your-org/alert-hub
#
# Safe to re-run: existing labels are updated, existing milestones and issues
# (same exact title) are skipped.
set -euo pipefail

REPO="${1:-$(gh repo view --json nameWithOwner -q .nameWithOwner)}"
echo "Setting up $REPO"

# ---------- helpers ----------
label() { # name color description
  gh label create "$1" --repo "$REPO" --color "$2" --description "$3" --force >/dev/null
  echo "  label: $1"
}

EXISTING_MILESTONES="$(gh api "repos/$REPO/milestones?state=all&per_page=100" --jq '.[].title')"
milestone() { # title due-date(YYYY-MM-DD) description
  if grep -Fxq -- "$1" <<<"$EXISTING_MILESTONES"; then
    echo "  milestone exists: $1"
  else
    gh api "repos/$REPO/milestones" -f title="$1" -f due_on="${2}T20:00:00Z" -f description="$3" >/dev/null
    echo "  milestone created: $1"
  fi
}

EXISTING_ISSUES="$(gh issue list --repo "$REPO" --state all --limit 1000 --json title --jq '.[].title')"
issue() { # title labels(comma-separated) milestone body
  if grep -Fxq -- "$1" <<<"$EXISTING_ISSUES"; then
    echo "  issue exists: $1"
    return
  fi
  gh issue create --repo "$REPO" --title "$1" --label "$2" --milestone "$3" --body "$4" >/dev/null
  echo "  issue created: $1"
}

# ---------- labels ----------
echo "Labels"
for svc in common user security loader metric action processor email sms evaluation logger gateway infra; do
  label "svc:$svc" "0e8a16" "Service: $svc"
done
label "type:feature" "1d76db" "New functionality"
label "type:test"    "5319e7" "Tests"
label "type:docs"    "c5def5" "Documentation"
label "type:bug"     "d73a4a" "Something is broken"
label "type:demo"    "fbca04" "Presentation and demo"
label "blocked"      "b60205" "Waiting on someone or something"

# ---------- milestones (one per sprint) ----------
S0="Sprint 0 - Kickoff"
S1="Sprint 1 - Core services"
S2="Sprint 2 - Integration"
S3="Sprint 3 - Harden + containers"
S4="Sprint 4 - Deploy + rehearse"
S5="Final - Demo"

echo "Milestones"
milestone "$S0" 2026-12-12 "Repo, skeleton, contracts, board. Gate: everyone builds main."
milestone "$S1" 2026-12-19 "Each service's own endpoints + tests. Gate: login, create metric and action, scan in Postman."
milestone "$S2" 2026-12-26 "Feign + Kafka + gateway. Gate: full flow on a laptop, tag v0.5."
milestone "$S3" 2027-01-02 "Tests, exception handling, Swagger, Docker images. Gate: all images on Docker Hub, CI green."
milestone "$S4" 2027-01-09 "Minikube, README, dry run 1. Gate: full flow through the Minikube URL."
milestone "$S5" 2027-01-13 "Code freeze + v1.0 on 10 Jan, dry run 2, demo."

# ---------- issues ----------
echo "Issues"

# Sprint 0
issue "[infra] Parent pom + empty module for every service" "svc:infra,type:feature" "$S0" \
"Owner: Bashar. Points: 1

- [ ] Parent pom with packaging pom, Spring Boot BOM, Spring Cloud BOM, every module listed
- [ ] Empty Spring Boot app per service on its fixed port (see docs/api-contracts.md)
- [ ] gateway-service and discovery-service modules created too
- [ ] mvn clean install passes at the root"

issue "[common] common-shared v1: enums, Kafka messages, topics, ErrorResponse" "svc:common,type:feature" "$S0" \
"Owner: Bashar. Points: 1

- [ ] Label, ActionType, RunDay, Provider, Permission enums (Label values spelled as in the CSVs)
- [ ] JobMessage, NotificationMessage, LogMessage
- [ ] KafkaTopics constants: jobs, email, sms, logs
- [ ] ErrorResponse {timestamp, status, error, message, path}"

issue "[infra] docker-compose: Kafka, SQL database, MongoDB" "svc:infra,type:feature" "$S0" \
"Owner: Member B. Points: 1

- [ ] docker compose up -d starts all three without errors
- [ ] Ports and credentials written in the README"

issue "[docs] API contracts for every service" "type:docs" "$S0" \
"Owner: each service owner, deadline Fri 11 Dec.

- [ ] User + Security + Gateway (Bashar)
- [ ] Loader + Evaluation + Logger (Member B)
- [ ] Metric + Action + Processor + senders (Member C)"

issue "[docs] Send open questions to the instructor, start decision log" "type:docs" "$S0" \
"Owner: Bashar.

- [ ] Questions from Build Guide step 0.1 sent
- [ ] Answers recorded in docs/decisions.md"

issue "[infra] CI workflow green on main" "svc:infra,type:feature" "$S0" \
"Owner: Bashar. Points: 1

- [ ] .github/workflows/ci.yml runs mvn verify on every PR
- [ ] Check named build marked as required in branch protection"

# Sprint 1
issue "[user] Users, roles and permissions with admin endpoints" "svc:user,type:feature" "$S1" \
"Owner: Bashar. Points: 3

- [ ] users, role, user_role tables, seeded at startup (admin + Yones)
- [ ] Passwords stored as BCrypt hashes
- [ ] POST/GET/DELETE /users, POST/DELETE /users/{id}/permissions/{perm} (admin only)
- [ ] Service-layer tests: create user, grant, revoke, permission denied"

issue "[security] Login returns JWT; token validation" "svc:security,type:feature" "$S1" \
"Owner: Bashar. Points: 3

- [ ] POST /auth/login returns a JWT with userId + permissions
- [ ] GET /security/validate for other services
- [ ] 401 for a bad or missing token, 403 for a missing permission
- [ ] Service-layer tests"

issue "[loader] Provider mappers for GitHub, Jira, ClickUp" "svc:loader,type:feature" "$S1" \
"Owner: Member B. Points: 3

- [ ] One ProviderMapper per provider, from the REAL CSV headers (currant_sprint, developer_id, employeeID, worker_id)
- [ ] Empty values become null, empty numbers become 0
- [ ] One test per mapper"

issue "[loader] Scan new files without duplicates" "svc:loader,type:feature" "$S1" \
"Owner: Member B. Points: 3

- [ ] scanned_file table; only files newer than the last scan are read
- [ ] Rows matched by provider + task_id (see decision log)
- [ ] POST /loader/scan (permission triggerScan)
- [ ] Test: scanning twice does not double the data"

issue "[loader] Query endpoints for Processor and Evaluation (stub first)" "svc:loader,type:feature" "$S1" \
"Owner: Member B. Points: 2

- [ ] Stub with hard-coded answers pushed early so Member C can integrate
- [ ] GET /loader/count, /most-label, /developer/{id}/label-aggregate, /developer/{id}/task-amount
- [ ] Service-layer tests"

issue "[metric] Metric CRUD with validation and permissions" "svc:metric,type:feature" "$S1" \
"Owner: Member C. Points: 2

- [ ] POST, PUT, DELETE, GET, GET by ids
- [ ] Validation: name not blank, threshold >= 1, timeFrameHours >= 1, label one of 9
- [ ] 400 with ErrorResponse on invalid input
- [ ] Service-layer tests"

issue "[action] Action CRUD, soft delete, condition JSON" "svc:action,type:feature" "$S1" \
"Owner: Member C. Points: 3

- [ ] Entity as in the spec, condition stored as JSON
- [ ] createDate on create, lastUpdate on every change
- [ ] DELETE is a soft delete; lists hide deleted actions
- [ ] Validation: runOnTime minutes 00/30, 'to' matches actionType, metric IDs exist (Feign to Metric)
- [ ] Service-layer tests"

issue "[processor] Jobs consumer and condition evaluator" "svc:processor,type:feature" "$S1" \
"Owner: Member C. Points: 3

- [ ] @KafkaListener on jobs
- [ ] AND inside a group, OR between groups; metric true when count >= threshold
- [ ] Feign clients written against the contracts (stubbed for now)
- [ ] Tests for [[1,2],[3]] cases in the Build Guide"

issue "[email] Email sender" "svc:email,type:feature" "$S1" \
"Owner: Member C. Points: 2

- [ ] @KafkaListener on email, send through an EmailGateway interface (Gmail SMTP)
- [ ] Password from environment variable
- [ ] Log success / failure to the logs topic
- [ ] Tests with the gateway mocked"

issue "[sms] SMS sender" "svc:sms,type:feature" "$S1" \
"Owner: Member C. Points: 2

- [ ] @KafkaListener on sms, send through an SmsGateway interface (Twilio)
- [ ] Phone numbers converted to +972 format
- [ ] Log success / failure to the logs topic
- [ ] Tests with the gateway mocked"

issue "[logger] Logger service" "svc:logger,type:feature" "$S1" \
"Owner: Member B. Points: 2

- [ ] Consume logs topic, save to MongoDB collection logs
- [ ] GET /logs?service=&level= for the demo"

# Sprint 2
issue "[gateway] Eureka discovery + API gateway with JWT filter" "svc:gateway,type:feature" "$S2" \
"Owner: Bashar. Points: 4

- [ ] Every service registers in Eureka; Feign uses service names
- [ ] Gateway routes /users, /auth, /actions, /metrics, /loader, /evaluation, /logs
- [ ] Gateway checks the JWT
- [ ] Postman uses only the gateway"

issue "[security] Permission check in every service" "svc:security,type:feature" "$S2" \
"Owner: Bashar. Points: 2

- [ ] Shared filter or helper in common-shared
- [ ] A user without createAction gets 403 when creating an action"

issue "[action] 30-minute scheduler and manual trigger" "svc:action,type:feature" "$S2" \
"Owner: Member C. Points: 2

- [ ] @Scheduled at :00 and :30 with zone Asia/Jerusalem
- [ ] Only enabled, not-deleted actions due now are sent to jobs
- [ ] POST /actions/{id}/trigger (triggerProcess)
- [ ] PATCH /actions/{id}/last-run for the Processor
- [ ] Tests: slot calculation and day matching including ALL"

issue "[loader] Hourly scheduled scan" "svc:loader,type:feature" "$S2" \
"Owner: Member B. Points: 1

- [ ] @Scheduled every hour on the hour
- [ ] A failed run is logged and retried next hour"

issue "[processor] Full processing with Feign, notifications and logs" "svc:processor,type:feature" "$S2" \
"Owner: Member C. Points: 3

- [ ] Real Feign calls to Action, Metric, Loader
- [ ] Produce NotificationMessage to email or sms
- [ ] Log each send to logs
- [ ] Update lastRun"

issue "[evaluation] Three evaluation endpoints with email result" "svc:evaluation,type:feature" "$S2" \
"Owner: Member B. Points: 3

- [ ] 3 endpoints as in the spec (permission triggerEvaluation)
- [ ] Result returned as JSON and sent to the email topic for the calling manager
- [ ] Service-layer tests"

issue "[e2e] Postman collection: full flow on a laptop (tag v0.5)" "type:test" "$S2" \
"Owner: Member C. Points: 2

- [ ] Steps 1-10 from Build Guide step 6.1 in order
- [ ] Collection exported to postman/ in the repo
- [ ] Tag v0.5 on main"

# Sprint 3
issue "[all] Service-layer tests complete" "type:test" "$S3" \
"Each owner ticks their own service.

- [ ] User  - [ ] Security  - [ ] Loader  - [ ] Metric  - [ ] Action
- [ ] Processor  - [ ] Email  - [ ] SMS  - [ ] Evaluation"

issue "[all] Exception handling with ErrorResponse" "type:feature" "$S3" \
"One @RestControllerAdvice per service. 404 not found, 403 denied, 400 validation, 503 downstream down.

- [ ] User  - [ ] Security  - [ ] Loader  - [ ] Metric  - [ ] Action
- [ ] Processor  - [ ] Email  - [ ] SMS  - [ ] Evaluation"

issue "[all] Swagger on every service" "type:docs" "$S3" \
"springdoc-openapi, @Operation on each endpoint.

- [ ] User  - [ ] Security  - [ ] Loader  - [ ] Metric  - [ ] Action
- [ ] Processor  - [ ] Email  - [ ] SMS  - [ ] Evaluation"

issue "[infra] Docker image per service on Docker Hub" "svc:infra,type:feature" "$S3" \
"Owner: Member B, each owner checks theirs runs. Points: 2

- [ ] Dockerfile per service
- [ ] Images tagged with the version (e.g. 0.5) and pushed"

# Sprint 4
issue "[infra] Minikube deployment" "svc:infra,type:feature" "$S4" \
"Owner: Member B. Points: 3

- [ ] Deployments + Services for SQL DB, MongoDB, Kafka
- [ ] One Deployment + Service per microservice, settings as env vars
- [ ] Gmail and Twilio secrets in a Kubernetes Secret
- [ ] Loader can read data/ inside the cluster
- [ ] kubectl get pods: everything Running"

issue "[e2e] Full flow through the Minikube URL" "type:test" "$S4" \
"Owner: Member C. Points: 1

- [ ] Postman collection passes against the gateway in Minikube"

issue "[docs] README" "type:docs" "$S4" \
"Owner: Bashar. Points: 2

- [ ] Architecture diagram (docs/architecture.md)
- [ ] How to run locally and on Minikube, ports, topics
- [ ] Decision log linked"

issue "[demo] Dry run 1 and fix list" "type:demo" "$S4" \
"Whole team. Full flow, untimed. Every problem becomes an issue."

# Final
issue "[demo] Code freeze, tag v1.0, record demo video" "type:demo" "$S5" \
"Whole team, Sun 10 Jan.

- [ ] Only bug fixes after this
- [ ] Tag v1.0 on main, images tagged 1.0
- [ ] Demo recorded as a backup video"

issue "[demo] Slides, dry run 2 and mock Q&A" "type:demo" "$S5" \
"Whole team, Sun 10 Jan.

- [ ] Timed run-through
- [ ] Each member quizzed on the service they review"

issue "[demo] Present and submit" "type:demo" "$S5" \
"Whole team, Wed 13 Jan."

echo "Done. Open the repo's Projects tab, create a board and add these issues to it."
