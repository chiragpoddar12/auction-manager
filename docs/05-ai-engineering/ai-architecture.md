# 10. AI Architecture

**Status:** Proposed baseline; start with one Auction Assistant Agent.

## 10.1 Design objective

Build an agent-driven application that is useful and observable while keeping all authoritative business logic in deterministic backend services. The agent interprets intent, retrieves evidence, explains results and prepares proposed actions. It does not own auction state.

## 10.2 Initial agent

**Auction Assistant Agent** capabilities:
- answer auction and team questions;
- analyse squad composition;
- compare teams;
- recommend players using backend evidence;
- generate reports and summaries;
- prepare a proposed operation for manager review.

Do not split into multiple specialist agents until evaluation data shows a clear need. A single orchestrator with well-scoped tools is easier to debug and govern initially.

## 10.3 Orchestration flow

```mermaid
flowchart TD
    A[Authenticated user request] --> B[Resolve user and auction scope]
    B --> C[Load minimal context and policy]
    C --> D[Call model with allowlisted tools]
    D --> E{Tool requested?}
    E -- No --> J[Validate response and return]
    E -- Yes --> F[Validate tool schema and policy]
    F --> G[MCP tool]
    G --> H[Domain API authorization and execution]
    H --> I[Return structured result]
    I --> D
    J --> K[Persist trace and response]
```

For write preparation, insert a distinct approval state. Only the orchestration service may invoke the protected commit after approval verification.

## 10.4 Custom tool-use loop first

Implement a small, explicit tool-use loop to learn:
1. send user request, context and tool definitions to model;
2. inspect response for tool calls;
3. validate tool name and JSON schema;
4. apply policy and call MCP;
5. append structured tool result;
6. continue model turn within a strict iteration budget;
7. validate and return final response.

Later compare with Strands Agents SDK or another framework using the same golden evaluation set. Framework adoption should be evidence-based.

## 10.5 Provider abstraction

Define an internal `AIProvider` interface. Initial implementation uses Claude through Bedrock. Keep provider-specific request/response conversion isolated. Do not assume models have identical tool-use, context, latency or safety behaviour.

Verify current Bedrock model IDs, supported regions, quotas, request formats, pricing and service limits before deployment.

## 10.6 Context management

Three context classes:
- **Conversation context:** recent messages and compact summary.
- **Authoritative auction context:** fetched on demand from domain tools.
- **Execution context:** current tool calls, approval state, budget and correlation identifiers.

Do not place the entire database or stale auction snapshot in the prompt. Fetch facts needed for the current question. Mark data freshness and source. Apply context-window and token budgets.

## 10.7 Memory

Initial release:
- persist conversation history with a defined retention policy;
- maintain a compact conversation summary if useful;
- do not let the model create durable business facts or user preferences without explicit product policy;
- retrieve auction facts from backend each time rather than trusting model memory;
- separate conversation memory from authoritative domain records.

## 10.8 Recommendation architecture

1. Fetch team squad and current rule version.
2. Fetch available players and relevant statistics.
3. Apply deterministic eligibility filters.
4. Compute transparent scoring/ranking from configured criteria.
5. Return evidence, metric provenance and freshness.
6. Ask Claude to explain trade-offs and present uncertainty.
7. Never invent missing statistics or silently fill gaps.

Scoring weights and criteria must be visible/configurable and evaluated for usefulness.

## 10.9 Approval workflow

Suggested execution states:
`RECEIVED`, `PROCESSING`, `TOOL_EXECUTING`, `AWAITING_APPROVAL`, `APPROVED`, `REJECTED`, `EXPIRED`, `COMPLETED`, `FAILED`, `CANCELLED`.

Approval lifecycle:
- model prepares action;
- backend validates current feasibility;
- orchestrator stores canonical payload hash and expiry;
- UI shows action, target, price and impact;
- manager confirms or rejects;
- commit verifies same user, auction, action hash, expiry and idempotency;
- backend revalidates and commits transactionally.

## 10.10 Limits and failure handling

- Maximum model/tool iterations.
- Maximum tool calls per execution.
- Request timeout and per-tool timeout.
- Token and cost budget.
- Bounded retries for safe reads.
- No blind retry for uncertain write outcomes.
- Circuit breaker/backoff for provider/backend outages.
- Clear fallback response when AI is unavailable; manual domain workflows remain usable.

## 10.11 Observability

Record model/provider/version, prompt/template version, tool names and versions, latency, token usage, policy decisions, approval status and final outcome. Redact personal data and secrets. Correlate UI request, orchestration execution, MCP call and backend trace.

## 10.12 Governance and evaluations

Maintain versioned prompt/tool configurations and a golden test set. Evaluate:
- task completion;
- correct tool selection;
- argument accuracy;
- factual grounding;
- refusal/clarification behaviour;
- prompt injection resistance;
- approval enforcement;
- latency and cost.

Do not use model self-assessment as the only quality metric.
