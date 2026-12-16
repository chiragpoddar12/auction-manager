# 5. Database Design

**Status:** Proposed logical design; physical DDL and migrations are a subsequent deliverable.  
**Database:** PostgreSQL.

## 5.1 Design principles

1. PostgreSQL is the authoritative store for auction business state.
2. Use UUID primary keys.
3. Use `TIMESTAMPTZ` for timestamps.
4. Use `NUMERIC(20,0)` or `BIGINT` minor units for money; never `FLOAT`/`DOUBLE`.
5. Store currency code and exponent with each auction.
6. Use foreign keys, unique constraints and check constraints for invariants.
7. Keep reusable master data separate from auction-specific state.
8. Preserve purchase and reversal history.
9. Use Flyway (proposed) for versioned schema migrations.
10. Keep AI execution/audit data logically separated from business tables.

## 5.2 Candidate table design

| Table | Important fields / constraints |
|---|---|
| sports | id, code unique, name, active |
| teams | id, name, normalized_name, external_ref nullable |
| players | id, display_name, date_of_birth nullable, active |
| player_sport_profiles | id, player_id, sport_id, profile_data JSONB; unique(player_id, sport_id) |
| player_roles | id, sport_id, code, name; unique(sport_id, code) |
| player_profile_roles | profile_id, role_id; unique(profile_id, role_id) |
| player_nationalities | player_id, country_code, classification, source |
| statistic_definitions | sport_id, code, value_type, unit, description |
| player_statistics | player_id, sport_id, definition_id, value, season, competition, source, observed_at |
| auctions | id, name, sport_id, season, currency_code, currency_exponent, status, current_rule_version_id, version |
| auction_rule_versions | id, auction_id, version_number, schema_version, rules JSONB, created_by, created_at |
| auction_teams | id, auction_id, team_id, initial_purse_minor, status, version |
| auction_players | id, auction_id, player_id, base_price_minor, status, eligibility JSONB, version |
| player_purchases | id, auction_id, auction_player_id, auction_team_id, final_price_minor, status, created_by, created_at |
| purchase_reversals | id, purchase_id, reason, status, reversed_by, reversed_at |
| auction_events | id, auction_id, event_type, aggregate_id, payload JSONB, actor_id, occurred_at |
| idempotency_records | scope, idempotency_key, request_hash, response_status, response_body, expires_at |
| users | id, cognito_subject, email, status |
| auction_users | auction_id, user_id, role, status; unique(auction_id, user_id) |
| audit_logs | id, actor_id, action, resource_type, resource_id, before_data, after_data, occurred_at |

AI service tables, if isolated:
- conversations
- conversation_messages
- agent_executions
- tool_executions
- approval_requests
- evaluation_runs

## 5.3 Critical constraints

- Unique `(auction_id, team_id)` on `auction_teams`.
- Unique `(auction_id, player_id)` on `auction_players`.
- Unique `(auction_id, version_number)` on `auction_rule_versions`.
- Partial unique index on `player_purchases(auction_player_id)` where `status = 'CONFIRMED'` to prevent multiple active purchases.
- Check `final_price_minor >= 0` and `base_price_minor >= 0`.
- Check currency code is valid ISO 4217 format; validate supported currency exponent in application/reference data.
- Composite FK or equivalent constraint must guarantee `auction_player` and `auction_team` belong to the purchase's `auction_id`.
- Unique idempotency key within its intended caller/operation scope.
- Do not rely solely on application-level checks for uniqueness or same-auction membership.

Exact index syntax and FK layout will be specified in DDL after schema review.

## 5.4 Purchase transaction

The purchase application service should execute a single transaction:

1. Validate authenticated actor and auction permission.
2. Resolve idempotency key and compare request hash.
3. Lock or version-check auction, auction player and auction team as needed.
4. Confirm auction is `IN_PROGRESS`.
5. Confirm player is available/eligible and belongs to this auction.
6. Confirm team participates in this auction.
7. Load the applicable immutable rule version.
8. Validate base/minimum price, purse and squad constraints.
9. Insert confirmed purchase.
10. Update player status to `SOLD`.
11. Update purse/squad projections if maintained.
12. Insert audit record and outbox/domain event.
13. Persist idempotent response.
14. Commit.

Any failure rolls back the entire operation. Concurrency design must prevent two teams buying the same player and prevent simultaneous purchases from overspending a team's purse.

## 5.5 Projection and ledger strategy

The purchase ledger is authoritative. `spent_minor` or `remaining_purse_minor` may be stored as a projection for efficient reads, but:
- update projection in the same transaction as purchase/reversal;
- periodically reconcile projection to ledger;
- provide a repair/rebuild operation;
- alert on mismatch.

## 5.6 JSONB policy

JSONB is appropriate for:
- versioned, schema-validated auction rule documents;
- sport profile attributes that are genuinely variable;
- event payloads and audit snapshots.

JSONB is not a reason to omit relational constraints for core relationships. Never store executable code, SQL fragments or arbitrary expressions in rules.

## 5.7 Indexing candidates

- `auction_players(auction_id, status, player_id)`
- `auction_teams(auction_id, team_id)`
- `player_purchases(auction_id, auction_team_id, status)`
- `player_statistics(player_id, sport_id, definition_id, season)`
- `auction_events(auction_id, occurred_at DESC)`
- normalized player/team search columns, with PostgreSQL text-search/trigram strategy selected after profiling.

Create indexes based on actual query plans and workload, not by indexing every column.

## 5.8 Data lifecycle and privacy

- Define retention for AI conversations, prompts and tool traces.
- Avoid storing secrets or unnecessary personal data in prompts and logs.
- Restrict audit-log mutation.
- Define backup, restore and deletion policies.
- Apply data minimization to player personal information.
- CSV import should validate type, length, encoding, duplicate matching and formula injection risks in exports.

## 5.9 Migration approach

Use Flyway:
- immutable numbered migrations;
- migrations reviewed in pull requests;
- forward-fix policy for production;
- test migrations against clean and representative upgrade databases;
- backup/restore test before material schema changes.

## 5.10 Open questions

- `BIGINT` versus `NUMERIC(20,0)` for minor units (choose based on upper bounds and portability).
- Whether AI data needs a separate database at MVP.
- Whether player statistics need version history or only current values plus source history.
- Required retention and backup objectives.
