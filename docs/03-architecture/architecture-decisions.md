# 7. Architecture Decisions

**Status:** ADR register and proposed decisions. No item is marked Approved until the project owner confirms it.

## 7.1 ADR status convention

- **Proposed:** Recommended baseline awaiting review.
- **Accepted:** Explicitly approved by the project owner.
- **Superseded:** Replaced by a later ADR.
- **Rejected:** Considered and not selected.

## 7.2 ADR register

| ADR | Decision | Status |
|---|---|---|
| ADR-001 | Modular monolith for domain backend | Proposed |
| ADR-002 | Separate Python AI orchestration service | Proposed |
| ADR-003 | MCP as agent-to-capability integration boundary | Proposed |
| ADR-004 | PostgreSQL as authoritative domain database | Proposed |
| ADR-005 | Claude via Amazon Bedrock as initial model provider | Proposed |
| ADR-006 | ECS Fargate as initial compute platform | Proposed |
| ADR-007 | Human approval for all AI-initiated writes | Proposed |
| ADR-008 | OpenTelemetry instrumentation | Proposed |
| ADR-009 | Terraform for infrastructure as code | Proposed |
| ADR-010 | Transactional outbox for reliable event publication | Proposed |
| ADR-011 | Generic auction engine with cricket-first configuration | Proposed |
| ADR-012 | Central reusable player master | Proposed |
| ADR-013 | Sport-specific player profiles | Proposed |
| ADR-014 | Statistic definition catalogue | Proposed |
| ADR-015 | Versioned declarative JSONB auction rules | Proposed |
| ADR-016 | Typed modular rule evaluators | Proposed |
| ADR-017 | Exact minor-unit monetary storage | Proposed |
| ADR-018 | Purchase ledger and reversal records | Proposed |
| ADR-019 | Business-capability MCP tools | Proposed |
| ADR-020 | Approval-gated agent writes | Proposed |
| ADR-021 | Outbox for domain events | Proposed |
| ADR-022 | OpenAPI as REST contract | Proposed |

## 7.3 Decision records

### ADR-001 — Modular monolith for domain backend
**Context:** Domain modules share strong transactional invariants, especially purchases and purse updates.  
**Decision:** Start with a modular monolith in Java/Spring Boot.  
**Alternatives:** Microservice per domain; serverless function per operation.  
**Rationale:** Lower operational complexity and simpler transactions while preserving logical boundaries.  
**Consequences:** Enforce module boundaries in code; extract services only when independent scaling, ownership or deployment needs justify it.

### ADR-002 — Separate Python AI orchestration
**Context:** User wants hands-on agent engineering and MCP/model integration, while core domain skills are Java.  
**Decision:** Use Python/FastAPI for orchestration, Java for authoritative domain logic.  
**Alternatives:** Implement all in Java; put model calls in frontend.  
**Rationale:** Clear learning boundary and mature AI ecosystem; keeps model concerns out of domain core.  
**Consequences:** Operate another service and maintain cross-language contracts.

### ADR-003 — MCP boundary
**Decision:** Expose business-capability tools through an MCP server that calls domain APIs.  
**Alternatives:** Model calls REST directly; direct database tools.  
**Rationale:** Reusable tool contract and separation of agent from backend implementation.  
**Consequences:** MCP is not an authorization substitute; identity and permissions must propagate securely.

### ADR-004 — PostgreSQL
**Decision:** Use PostgreSQL as the authoritative relational store.  
**Rationale:** Transactions, constraints, JSONB and relational integrity fit auction state.  
**Consequences:** Schema migrations, query tuning and backup/restore discipline required.

### ADR-005 — Claude via Bedrock
**Decision:** Begin with Claude through Bedrock, behind an application provider interface.  
**Alternatives:** Direct provider API; other hosted/open models.  
**Rationale:** AWS integration and ability to compare models later.  
**Consequences:** Model availability, region, quotas, pricing and feature support must be verified before deployment.

### ADR-006 — ECS Fargate
**Decision:** Use ECS Fargate for initial container workloads.  
**Alternatives:** EKS, EC2, Lambda-only.  
**Rationale:** Container deployment without operating Kubernetes.  
**Consequences:** Cost, networking, task sizing and deployment topology require validation.

### ADR-007 — Human approval for AI writes
**Decision:** All AI-prepared state changes require explicit manager approval.  
**Rationale:** Auction operations are consequential and model output is probabilistic.  
**Consequences:** Approval state, expiry, action hash, identity and commit-time revalidation are required.

### ADR-008 — OpenTelemetry
**Decision:** Instrument services with OpenTelemetry-compatible traces, metrics and logs.  
**Rationale:** Correlation across UI/API/orchestrator/MCP/model calls.  
**Consequences:** Control sensitive attributes and telemetry cost.

### ADR-009 — Terraform
**Decision:** Manage cloud infrastructure as code using Terraform.  
**Consequences:** State security, review, environment isolation and drift detection must be designed.

### ADR-010 / ADR-021 — Transactional outbox
**Decision:** Persist domain changes and outbox events in one database transaction; publish asynchronously.  
**Rationale:** Avoid dual-write inconsistency.  
**Consequences:** Consumers must be idempotent; outbox cleanup and retries need operations.

### ADR-011 — Generic auction engine, cricket-first
**Decision:** Keep lifecycle and purchase mechanics sport-neutral; express sport differences through profile data and validated rule configuration.  
**Consequence:** Avoid premature universal abstractions; add new sport support only with real requirements and tests.

### ADR-012 / ADR-013 — Central player master and sport profiles
**Decision:** Reuse player identity across auctions and sports; store sport-specific attributes in profiles.  
**Consequence:** Identity matching and duplicate resolution need an explicit policy.

### ADR-014 — Statistic definition catalogue
**Decision:** Define metrics by sport and persist typed observations with provenance.  
**Consequence:** Metric type/unit validation and query indexing are required.

### ADR-015 / ADR-016 — Versioned declarative rules and typed evaluators
**Decision:** Store schema-validated immutable rule versions; evaluate through typed application components.  
**Rejected:** Executable scripts or arbitrary user-supplied expressions.  
**Consequence:** Rule schema evolution needs migration/version compatibility.

### ADR-017 — Minor-unit currency
**Decision:** Store exact monetary amounts in minor units and keep currency code/exponent.  
**Consequence:** JSON serializes large amounts as strings to avoid JavaScript integer precision loss.

### ADR-018 — Purchase ledger and reversals
**Decision:** Record purchases as business transactions and corrections as reversals.  
**Consequence:** Historical facts remain auditable; projections are reconciled to ledger.

### ADR-019 — Business-capability MCP tools
**Decision:** Tools represent tasks such as `get_team_purse` and `recommend_players`, not every REST endpoint.  
**Consequence:** Tool descriptions/schemas require versioning and evaluation.

### ADR-020 — Approval-gated writes
**Decision:** Preparation and commit are distinct. The commit tool is not freely available to model selection; orchestration invokes it only after authenticated approval.  
**Consequence:** Approval binds exact payload hash, user, auction, expiry and idempotency key.

### ADR-022 — OpenAPI contract
**Decision:** Maintain OpenAPI as the REST contract and use it to support client generation/contract tests where useful.  
**Consequence:** Review contract changes as API compatibility changes.

## 7.4 ADR template

For future decisions, include: ID, title, status, date, context, decision drivers, options considered, decision, consequences, security impact, operational impact, validation plan and related requirements.
