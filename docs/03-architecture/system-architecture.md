# 6. System Architecture

**Status:** Proposed baseline. Validate with implementation spikes and operational constraints.

## 6.1 Architecture overview

Start with a modular domain backend and a separately deployable AI orchestration service. Keep MCP as a capability boundary between the agent and business APIs. Avoid premature microservices for each domain module.

```mermaid
flowchart TB
    U[Manager] --> FE[React + TypeScript UI]
    FE --> EDGE[CloudFront / WAF / ALB or API Gateway]
    EDGE --> API[Java Spring Boot Domain API]
    API --> DB[(PostgreSQL)]
    API --> CACHE[(Redis - optional)]
    API --> OUTBOX[Transactional Outbox]
    OUTBOX --> BUS[EventBridge / SQS]
    BUS --> WORKERS[Async Workers]
    FE --> AI[Python FastAPI AI Orchestrator]
    AI --> MODEL[Claude on Amazon Bedrock]
    AI --> MCP[MCP Server]
    MCP --> API
    API --> S3[(S3 imports / exports)]
    API --> OBS[OpenTelemetry / CloudWatch]
    AI --> OBS
```

## 6.2 Components

### Frontend
- React + TypeScript.
- Material UI is the initial component-library proposal.
- Cognito authentication integration.
- Calls domain APIs for all authoritative state.
- Calls AI orchestration API for assistant interactions.
- Displays approval details and requires explicit confirmation.

### Domain backend
- Java 21 + Spring Boot.
- Modular monolith with modules for identity/access, master data, auction management, operations, analytics and reporting.
- Owns validation, authorization, transactions and business invariants.
- Exposes REST APIs.
- Does not delegate business-rule enforcement to the model or MCP layer.

### AI orchestration
- Python + FastAPI.
- One Auction Assistant Agent initially.
- Implements bounded tool-use loop, policy checks, context assembly, approval workflow and provider abstraction.
- Claude through Bedrock is the initial model provider.
- Keep the orchestration service stateless where practical; persist conversation/execution state.

### MCP server
- Python MCP SDK.
- Exposes business-oriented tools/resources over domain APIs.
- No direct database access.
- Local stdio for development; authenticated remote Streamable HTTP for deployment.
- Tool allowlist and delegated user/auction scope.

### Data and asynchronous processing
- PostgreSQL for authoritative domain state.
- Redis/ElastiCache only when measured need justifies it.
- SQS/EventBridge for asynchronous work and integrations.
- Transactional outbox prevents losing events between database commit and message publication.
- S3 for controlled imports, exports and generated reports.

## 6.3 Technology baseline

| Concern | Proposal |
|---|---|
| UI | React + TypeScript |
| Domain API | Java 21, Spring Boot |
| AI orchestration | Python, FastAPI |
| Model | Claude via Amazon Bedrock |
| Agent integration | MCP |
| Database | PostgreSQL / Amazon RDS |
| Cache | Redis / ElastiCache, optional |
| Identity | Amazon Cognito |
| Compute | ECS Fargate |
| Edge | CloudFront + WAF; ALB or API Gateway based on API needs |
| Async | SQS + EventBridge |
| Object storage | S3 |
| IaC | Terraform |
| CI/CD | GitHub Actions |
| Observability | OpenTelemetry + CloudWatch; trace backend to be selected |

## 6.4 Request flows

### Standard domain request
1. User authenticates through Cognito.
2. UI sends JWT to edge/API.
3. Backend validates token and auction-level authorization.
4. Domain service validates and accesses PostgreSQL.
5. Response includes correlation metadata and stable error contract.

### AI read request
1. User sends question with conversation and auction context.
2. Orchestrator verifies identity/context and loads minimal required state.
3. Model selects from allowlisted tools.
4. MCP validates schema and calls domain API with delegated identity.
5. Backend independently authorizes and returns data.
6. Model summarizes retrieved evidence and identifies freshness/limitations.

### AI write request
1. Model proposes an action through a preparation tool.
2. Orchestrator presents exact action, target, arguments and consequences.
3. Manager explicitly approves.
4. Orchestrator verifies approval identity, action hash and expiry.
5. Backend revalidates all business rules and commits idempotently.
6. Audit and event records are persisted.
7. UI displays authoritative result.

## 6.5 Deployment proposal

- ECS Fargate services for domain API, AI orchestrator, MCP server and background workers.
- Separate task roles and security groups per service.
- PostgreSQL in private subnets.
- Private service-to-service traffic where possible.
- ALB for application services; API Gateway may be used if API management requirements justify it.
- CloudFront/WAF for public web entry.
- S3 for static frontend hosting and artifacts.
- Secrets Manager and KMS for secrets/encryption.
- Multi-AZ database deployment as baseline.
- Cross-region disaster recovery is a later cost/complexity decision, not assumed for MVP.

## 6.6 Availability and resilience

Do not claim 99.99% availability or regional-outage survival without an architecture, budget and tested operational plan. Define SLO, RTO and RPO with the business owner. Begin with Multi-AZ resilience, tested backups and restore procedures; assess cross-region replication/failover if required.

## 6.7 Scaling principles

- Scale stateless ECS services horizontally.
- Use connection pooling and database connection budgets.
- Paginate large queries.
- Add Redis only for demonstrated hot reads, with invalidation/freshness strategy.
- Use asynchronous processing for imports and report generation.
- Bound AI concurrency, model token budgets and tool-call count.
- Load test database contention and purchase transaction paths.

## 6.8 Open decisions

- ALB-only versus API Gateway in front of APIs.
- Whether AI and MCP need independent ECS services at MVP or can share deployment initially.
- Whether separate AI database is justified.
- Bedrock model/region and model fallback strategy.
- Observability backend and retention/cost limits.
- Disaster recovery objectives and cross-region design.
