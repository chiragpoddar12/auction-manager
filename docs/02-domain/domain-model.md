# 4. Domain Model

**Status:** Proposed baseline  
**Approach:** Modular monolith domain boundaries initially; these are logical modules, not a mandate for separate microservices.

## 4.1 Bounded contexts

| Context | Responsibility |
|---|---|
| Identity and Access | Users, authentication integration, auction membership and authorization |
| Master Data | Sports, players, player profiles, teams, roles and statistics |
| Auction Management | Auction configuration, rule versions, participants and lifecycle |
| Auction Operations | Nominations, purchases, unsold outcomes, reversals and events |
| Analytics and Reporting | Read models, summaries, comparisons and exports |
| AI Platform | Conversations, executions, tool calls, approvals and evaluations |

## 4.2 Core concepts

### Sport and player master
- `Sport` defines a sport such as cricket.
- `Player` is the reusable person/master record.
- `PlayerSportProfile` stores sport-specific attributes.
- `PlayerRole` is defined per sport.
- `PlayerProfileRole` assigns one or more roles to a profile.
- `PlayerNationality` records nationality/classification data where required.
- `StatisticDefinition` defines a metric and its unit/type.
- `PlayerStatistic` records a metric value with season, competition, source and freshness.

A player may have multiple sport profiles. Avoid a single wide player table containing every sport's attributes.

### Team and auction team
- `Team` is reusable master data.
- `AuctionTeam` represents that team's participation in one auction, including initial purse and operational status.
- Purchases reference `AuctionTeam`, not just the master `Team`.

### Player and auction player
- `Player` is reusable master data.
- `AuctionPlayer` represents the player's registration in one auction, including base price, eligibility and auction status.
- A player's base price and status are auction-specific.

### Purchase ledger
- `PlayerPurchase` records a confirmed purchase as a business transaction.
- `PurchaseReversal` records a compensating reversal.
- Purchase history is preserved; no silent delete/update of financial facts.

## 4.3 Entity catalogue

| Entity | Key responsibility |
|---|---|
| sports | Sport catalogue |
| teams | Reusable team master |
| players | Reusable player master |
| player_sport_profiles | Sport-specific player data |
| player_roles | Sport-specific role catalogue |
| player_profile_roles | Profile-to-role association |
| player_nationalities | Player nationality/classification |
| statistic_definitions | Typed metric catalogue |
| player_statistics | Player metric observations |
| auctions | Auction identity, sport, season, currency and lifecycle |
| auction_rule_versions | Immutable versioned rule configurations |
| auction_teams | Team participation and purse |
| auction_players | Player registration and auction-specific state |
| player_purchases | Confirmed purchase ledger |
| purchase_reversals | Reversal/compensation records |
| auction_events | Domain event and timeline records |
| idempotency_records | Request replay protection |
| users | Application user identity |
| auction_users | User-to-auction membership and role |
| audit_logs | Security and business audit trail |

AI persistence may initially live in a separate schema or service database:
`conversations`, `conversation_messages`, `agent_executions`, `tool_executions`, `approval_requests`, `evaluation_runs`.

## 4.4 Relationship summary

- One sport has many roles, statistic definitions, player profiles and auctions.
- One player has many sport profiles and statistics.
- One team can participate in many auctions through `auction_teams`.
- One auction has many auction teams, auction players, rule versions and events.
- One auction player can have at most one active confirmed purchase.
- One auction team can have many purchases.
- One purchase can have one or more reversal attempts only if the policy explicitly supports partial/multiple reversals; otherwise enforce one full reversal.
- Users are associated with auctions through `auction_users`.

## 4.5 Mermaid ER diagram

```mermaid
erDiagram
    SPORTS ||--o{ PLAYER_SPORT_PROFILES : defines
    SPORTS ||--o{ PLAYER_ROLES : defines
    SPORTS ||--o{ STATISTIC_DEFINITIONS : defines
    SPORTS ||--o{ AUCTIONS : categorises
    PLAYERS ||--o{ PLAYER_SPORT_PROFILES : has
    PLAYERS ||--o{ PLAYER_NATIONALITIES : has
    PLAYERS ||--o{ PLAYER_STATISTICS : records
    PLAYER_SPORT_PROFILES ||--o{ PLAYER_PROFILE_ROLES : has
    PLAYER_ROLES ||--o{ PLAYER_PROFILE_ROLES : assigned
    STATISTIC_DEFINITIONS ||--o{ PLAYER_STATISTICS : defines
    AUCTIONS ||--o{ AUCTION_RULE_VERSIONS : configures
    AUCTIONS ||--o{ AUCTION_TEAMS : includes
    AUCTIONS ||--o{ AUCTION_PLAYERS : registers
    AUCTIONS ||--o{ AUCTION_EVENTS : records
    TEAMS ||--o{ AUCTION_TEAMS : participates
    PLAYERS ||--o{ AUCTION_PLAYERS : enters
    AUCTION_PLAYERS ||--o| PLAYER_PURCHASES : purchased
    AUCTION_TEAMS ||--o{ PLAYER_PURCHASES : buys
    PLAYER_PURCHASES ||--o{ PURCHASE_REVERSALS : reversed_by
    USERS ||--o{ AUCTION_USERS : assigned
    AUCTIONS ||--o{ AUCTION_USERS : authorises
```

## 4.6 Aggregate and transaction boundaries

Candidate aggregates:
- Auction aggregate: lifecycle and current configuration reference.
- AuctionTeam aggregate: purse and roster projection.
- AuctionPlayer aggregate: eligibility and current auction status.
- Purchase aggregate: purchase plus reversal history.

A purchase touches multiple aggregates. Implement it as an explicit application service with one database transaction, locks/version checks and constraints; do not rely on in-memory aggregate checks alone.

## 4.7 Design constraints

- Enforce same-auction relationships using composite foreign keys or equivalent database constraints.
- Use UUID identifiers.
- Use `TIMESTAMPTZ` for instants.
- Use exact monetary values.
- Add `version` columns for optimistic concurrency where useful.
- Use soft deletion only for master-data lifecycle where appropriate; never use it to erase purchase history.
- Do not use generic EAV for core auction state. Metric catalogue/value tables are acceptable for extensible statistics.

## 4.8 Open questions

- Which cricket-specific profile fields are required for MVP?
- Is nationality a single value or a history/multiple classification?
- Do teams have persistent branding/ownership metadata or only names?
- Should AI execution records share the application database or use a separate database?
- What is the retention policy for conversations, prompts and imported statistics?
