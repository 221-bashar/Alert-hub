# API contracts

Each owner fills in their service by **Mon 14 Dec**. After that, changing a contract means a PR
reviewed by every consumer listed for that endpoint.

Starting point: the endpoints from the spec and the Build Guide. Fix anything that's wrong.

## Ports

| Service | Port | Service | Port |
|---|---|---|---|
| gateway-service | 8080 | processor-service | 8086 |
| user-service | 8081 | email-sender-service | 8087 |
| security-service | 8082 | sms-sender-service | 8088 |
| loader-service | 8083 | evaluation-service | 8089 |
| metric-service | 8084 | logger-service | 8090 |
| action-service | 8085 | discovery-service (Eureka) | 8761 |

## Kafka topics (classes live in `common-shared`)

| Topic | Producer | Consumer | Message |
|---|---|---|---|
| `jobs` | Action (scheduler, manual trigger) | Processor | `JobMessage {actionId, manual}` |
| `email` | Processor, Evaluation | Email sender | `NotificationMessage {type, to, message, source}` |
| `sms` | Processor | SMS sender | `NotificationMessage` |
| `logs` | Processor, Email, SMS | Logger | `LogMessage {timestamp, serviceName, logLevel, message}` |

## Endpoint template (copy per endpoint)

```
METHOD /path
Permission: <role name or "any logged-in user">
Request:  <DTO name + fields, or "none">
Response: <status code> <DTO name + fields>
Errors:   400 <when> · 403 <when> · 404 <when>
Called by: <Postman / which service via Feign>
```

## User + Security + Gateway (Bashar)

### Shared rules

- **Login is by username.** Passwords are stored as a BCrypt hash, never as plain text, and never returned or logged.
- **Admin** is an `isAdmin` flag on the user. An admin has all 10 permissions and can also create and delete users and grant and revoke permissions.
- **Every user has `read`.** It's given when the user is created and can't be revoked.
- **Token:** a JWT signed with HS256 and `JWT_SECRET`, valid for 1 hour. Clients send it on every call as `Authorization: Bearer <token>`.
- **Token claims:** `sub` (userId as a string), `username`, `isAdmin`, `permissions` (list of names), `iat`, `exp`. A revoked permission stays in a token until that token expires.
- **Permission names** come from the `Permission` enum in `common-shared`: `createAction`, `updateAction`, `deleteAction`, `createMetric`, `updateMetric`, `deleteMetric`, `triggerScan`, `triggerProcess`, `triggerEvaluation`, `read`.
- **Errors:** every error body is `ErrorResponse {timestamp, status, error, message, path}`.
- **Internal paths:** `/internal/**` and `/security/**` are for service-to-service calls only. The gateway never routes them.

### Tables (user-service)

| Table | Columns |
|---|---|
| `users` | id (Long, auto-increment), username (unique), email (unique), phone, password (BCrypt hash), is_admin |
| `role` | id, role: the 10 permission names, inserted at startup |
| `user_role` | id, user_id, role_id; each (user_id, role_id) pair appears once |

**Seed data, from the spec:**

| id | username | email | phone | password | isAdmin |
|---|---|---|---|---|---|
| 1 | admin | admin@gmail.com | 0505533355 | admin1234 (stored hashed) | true |
| 1001 | Yones | deraweyones@gmail.com | 0549155448 | **open: the spec doesn't give one** | false |

New users continue from id 1002.

### Security service (8082)

```
POST /auth/login
Permission: anyone
Request:  LoginRequest {username, password}      both @NotBlank
Response: 200 LoginResponse {token, tokenType: "Bearer", expiresIn: 3600, userId, username, isAdmin, permissions}
Errors:   400 a field is blank · 401 wrong username or password (same message for both)
Calls:    user-service GET /internal/users/credentials?username=
Called by: Postman, through the gateway from Sprint 2
```

```
GET /security/validate
Permission: services only (the gateway doesn't route it)
Request:  header Authorization: Bearer <token>
Response: 200 TokenInfo {userId, username, isAdmin, permissions}
Errors:   401 token missing, badly formed, wrong signature or expired
Called by: every service through Feign in Sprint 1; in Sprint 2 the gateway checks the token itself with the same JWT_SECRET
```

### User service (8081)

`UserResponse {id, username, email, phone, isAdmin, permissions}`: the user as the API returns it. It never includes the password.

```
POST /users
Permission: admin
Request:  CreateUserRequest {username, email, phone, password, permissions?}
          username @NotBlank, 3–50 chars · email @Email · phone 10 digits starting with 05 · password at least 8 chars
          permissions: optional list of names; read is always added
Response: 201 UserResponse
Errors:   400 validation or unknown permission name · 401 no token · 403 not admin · 409 username or email already exists
Called by: Postman
```

```
GET /users
Permission: admin
Response: 200 List<UserResponse>
Errors:   401 · 403 not admin
Called by: Postman
```

```
GET /users/{id}
Permission: admin
Response: 200 UserResponse
Errors:   401 · 403 not admin · 404 no such user
Called by: Postman
```

```
DELETE /users/{id}
Permission: admin
Response: 204, and the user's user_role rows are deleted too
Errors:   401 · 403 not admin · 404 no such user · 400 trying to delete an admin
Called by: Postman
```

```
POST /users/{id}/permissions/{permission}
Permission: admin
Response: 200 UserResponse (granting a permission the user already has changes nothing and still returns 200)
Errors:   400 unknown permission name · 401 · 403 not admin · 404 no such user
Called by: Postman
```

