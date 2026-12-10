# API contracts

Each owner fills in their service by **Fri 11 Dec**. After that, changing a contract means a PR
reviewed by the lead and every consumer listed for that endpoint.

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

## User + Security + Gateway (lead)

| Method + path | Permission | Called by |
|---|---|---|
| POST /auth/login | anyone | Postman |
| POST /users · GET /users · DELETE /users/{id} | admin | Postman |
| POST / DELETE /users/{id}/permissions/{perm} | admin | Postman |
| GET /users/{id} | services | Evaluation |
| GET /security/validate | services | Gateway / every service |

## Loader + Evaluation (Member B)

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

## Action + Metric (Member C)

| Method + path | Permission | Called by |
|---|---|---|
| POST /metrics · PUT /metrics/{id} · DELETE /metrics/{id} | createMetric / updateMetric / deleteMetric | Postman |
| GET /metrics · GET /metrics/{id} · GET /metrics?ids=1,2,3 | read | Postman, Processor, Action |
| POST /actions · PUT /actions/{id} · DELETE /actions/{id} (soft) | createAction / updateAction / deleteAction | Postman |
| PATCH /actions/{id}/enabled | updateAction | Postman |
| GET /actions · GET /actions/{id} | read | Postman, Processor |
| POST /actions/{id}/trigger | triggerProcess | Postman |
| PATCH /actions/{id}/last-run | services | Processor |

## Processor (Member C)

No public endpoints. Consumes `jobs`, calls Action, Metric and Loader through Feign, produces to `email` / `sms` / `logs`.

## Logger (Member B) · Senders (Member C)

| Method + path | Permission | Called by |
|---|---|---|
| GET /logs?service=&level= | read | Postman (demo) |
