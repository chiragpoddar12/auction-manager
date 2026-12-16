# 2. Product Requirements

**Status:** Proposed baseline  
**Requirement IDs:** Stable identifiers; preserve them when wording changes materially.

## 2.1 Personas

| Persona | MVP | Responsibilities |
|---|---|---|
| Auction Manager | Yes | Configure, operate, review and report on auctions |
| Viewer | No | Potential future read-only access |
| Team Owner | No | Potential future team-specific access |

## 2.2 Functional requirements

### Auction management (AU)

| ID | Requirement | Priority |
|---|---|---|
| AU-001 | Create an auction with name, sport, season and currency | Must |
| AU-002 | Configure auction purse, squad limits, player eligibility and base-price policy | Must |
| AU-003 | Maintain versioned auction rules | Must |
| AU-004 | Add, update and remove participating teams while permitted by lifecycle rules | Must |
| AU-005 | Register players in an auction with auction-specific base price and eligibility | Must |
| AU-006 | Validate auction configuration before it can start | Must |
| AU-007 | Support lifecycle transitions: draft, ready, in progress, paused, completed, cancelled | Must |
| AU-008 | Record lifecycle events and relevant user actions | Must |
| AU-009 | Prevent unapproved rule changes after the auction starts; require explicit amendment workflow | Must |

### Team management (TM)

| ID | Requirement | Priority |
|---|---|---|
| TM-001 | Maintain reusable team master records | Must |
| TM-002 | Add teams to a specific auction | Must |
| TM-003 | Configure each participating team's initial purse | Must |
| TM-004 | Display confirmed spend and remaining purse | Must |
| TM-005 | Display squad and player details | Must |
| TM-006 | Display role/category/nationality composition where data exists | Should |
| TM-007 | Compare teams using consistent auction data | Should |
| TM-008 | Reconcile purse projections against confirmed purchase records | Must |

### Player management (PL)

| ID | Requirement | Priority |
|---|---|---|
| PL-001 | Maintain a central player master reusable across auctions | Must |
| PL-002 | Maintain cricket-specific player profile information separately from generic identity | Must |
| PL-003 | Support roles and relevant classifications | Must |
| PL-004 | Register a player in an auction with an auction-specific base price | Must |
| PL-005 | Search and filter players by supported attributes | Must |
| PL-006 | Record player statistics with metric, season/competition, source and update metadata | Should |
| PL-007 | Support controlled CSV import with validation and error reporting | Should |
| PL-008 | Preserve provenance and update history for imported or manually entered data | Must |

### Auction operations (AO)

| ID | Requirement | Priority |
|---|---|---|
| AO-001 | Nominate an eligible player | Must |
| AO-002 | Record a player as sold to an auction team at a final price | Must |
| AO-003 | Record a player as unsold | Must |
| AO-004 | Enforce purse, eligibility, roster and lifecycle rules | Must |
| AO-005 | Record purchase atomically with audit and event records | Must |
| AO-006 | Prevent duplicate active purchases for the same auction player | Must |
| AO-007 | Display current auction status and event timeline | Must |
| AO-008 | Pause and resume an auction | Must |
| AO-009 | Complete or cancel an auction subject to lifecycle policy | Must |
| AO-010 | Reverse an erroneous purchase without deleting history | Must |
| AO-011 | Support idempotent commands and concurrency conflict detection | Must |

### AI assistant (AI)

| ID | Requirement | Priority |
|---|---|---|
| AI-001 | Answer natural-language questions about an authorized auction | Must |
| AI-002 | Retrieve live auction facts through approved tools | Must |
| AI-003 | Explain team purse, squad and player-pool information | Must |
| AI-004 | Produce recommendations grounded in retrieved data and configured rules | Should |
| AI-005 | Generate summaries and reports from authoritative data | Should |
| AI-006 | Prepare a proposed state-changing action without committing it | Must |
| AI-007 | Require explicit manager approval before any state-changing action | Must |
| AI-008 | Revalidate all business rules at commit time | Must |
| AI-009 | Explain uncertainty, missing data and unsupported requests | Must |
| AI-010 | Record model, prompt/version, tool calls, approvals and outcomes for audit/evaluation | Must |

## 2.3 Core non-functional requirements

| ID | Requirement | Initial target / policy |
|---|---|---|
| NFR-001 | Security | Least privilege, authenticated APIs, server-side authorization |
| NFR-002 | Consistency | Critical purchase operation is atomic and transactionally consistent |
| NFR-003 | Auditability | Critical operations have immutable or append-only audit history |
| NFR-004 | Availability | Define production SLO after hosting and operational model are confirmed |
| NFR-005 | Scale | Design for 20–100 concurrent users; validate through load tests |
| NFR-006 | API latency | Candidate target: ordinary read/write API P95 <500 ms, excluding external AI/model latency |
| NFR-007 | AI responsiveness | Candidate target: simple assistant task P95 <8 seconds; validate by model and tool mix |
| NFR-008 | Recovery | Define RTO/RPO after business impact and cost review |
| NFR-009 | Accessibility | Follow WCAG 2.2 AA as a design target |
| NFR-010 | Maintainability | Modular domain boundaries, automated tests, documented contracts |
| NFR-011 | Observability | Correlated logs, metrics and distributed traces |
| NFR-012 | Data integrity | Exact monetary representation; no floating-point currency calculations |

Targets are planning proposals, not service guarantees.

## 2.4 Data requirements

- Store timestamps as timezone-aware UTC values.
- Store money in integer minor units or exact numeric representation, never binary floating point.
- Store currency code and currency exponent with the auction.
- Keep reusable master data separate from auction-specific registration and state.
- Keep source and freshness metadata for statistics.
- Treat imported text and statistics as untrusted data.
- Retain purchase and reversal history.

## 2.5 Acceptance criteria examples

**AO-005 — Record purchase**
- Given an in-progress auction and an available eligible player,
- when the manager records a purchase for a participating team,
- then the backend validates all rules and commits purchase, purse projection, player status, audit and outbox event atomically.
- If any validation or persistence step fails, no partial purchase is visible.

**AI-007 — Approval**
- Given an AI-prepared purchase proposal,
- when no valid manager approval exists,
- then the system must not execute the purchase.
- Approval must bind to the exact action and arguments and expire after a configured period.

## 2.6 Traceability convention

Maintain a traceability matrix in the repository as implementation begins:

`Requirement ID → Business Rule ID → API operation → domain entity/table → automated test → MCP tool (if applicable)`.

## 2.7 Open questions

- Confirm supported cricket formats and their rule packs.
- Confirm whether multiple manager accounts can act concurrently in the first release.
- Define player withdrawal, tie, nomination timeout and auction close procedures.
- Define CSV schema and import duplicate-matching policy.
- Confirm report formats and export retention.
