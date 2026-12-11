# Architecture

GitHub renders this diagram automatically. Solid arrows = HTTP / OpenFeign, thick arrows = Kafka.

```mermaid
flowchart LR
    client([Postman]) --> gw[API Gateway]
    gw -.->|service lookup| disc[(Eureka)]

    gw --> user[User]
    gw --> metric[Metric]
    gw --> action["Action + Scheduler"]
    gw --> loader[Loader]
    gw --> evaluation[Evaluation]
    gw --> logger[Logger]
    user --- security[Security]

    files[/"CSV files: GitHub, Jira, ClickUp"/] --> loader

    subgraph kafka [Kafka]
        tJobs[[jobs]]
        tEmail[[email]]
        tSms[[sms]]
        tLogs[[logs]]
    end

    action ==> tJobs ==> processor[Processor]
    action -->|Feign| metric
    processor -->|Feign| action
    processor -->|Feign| metric
    processor -->|Feign| loader
    processor ==> tEmail
    processor ==> tSms
    processor ==> tLogs
    evaluation -->|Feign| loader
    evaluation -->|Feign| user
    evaluation ==> tEmail
    tEmail ==> email[Email sender]
    tSms ==> sms[SMS sender]
    email ==> tLogs
    sms ==> tLogs
    tLogs ==> logger

    loader --- dbL[("SQL: platformInformation")]
    user --- dbU[("SQL: users, role, user_role")]
    metric --- dbM[("SQL: metric")]
    action --- dbA[("SQL: action")]
    logger --- dbLog[("MongoDB: logs")]
```

## Owners

| Owner | Services |
|---|---|
| Bashar | common-shared, User, Security, Gateway, Eureka, CI |
| Member B | Loader, Evaluation, Logger, Docker + Minikube |
| Member C | Metric, Action, Processor, Email, SMS, Postman collection |
