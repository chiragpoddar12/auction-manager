# 11. Security and Governance

**Status:** Proposed baseline; must be reviewed against actual deployment and data classification.

## 11.1 Security objectives

- Only authenticated and authorized users can access auctions.
- Every business operation is authorized by the domain backend.
- The model cannot grant itself privileges or bypass rules.
- AI writes require explicit manager approval.
- Critical operations are auditable and recoverable.
- Secrets and sensitive data are not exposed in prompts, logs or tool outputs.

## 11.2 Identity and authorization

- Cognito is the proposed identity provider.
- Validate JWT signature, issuer, audience/client, expiry and relevant claims.
- Map verified subject to internal user record.
- Initial role: `MANAGER`.
- Associate users with auctions through `auction_users`.
- Backend checks auction membership and permission for every request.
- Never accept user ID, role or authorization claims from model-generated tool arguments.
- Use separate service identities and least-privilege IAM roles for each ECS task.

## 11.3 Trust boundaries

1. Browser and user input.
2. Edge/API ingress.
3. Domain backend and database.
4. AI orchestrator and model provider.
5. MCP server and tool execution.
6. Imported files and external statistics.
7. Logs, traces and analytics systems.

Treat model output, imported content, player biographies and external data as untrusted. Validate at every boundary.

## 11.4 Threat model

| Threat | Mitigations |
|---|---|
| Prompt injection in player bio/import | Treat as data; delimit/label untrusted text; tool policy independent of prompt |
| Unauthorized cross-auction access | Backend authorization on every call; auction scope derived from verified identity |
| Model invents or changes arguments | Strict JSON schema, allowlist, server validation, approval hash |
| Overspend/double purchase | DB transaction, locks/version, unique constraints, idempotency |
| Replay of approval | Short expiry, one-time status transition, actor/action hash binding |
| Tool privilege escalation | Separate service identity, least privilege, protected commit path |
| SQL injection/arbitrary query | No model SQL access; parameterized backend queries |
| Malicious CSV | Size/type limits, parser hardening, formula injection protection on exports |
| Secret leakage | Secrets Manager, redaction, no credentials in prompts/logs |
| Denial of service/cost abuse | Rate limits, quotas, token/tool budgets, concurrency limits |
| Supply-chain compromise | Dependency scanning, pinned versions, signed build artifacts where feasible |
| Audit tampering | Restricted write permissions, append-only patterns and protected retention |

## 11.5 AI-specific controls

- Model may call only explicitly allowlisted tools.
- Tool schemas reject unexpected fields.
- Tool outputs are structured and bounded.
- Model does not receive raw secrets or unnecessary personal data.
- No arbitrary SQL, shell, filesystem or unrestricted network tools.
- Bedrock Guardrails may provide additional filtering but do not replace application validation.
- Backend independently validates every write.
- Human approval is mandatory for all AI-initiated state changes in the initial release.
- Approval must bind exact action arguments and expire.
- Imported content cannot override system/developer policy or tool authorization.

## 11.6 Data protection

- Minimize personal data collected about players and users.
- Define lawful basis, privacy notice and retention before production.
- Encrypt data in transit and at rest.
- Use KMS-managed encryption where appropriate.
- Store credentials in Secrets Manager.
- Define retention/deletion for AI conversations and traces.
- Avoid logging full prompts or responses by default if they contain personal or sensitive data.
- Restrict access to exports and generated reports.

## 11.7 Audit requirements

For critical events record:
- actor identity and service identity;
- action and resource;
- auction scope;
- timestamp;
- correlation ID;
- relevant before/after state or immutable event reference;
- approval request and action hash where applicable;
- result and reason for rejection/failure.

Audit record insertion for critical purchase actions should be in the same transaction as the business change. Protect audit data from ordinary update/delete operations.

## 11.8 Infrastructure controls

- Private subnets for database and internal services.
- Narrow security-group ingress/egress.
- IAM task roles rather than long-lived access keys.
- WAF and rate limiting for public ingress.
- KMS encryption and Secrets Manager.
- Container image/dependency scanning.
- Separate dev/test/prod accounts or environments where practical.
- Centralized, access-controlled logs and alerts.
- Backups and restore drills.

## 11.9 Governance

Maintain:
- model/provider inventory;
- model and prompt versions;
- tool inventory and owner;
- approval policy;
- evaluation results and release gates;
- incident and rollback procedures;
- data retention schedule;
- change log for rules and agent behaviour.

## 11.10 Open questions

- Data residency and AWS region.
- GDPR roles, lawful basis and privacy notice.
- Conversation retention period.
- Whether player statistics include licensed/third-party data.
- Security review owner and penetration-testing cadence.
- Incident response and production support model.
