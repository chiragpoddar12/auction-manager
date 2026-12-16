# Auction Manager

Engineering documentation baseline for **Auction Manager**, a cricket-first, configurable auction management platform designed so that the underlying auction engine can support additional sports later.

## Product baseline

- **Initial sport:** Cricket
- **Default currency:** EUR. Currency is configurable per auction.
- **Initial persona:** Auction Manager
- **Auction mode:** Manual. The manager records nominations, sold/unsold outcomes and final prices.
- **AI role:** Assist with analysis, recommendations, reporting and preparation of actions. The domain backend remains authoritative.
- **Initial scale assumption:** 20–100 concurrent users (a planning assumption, not a measured capacity claim).

## Documentation map

| # | Document | Purpose |
|---:|---|---|
| 1 | [Product vision](docs/01-product/product-vision.md) | Vision, goals, users, scope |
| 2 | [Product requirements](docs/01-product/product-requirements.md) | Functional and non-functional requirements |
| 3 | [Business rules](docs/02-domain/business-rules.md) | Auction lifecycle and invariant rules |
| 4 | [Domain model](docs/02-domain/domain-model.md) | Concepts, entities and relationships |
| 5 | [Database design](docs/02-domain/database-design.md) | Persistence, constraints and transaction design |
| 6 | [System architecture](docs/03-architecture/system-architecture.md) | Logical and deployment architecture |
| 7 | [Architecture decisions](docs/03-architecture/architecture-decisions.md) | ADR register and decision records |
| 8 | [API specification](docs/04-api/api-specification.md) | REST conventions and initial endpoint contract |
| 9 | [MCP specification](docs/04-api/mcp-specification.md) | AI tool and resource contract |
| 10 | [AI architecture](docs/05-ai-engineering/ai-architecture.md) | Agent, orchestration, context and evaluations |
| 11 | [Security and governance](docs/06-security-governance/security-governance.md) | Threat model, controls and governance |
| 12 | [Testing and evaluation](docs/07-quality-observability/testing-evaluation.md) | Software quality and agent evaluation strategy |

## Status and decision discipline

This pack is a **proposed baseline for review**, not evidence that the architecture has been implemented or production-approved. Each major decision is labelled:
- **Baseline proposal** — recommended starting point.
- **Needs validation** — requires a spike, stakeholder decision or measurement.
- **Approved** — only after the project owner explicitly accepts it.

Do not silently treat a proposal as approved. Record changes in the relevant document and update the ADR register.

## Traceability

Use stable IDs and connect requirements to rules, APIs, persistence and tests. Example:

`AO-005` purchase recording → `BR-PURCHASE-001` purchase invariants → `POST /api/v1/auctions/{auctionId}/purchases` → `player_purchases` → purchase transaction integration tests → `prepare_player_purchase` / approval-gated commit workflow.

## Suggested repository layout

```text
auction-manager/
├── README.md
├── docs/
│   ├── 01-product/
│   ├── 02-domain/
│   ├── 03-architecture/
│   ├── 04-api/
│   ├── 05-ai-engineering/
│   ├── 06-security-governance/
│   └── 07-quality-observability/
├── backend/
├── ai-orchestrator/
├── mcp-server/
├── frontend/
├── infrastructure/
└── tests/
```

## How to maintain these documents

1. Review and approve the product and domain invariants before implementing persistence.
2. Update the API and MCP contracts before changing consumers.
3. Add an ADR for material architectural changes.
4. Keep requirements traceable to automated tests.
5. Update docs in the same pull request as behaviour-changing code.
6. Mark unresolved assumptions explicitly rather than filling gaps with invented rules.

## Initial open questions

- Exact cricket format(s) and whether a single auction can mix formats.
- Whether one auction can have multiple manager accounts or concurrent operator sessions.
- Whether nomination order, player sets and tie/withdrawal handling need formal workflows.
- Whether historical auction imports are required for the first release.
- Whether reports need PDF generation in the first release.
- Hosting region, data residency and operational ownership.
- Final service boundaries and whether a separate AI database is justified at MVP scale.