```
DELETE /users/{id}/permissions/{permission}
Permission: admin
Response: 200 UserResponse
Errors:   400 unknown permission, revoking read, or revoking from an admin · 401 · 403 not admin · 404 no such user
Called by: Postman
```

```
GET /internal/users/{id}
Permission: services only (the gateway doesn't route it)
Response: 200 UserContact {id, username, email, phone}
Errors:   404 no such user
Called by: Evaluation, to find the manager's email
```

```
GET /internal/users/credentials?username=
Permission: services only (the gateway doesn't route it)
Response: 200 UserCredentials {id, username, passwordHash, isAdmin, permissions}
Errors:   404 no such username
Called by: security-service, for login only. Never log this response.
```

### Gateway (8080, Sprint 2)

| Path | Routed to |
|---|---|
| `/auth/**` | security-service (no token needed) |
| `/users/**` | user-service |
| `/internal/**`, `/security/**` | not routed: 404 from outside |

Every other route is in the other sections. The gateway checks the token on every route except `/auth/**`, and returns 401 when the token is missing or invalid.

### Still open

- Yones's password: the spec shows "…".
- What happens to a deleted user's actions and metrics. Suggestion: they stay, and the actions are disabled.

## Loader + Evaluation (Lian)

| Method + path | Permission | Called by |
|---|---|---|
| POST /loader/scan | triggerScan | Postman |
| GET /loader/count?ownerId=&label=&sinceHours= | services | Processor |
| GET /loader/most-label?label=&sinceDays= | services | Evaluation |
| GET /loader/developer/{id}/label-aggregate?sinceDays= | services | Evaluation |
| GET /loader/developer/{id}/task-amount?sinceDays= | services | Evaluation |
| GET /evaluation/developer/most-label?label=&since= | triggerEvaluation | Postman |
| GET /evaluation/developer/{developer_id}/label-aggregate?since= | triggerEvaluation | Postman |
| GET /evaluation/developer/{developer_id}/task-amount?since= | triggerEvaluation | Postman |

## Metric (Lian) · Action (Yara)

| Method + path | Permission | Called by |
|---|---|---|
| POST /metrics · PUT /metrics/{id} · DELETE /metrics/{id} | createMetric / updateMetric / deleteMetric | Postman |
| GET /metrics · GET /metrics/{id} · GET /metrics?ids=1,2,3 | read | Postman, Processor, Action |
| POST /actions · PUT /actions/{id} · DELETE /actions/{id} (soft) | createAction / updateAction / deleteAction | Postman |
| PATCH /actions/{id}/enabled | updateAction | Postman |
| GET /actions · GET /actions/{id} | read | Postman, Processor |
| POST /actions/{id}/trigger | triggerProcess | Postman |
| PATCH /actions/{id}/last-run | services | Processor |

## Processor (Yara)

No public endpoints. Consumes `jobs`, calls Action, Metric and Loader through Feign, produces to `email` / `sms` / `logs`.

## Action service (Yara, 8085)

### Data

`ActionRequest {ownerId, name, condition, to, actionType, runOnTime, runOnDay, message}`
`ActionResponse {id, ownerId, name, createDate, condition, to, actionType, runOnTime, runOnDay, message, enabled, lastUpdate, lastRun}`

- `condition`: metric ids, `[[1,2],[3]]` = (1 AND 2) OR 3
- `actionType`: `SMS` or `EMAIL`
- `runOnTime`: `00:00` to `23:30`, minutes `00` or `30` only
- `runOnDay`: `SUNDAY` … `SATURDAY` or `ALL`
- Deleted actions are never returned.

### Endpoints

```
POST /actions
Permission: createAction
Request:  ActionRequest
Response: 201 ActionResponse
Errors:   400 validation failed · 401 · 403
Called by: Postman
```

```
GET /actions
Permission: read
Response: 200 List<ActionResponse>
Errors:   401
Called by: Postman
```

```
GET /actions/{id}
Permission: read
Response: 200 ActionResponse
Errors:   401 · 404 not found or deleted
Called by: Postman, Processor
```

```
PUT /actions/{id}
Permission: updateAction
Request:  ActionRequest
Response: 200 ActionResponse
Errors:   400 validation failed · 401 · 403 · 404 not found or deleted
Called by: Postman
```

```
PATCH /actions/{id}/enabled?enabled=true|false
Permission: updateAction
Response: 200 ActionResponse
Errors:   401 · 403 · 404 not found or deleted
Called by: Postman
```

```
DELETE /actions/{id}
Permission: deleteAction
Response: 204 (soft delete: the row stays, deleted = true)
Errors:   401 · 403 · 404 not found or deleted
Called by: Postman
```

```
POST /actions/{id}/trigger
Permission: triggerProcess
Response: 200, sends JobMessage {actionId, manual: true} to jobs
Errors:   401 · 403 · 404 not found or deleted
Called by: Postman
```

```
PATCH /actions/{id}/last-run
Permission: services only
Response: 204
Errors:   404 not found
Called by: Processor
```

### Scheduler

Every 30 minutes, sends `JobMessage {actionId, manual: false}` to `jobs` for each action that is due now, enabled and not deleted.

## Email + SMS senders (Yara)

No public endpoints. Consume `email` / `sms`, send the message, and send a `LogMessage` to `logs`.

## Logger service (Yara, 8090)

```
GET /logs?service=&level=
Permission: read
Response: 200 List<LogResponse {timestamp, serviceName, logLevel, message}>
Errors:   401
Called by: Postman
```
