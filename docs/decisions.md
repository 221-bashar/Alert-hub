# Decision log

Every spec gap or design choice, with the reason and who confirmed it.
At the presentation, this file answers most of the "why did you..." questions.

Status: **open** (not decided yet), **guess** (our working choice, not confirmed), **confirmed** (instructor agreed).

| # | Topic | Decision | Reason | Status / who | Date |
|---|-------|----------|--------|--------------|------|
| 1 | Data files & CSV headers | Map from the real CSV headers in `data/`, not the PDF | The PDF has typos (see #16, #17) | guess | |
| 2 | Auth method | JWT with Spring Security | Stateless, works across services | open | |
| 3 | SQL database | MySQL 8.4 | The spec requires MySQL | confirmed (spec) | 2026-12-10 |
| 4 | Same task in many scans | Update the row matched by provider + `task_id` | Re-inserting would multiply every count | open | |
| 5 | Metric scope | Count only tasks where `owner_id` = the action's owner | A manager's alert should count their own projects | open | |
| 6 | Threshold met | count >= threshold | | open | |
| 7 | Admin | `is_admin` flag on `users`; **no** rows for admin in `user_role`. Validate (AH-21) returns all permissions when `is_admin = true`. | Matches the spec's `user_role` table (no admin rows) and avoids redundant join rows | confirmed (spec) | 2026-12-21 |
| 8 | Metric & action IDs | Auto-increment Long, not UUID | Conditions store metric IDs as integers; a UUID can't be "incremented" | guess | |
| 9 | Who updates `lastRun` | Processor calls Action's PATCH `/actions/{id}/last-run` after checking | The check happens in the Processor | guess | |
| 10 | Manual trigger | Skips the time, day and enabled checks; never runs a deleted action | | guess | |
| 11 | Log transport | Kafka topic `logs` -> Logger -> MongoDB | Same mechanism as the other async messages | guess | |
| 12 | Email / SMS | Real: Gmail SMTP + Twilio trial | | open | |
| 13 | Evaluation ties | | | open | |
| 14 | One DB or one per service | | | open | |
| 15 | Frontend | Postman only; dashboard optional | | open | |
| 16 | ClickUp sprint header | Real header is `currant_sprint` | Checked in `clickup_2025_11_03T19_00_00.csv` | confirmed (data file) | 2026-12-09 |
| 17 | GitHub developer header | Real header is `developer_id` (PDF says `devloper_id`) | Checked in `github_2025_11_03T19_30_00.csv` | confirmed (data file) | 2026-12-09 |
| 18 | `run_on_time` | 00:00 to 23:30, minutes 00 or 30 only | 24:00 is not a valid time | guess | |
| 19 | Time zone | Scheduler uses Asia/Jerusalem explicitly | Pods in Minikube run in UTC | guess | |
| 20 | Permission check | Gateway checks the JWT; each service checks the permission | Defence in depth: a request that skips the gateway is still checked | open | |
| 21 | `read` permission for `Yones` | Give `Yones` 5 rows in `user_role`: the 4 from the spec (`createAction`, `updateAction`, `deleteAction`, `triggerScan`) **plus** `read` | Spec p. 4 states "All users have read permission" and our create-user contract always adds `read` | guess | 2026-12-21 |
| 22 | Admin in responses | `UserResponse.permissions` lists all permissions for admin | Admin has no `user_role` rows (row 7), but admin may do everything | guess | 2026-12-28 |
| 23 | Permission names in requests | `List<String>`, checked in the service | A wrong name gets a clear 400 from the service instead of a JSON parse error | guess | 2026-12-28 |
