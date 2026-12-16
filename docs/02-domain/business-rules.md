# 3. Business Rules

**Status:** Proposed baseline. All sport/auction-specific numerical limits must be configured or confirmed; examples below are illustrative, not official league rules.

## 3.1 Auction lifecycle

Proposed states:
- `DRAFT`
- `READY`
- `IN_PROGRESS`
- `PAUSED`
- `COMPLETED`
- `CANCELLED`

Allowed transitions:

| From | To | Preconditions |
|---|---|---|
| DRAFT | READY | Required configuration and participants validate |
| READY | IN_PROGRESS | Manager starts auction |
| READY | CANCELLED | Manager cancels |
| IN_PROGRESS | PAUSED | Manager pauses |
| PAUSED | IN_PROGRESS | Manager resumes |
| IN_PROGRESS | COMPLETED | Completion criteria satisfied |
| IN_PROGRESS / PAUSED | CANCELLED | Cancellation policy permits |

No transition out of `COMPLETED` is allowed in the initial model. Corrections to completed auctions require a separately designed administrative amendment process. Every transition emits an auditable event.

## 3.2 Player lifecycle within an auction

Illustrative states:
- `REGISTERED`
- `AVAILABLE`
- `NOMINATED`
- `SOLD`
- `UNSOLD`
- `WITHDRAWN`

Only eligible and available players can be nominated. A nominated player can be marked sold or unsold. Withdrawal policy and re-entry policy must be explicitly configured. Do not infer re-entry behaviour from status names.

## 3.3 Purchase invariants — BR-PURCHASE

**BR-PURCHASE-001 — Auction state:** A purchase can be committed only while the auction is `IN_PROGRESS`.

**BR-PURCHASE-002 — Player eligibility:** The auction player must belong to the same auction, be eligible and be in a purchasable state.

**BR-PURCHASE-003 — Team participation:** The buying team must be an active participant in the same auction.

**BR-PURCHASE-004 — Price:** Final price must be valid, non-negative, and meet the auction's configured minimum/base-price policy. Exact policy must be selected for each auction.

**BR-PURCHASE-005 — Purse:** The team's remaining purse must cover the purchase price and any configured reserve/commitment policy.

**BR-PURCHASE-006 — Squad constraints:** Purchase must not breach hard squad-size, category, role or eligibility limits.

**BR-PURCHASE-007 — Uniqueness:** An auction player may have at most one active confirmed purchase.

**BR-PURCHASE-008 — Atomicity:** Purchase, player state, purse projection, audit record and outbox event commit in one database transaction.

**BR-PURCHASE-009 — Idempotency:** Retrying the same command with the same idempotency key and payload returns the original outcome; reusing the key with a different payload is rejected.

**BR-PURCHASE-010 — Concurrency:** Concurrent attempts cannot overspend a purse or buy the same player twice. Use row locks and/or optimistic version checks plus database constraints.

## 3.4 Purse calculations

- `initial_purse_minor` is configured per auction team.
- `confirmed_spend_minor` is the sum of confirmed, non-reversed purchases.
- `remaining_purse_minor = initial_purse_minor - confirmed_spend_minor`.
- Any reserve or committed amount must be modelled explicitly; do not hide it in an unexplained adjustment.
- A cached/materialized spend projection must be reconcilable against the purchase ledger.
- Monetary calculations use integer minor units or exact numeric values.
- Store ISO 4217 currency code and the currency exponent applicable to the auction.

## 3.5 Squad and eligibility rules

Rules should distinguish:
- **Hard constraints:** must pass for a purchase (e.g. maximum squad size, maximum overseas count, minimum goalkeeper count if configured).
- **Advisories:** surfaced to the manager but do not block (e.g. role balance recommendation).

Separate squad composition constraints from playing-lineup constraints. Do not assume the same dimensions or limits apply.

Illustrative declarative rule:
```json
{
  "rosterConstraints": [
    {"dimension": "PLAYER_CATEGORY", "value": "OVERSEAS", "scope": "SQUAD", "min": 0, "max": 8},
    {"dimension": "PLAYER_ROLE", "value": "WICKETKEEPER", "scope": "SQUAD", "min": 1, "max": 3}
  ]
}
```
The example is not an official IPL rule pack.

## 3.6 Rule versioning

- Every auction has a current rule version.
- Each material rule change creates a new immutable version.
- The auction references the rule version used for each operation or snapshots the relevant rule version on the transaction/event.
- Changes after start require explicit amendment permissions and an audit event.
- Rule JSON is declarative, schema-validated and versioned. It must not contain executable code or arbitrary expressions.

## 3.7 Purchase reversal

- Never delete a purchase to correct it.
- Create a reversal record with reason, actor, timestamp and reference to original purchase.
- Reversal must be idempotent and authorized.
- Recompute or update purse projection and player state transactionally.
- Reversal policy must decide whether the player returns to `AVAILABLE`, `UNSOLD`, `WITHDRAWN` or another allowed state.
- If later operations depend on the purchase, the system must prevent unsafe reversal or require a controlled cascade/compensating workflow.
- Preserve the original purchase and all related events.

## 3.8 Validation versus commitment

A purchase validation endpoint is advisory and read-only. It does not reserve the player, purse or squad capacity. The final purchase command must re-run every relevant rule inside the transaction.

## 3.9 Recommendation rules

- Deterministic filters and scoring should produce candidate sets and evidence.
- The model may explain and compare candidates but must not fabricate statistics.
- Every recommendation should include data freshness/as-of information and explain missing metrics.
- Recommendations are advisory and do not bypass purchase validation.

## 3.10 Open policy decisions

Confirm before implementing final rule packs:
- supported cricket formats and default constraints;
- whether base price is a hard minimum;
- withdrawal and re-entry policy;
- whether a player can be nominated more than once after unsold;
- reversal policy and restrictions after later purchases;
- auction completion criteria;
- tie, duplicate nomination and manager correction workflows.
