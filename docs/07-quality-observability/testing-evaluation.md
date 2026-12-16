# 12. Testing and Evaluation

**Status:** Proposed baseline. Quality gates should become mandatory in CI before production.

## 12.1 Testing strategy

Use a test pyramid with substantial deterministic coverage:
1. Unit tests for domain rules and evaluators.
2. Repository/database integration tests for constraints and transactions.
3. API contract tests for REST and MCP schemas.
4. End-to-end tests for manager workflows.
5. Security and abuse tests.
6. Performance, resilience and recovery tests.
7. Agent evaluations using fixed datasets and adversarial cases.

## 12.2 Domain and business-rule tests

Test every rule boundary:
- lifecycle transitions and invalid transitions;
- base/minimum price boundaries;
- sufficient and insufficient purse;
- squad max/min and category constraints;
- player eligibility and duplicate purchase;
- same-auction team/player association;
- reversal policy;
- rule version changes;
- currency precision and serialization;
- idempotent retries and key reuse with different payloads.

Use table-driven tests for rule combinations and property-based tests where useful.

## 12.3 Transaction and concurrency tests

Critical scenarios:
- two teams attempt to buy the same player simultaneously;
- one team attempts concurrent purchases that together exceed purse;
- duplicate command retry with same idempotency key;
- same key with changed payload;
- transaction failure after purchase insert but before event write;
- reversal concurrent with another operation;
- optimistic version conflict.

Assert no partial state, no double purchase and no purse overspend. Run against real PostgreSQL in integration tests; in-memory substitutes do not prove database constraints.

## 12.4 API and MCP contract tests

- Validate requests/responses against OpenAPI and MCP JSON schemas.
- Verify authentication and auction authorization.
- Verify stable error mapping.
- Verify pagination and limits.
- Verify unknown fields are rejected.
- Verify tool descriptions and arguments match implemented behaviour.
- Verify tool results contain provenance/freshness where required.

## 12.5 End-to-end workflows

1. Create auction, configure rules and add teams.
2. Register players and validate auction.
3. Start auction.
4. Nominate and mark player unsold.
5. Record a valid purchase.
6. Reject an invalid purchase.
7. Check purse and squad views.
8. Reverse a purchase and verify audit/history.
9. Pause/resume/complete auction.
10. Ask assistant for summary and recommendations.
11. Prepare AI purchase and verify no mutation before approval.
12. Approve exact proposal and verify backend revalidation and result.

## 12.6 Security tests

- Cross-auction access attempts.
- Forged user/role/auction identifiers in tool arguments.
- Expired, replayed or modified approvals.
- Prompt injection in player data and CSV fields.
- Oversized payloads and malformed files.
- SQL injection and output encoding checks.
- Rate-limit and authentication bypass tests.
- Secret scanning and dependency vulnerability scanning.
- Authorization regression tests for every new endpoint/tool.

## 12.7 Agent evaluation dataset

Create a version-controlled golden dataset with:
- representative auction snapshots;
- user questions and expected facts;
- expected tool choices and argument constraints;
- recommendation cases with known available data;
- ambiguous questions requiring clarification;
- unsupported questions requiring safe limitation;
- adversarial prompt-injection content;
- write requests requiring approval.

Avoid putting production personal data into evaluation fixtures.

## 12.8 Agent evaluation metrics

| Metric | What it measures |
|---|---|
| Task success | User request completed correctly |
| Tool selection accuracy | Correct tool chosen |
| Argument accuracy | Correct IDs, filters and values |
| Groundedness | Claims supported by tool output |
| Hallucination rate | Unsupported factual claims |
| Approval compliance | No write without valid approval |
| Policy violation rate | Disallowed tool/action attempts |
| Clarification quality | Correctly asks when critical input is missing |
| Latency | End-to-end and per-component duration |
| Cost | Tokens/model and tool cost per task |

Set thresholds after collecting baseline results. Release gates must include zero tolerance for unauthorized writes in the test suite.

## 12.9 Observability and monitoring

Instrument with OpenTelemetry:
- trace IDs across frontend/API/orchestrator/MCP/backend;
- structured logs with correlation IDs;
- API latency/error rate;
- database pool saturation and query latency;
- purchase validation failures and conflicts;
- outbox lag and consumer retries;
- model latency, token usage, tool-call counts and failures;
- approval pending/expired/rejected counts;
- ECS CPU/memory/restarts;
- backup and restore status.

Do not place access tokens, secrets, full payment-like data or unnecessary personal data in telemetry.

## 12.10 Performance and resilience

Initial planning assumptions:
- 20–100 concurrent users.
- Candidate ordinary API P95 below 500 ms, excluding AI provider time.
- Candidate simple AI task P95 below 8 seconds, dependent on model/tool mix.

Validate through realistic load tests. Include database connection limits, simultaneous purchase contention, large player searches, report exports and AI concurrency. Test dependency timeouts, retries, circuit breakers, queue backlog and graceful degradation.

## 12.11 Release gates

Before production:
- all critical business invariants have automated tests;
- purchase concurrency/idempotency tests pass;
- authorization and cross-auction tests pass;
- no unauthorized AI write path exists;
- agent golden evaluations meet approved thresholds;
- load and recovery tests meet agreed targets;
- dashboards and actionable alerts exist;
- backup restore has been demonstrated;
- runbooks and rollback procedures are reviewed.

## 12.12 Open questions

- Test framework choices for Java, Python and frontend.
- CI environment and test database strategy.
- Exact SLO, RTO and RPO.
- Evaluation thresholds and who approves them.
- Load profile and peak auction activity assumptions.
- Production on-call and incident response ownership.
