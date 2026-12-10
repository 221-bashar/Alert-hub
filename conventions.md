# Code conventions

Rules every service follows, so all 12 look like one project. Reviewers check these.
If a rule doesn't fit a case, ask in the group chat and write the decision in `docs/decisions.md`.

## 1. Language

Code, comments, commit messages, PR descriptions and API texts are in **English**.

## 2. Java naming

| What | Style | Example |
|---|---|---|
| Classes, interfaces, records, enums | PascalCase, a noun | `ActionService`, `MetricResponse` |
| Methods | camelCase, starts with a verb | `findById`, `createAction`, `isDue` |
| Variables, fields, parameters | camelCase, a full word | `threshold`, `timeFrameHours` (not `th`, `tfh`) |
| Booleans | `is` / `has` / `can` + adjective | `isEnabled`, `hasPermission` |
| Constants | UPPER_SNAKE_CASE | `MAX_RETRIES`, `KafkaTopics.JOBS` |
| Enum values | UPPER_SNAKE_CASE | `ActionType.EMAIL`, `Label.HELP_WANTED` |
| Packages | lowercase, no `_` | `com.mst.alerthub.action.service` |

One exception: `Permission` values are camelCase (`createAction`) because they must match the spec's role table.

### Class name suffixes

| Kind | Suffix | Example |
|---|---|---|
| REST controller | `Controller` | `ActionController` |
| Business logic | `Service` | `ActionService` |
| Spring Data repository | `Repository` | `ActionRepository` |
| JPA entity | none | `Action`, `Metric` |
| Request / response DTO | `Request` / `Response` | `CreateActionRequest`, `ActionResponse` |
| Entity <-> DTO conversion | `Mapper` | `ActionMapper` |
| Feign client | `Client` | `MetricClient`, `LoaderClient` |
| Kafka listener / sender | `Consumer` / `Producer` | `JobConsumer`, `NotificationProducer` |
| Spring configuration | `Config` | `KafkaConfig`, `SecurityConfig` |
| Exception | `Exception` | `ActionNotFoundException` |
| Error handler | `GlobalExceptionHandler` | one per service |
| Unit test | class name + `Test` | `ActionServiceTest` |

## 3. Packages inside every service

All under the service's base package, e.g. `com.mst.alerthub.action`, next to the `...Application` class:

```
controller/   REST endpoints only: read the request, call the service, return a DTO
service/      business logic and @Transactional
repository/   Spring Data interfaces
entity/       JPA entities
dto/          request and response classes
mapper/       entity <-> DTO
exception/    custom exceptions + GlobalExceptionHandler
config/       @Configuration classes
client/       Feign clients (only services that call others)
kafka/        consumers and producers (only services that use Kafka)
```

Create only the packages your service needs.

## 4. Layers

- Calls go **Controller -> Service -> Repository**. A controller never uses a repository directly.
- Controllers **never return entities**. They return DTOs, so the database shape can change without breaking the API.
- Business rules live in the **service**, not the controller.
- Use **constructor injection**: `private final` fields + Lombok `@RequiredArgsConstructor`. No `@Autowired` on fields.
- DTOs are Java **records** where possible. Validate requests with annotations (`@NotBlank`, `@Min`) and `@Valid` in the controller.

## 5. REST API

- Paths use **plural nouns**: `/actions`, `/actions/{id}`, `/metrics`.
- Multi-word path parts use **kebab-case**: `/actions/{id}/last-run`, `/developer/{id}/task-amount`.
- JSON fields are **camelCase**: `timeFrameHours`, `runOnTime`.
- IDs are `Long`.
- Status codes:

| Code | When |
|---|---|
| 200 OK | read or update succeeded |
| 201 Created | something new was created (POST) |
| 204 No Content | delete succeeded |
| 400 Bad Request | validation failed |
| 401 Unauthorized | no token or bad token |
| 403 Forbidden | logged in, but missing the permission |
| 404 Not Found | the ID doesn't exist (or is soft-deleted) |
| 409 Conflict | duplicate, e.g. a username that already exists |

- Every error body is the shared `ErrorResponse` from `common-shared`. Never return a stack trace.
- Every endpoint has a Swagger `@Operation(summary = "...")`, and every controller a `@Tag`.

## 6. Database

- Entity fields are camelCase in Java. Spring Boot turns them into **snake_case** columns automatically
  (`timeFrameHours` -> `time_frame_hours`). Don't fight it with `@Column(name=...)` unless the spec needs a specific name.
- Each service owns its tables. **Never read another service's tables**: call its API instead.
- Soft delete is a boolean field `deleted`, and every query for lists excludes deleted rows.
- `ddl-auto: update` is fine for development. Never `create-drop` on shared data.

## 7. Kafka

- Topic names only from `KafkaTopics` constants. Message classes only from `common-shared`.
- Consumer `groupId` = the service name, e.g. `processor-service`.
- A consumer must not crash on one bad message: catch, log at ERROR, send a `LogMessage`, and continue.

## 8. Configuration and secrets

- Settings go in `application.yml`. Anything secret or machine-specific is an environment variable:
  `${MAIL_PASSWORD}`, `${JWT_SECRET}`, `${DB_URL}`. The list is in `.env.example`.
- No hard-coded `localhost` URLs or ports in Java code.
- Never commit `.env`, passwords, tokens or API keys.

## 9. Logging

- Use Lombok `@Slf4j` and `log.info(...)`. Never `System.out.println`.
- Use placeholders, not string concatenation: `log.info("Action {} triggered", actionId)`.
- Levels: `ERROR` = something failed, `WARN` = unexpected but handled, `INFO` = important events, `DEBUG` = details.
- Never log passwords, tokens or full phone numbers.

## 10. Exceptions

- Custom exceptions extend `RuntimeException` and say what's wrong: `new ActionNotFoundException(id)`.
- One `GlobalExceptionHandler` (`@RestControllerAdvice`) per service turns them into `ErrorResponse` with the right status.
- Don't catch an exception just to ignore it.

## 11. Tests

- JUnit 5 + Mockito, service layer first: `@ExtendWith(MockitoExtension.class)`, `@Mock` the repository and clients, `@InjectMocks` the service.
- Test method names say what happens: `createAction_whenMetricMissing_throwsNotFound()`.
- Inside a test: **given** (set up), **when** (call), **then** (assert). Leave a blank line between them.
- At least one success test and one failure test per public service method.

## 12. Lombok

- Entities: `@Getter`, `@Setter`, `@NoArgsConstructor`. **Not `@Data`**: its `equals`/`hashCode` causes bugs with JPA.
- DTOs: records, so no Lombok is needed.
- Services: `@RequiredArgsConstructor` and `@Slf4j`.

## 13. Formatting (prevents merge conflicts)

- 4 spaces, LF line endings, UTF-8: `.editorconfig` sets this for IntelliJ.
- Before committing: **Code -> Reformat File** and **Code -> Optimize Imports** on the files you changed only. Never reformat a whole module.
- No wildcard imports. In IntelliJ: Settings -> Editor -> Code Style -> Java -> Imports ->
  set "Class count to use import with '*'" and "Names count to use static import with '*'" to 99.
- Delete unused code and commented-out code before opening a PR.

## 14. Git

Branch names, commit messages and the pull request flow are in [CONTRIBUTING.md](../CONTRIBUTING.md).
