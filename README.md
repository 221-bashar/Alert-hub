# Alert Hub

A microservices system that reads task data from GitHub, Jira and ClickUp, checks managers' alert rules
every 30 minutes, and sends an email or SMS when a rule is met. MST course project, 2026.

- Architecture: [docs/architecture.md](docs/architecture.md)
- API contracts, ports and Kafka topics: [docs/api-contracts.md](docs/api-contracts.md)
- Decisions and why we made them: [docs/decisions.md](docs/decisions.md)
- How we work (branches, reviews, conflicts): [CONTRIBUTING.md](CONTRIBUTING.md)

## Team

| Owner | Services |
|---|---|
| Bashar | common-shared, User, Security, Gateway, Eureka, CI |
| Member B | Loader, Evaluation, Logger, Docker + Minikube |
| Member C | Metric, Action, Processor, Email sender, SMS sender, Postman collection |

## Services

| Service | Port | What it does |
|---|---|---|
| gateway-service | 8080 | Single entry point; routes requests and checks the JWT |
| discovery-service | 8761 | Eureka server |
| user-service | 8081 | Users, roles and permissions |
| security-service | 8082 | Login and JWT validation |
| loader-service | 8083 | Reads the CSV files into `platformInformation` |
| metric-service | 8084 | Metric rules: label, threshold, time window |
| action-service | 8085 | Actions, conditions, 30-minute scheduler |
| processor-service | 8086 | Checks conditions, sends notifications |
| email-sender-service | 8087 | Sends emails from the `email` topic |
| sms-sender-service | 8088 | Sends SMS from the `sms` topic |
| evaluation-service | 8089 | Developer reports for managers |
| logger-service | 8090 | Saves logs from the `logs` topic to MongoDB |

`common-shared` holds the enums (labels, permissions...), the Kafka message classes, the topic names and the
`ErrorResponse` format. Every service depends on it.

## Run it locally

Needs Java 21, Maven, Docker Desktop.

```bash
git clone <this repo>
cd alert-hub
cp .env.example .env              # fill in your own values
docker compose up -d              # Kafka, PostgreSQL, MongoDB
mvn clean install                 # builds every module
```

Then run each service from IntelliJ, or with `mvn -pl loader-service spring-boot:run`.
Swagger UI for a service: `http://localhost:<port>/swagger-ui.html`.

## Data

`data/` holds the CSV files the Loader reads (read-only). Real column names, which differ from the spec PDF:
ClickUp's sprint column is `currant_sprint`, and GitHub's developer column is `developer_id`.
