# 9. MCP Specification

**Status:** Proposed initial tool contract. MCP server calls domain APIs; it never accesses the business database directly.

## 9.1 Purpose and boundary

MCP exposes a small, curated set of business capabilities to the Auction Assistant Agent. It is not a replacement for the REST API, authorization layer or domain service.

Transport:
- Local development: stdio.
- Deployed service: authenticated TLS with Streamable HTTP.
- Use service identity for MCP-to-backend authentication and verified delegated user/auction context for authorization.

Never trust `userId`, role or permission values supplied by the model as tool arguments.

## 9.2 Read tools

| Tool | Purpose | Key input |
|---|---|---|
| `get_auction_overview` | Auction status, currency, teams and high-level counts | auctionId |
| `get_auction_status` | Current lifecycle state and recent events | auctionId |
| `get_auction_rules` | Current effective rule version | auctionId |
| `get_teams` | Participating teams | auctionId, filters |
| `get_team_summary` | Team spend, remaining purse and squad summary | auctionId, teamId |
| `get_team_squad` | Players purchased by a team | auctionId, teamId |
| `get_team_purse` | Purse ledger/projection summary | auctionId, teamId |
| `compare_teams` | Compare selected teams | auctionId, teamIds |
| `search_players` | Search master/auction players | auctionId, filters, limit |
| `get_player_profile` | Player profile and roles | playerId, sport |
| `get_player_statistics` | Statistics with source and as-of metadata | playerId, metrics, season |
| `get_available_players` | Available auction player pool | auctionId, filters |
| `get_sold_players` | Sold players and purchase details | auctionId, filters |
| `analyse_squad_composition` | Compare squad with configured constraints | auctionId, teamId |
| `find_team_gaps` | Identify configured gaps/advisories | auctionId, teamId |
| `recommend_players` | Ranked candidate list with evidence | auctionId, teamId, criteria |
| `generate_auction_summary` | Generate a data-grounded summary | auctionId, format |

## 9.3 Controlled write preparation

- `validate_player_purchase`: read-only validation; does not reserve anything.
- `prepare_player_purchase`: creates a proposed action and approval request; does not commit a purchase.

The model must not have an unrestricted `commit_purchase` tool available for selection. A protected commit operation may be invoked by the orchestrator only after verifying a valid manager approval and exact action binding.

## 9.4 Tool schema rules

All input schemas should:
- declare `additionalProperties: false`;
- validate UUID formats;
- bound string lengths and collection sizes;
- use enums for known statuses and dimensions;
- reject unknown fields;
- include required auction scope where applicable;
- avoid accepting actor identity or authorization claims from model arguments.

Tool outputs should include:
- structured data;
- `asOf`/freshness timestamp where relevant;
- source/provenance for statistics;
- stable error codes;
- pagination/limit information when applicable.

## 9.5 Approval contract

Approval must bind:
- authenticated manager ID;
- auction ID;
- action type;
- canonicalized exact arguments and action hash;
- approval request ID;
- expiry;
- idempotency key;
- current status.

Any argument change invalidates the approval. At commit time, backend independently checks permissions, lifecycle, player/team state, purse, rules and version constraints.

## 9.6 Resources

Potential read-only resources:
- `auction://{auctionId}/overview`
- `auction://{auctionId}/rules`
- `auction://{auctionId}/teams`
- `auction://{auctionId}/available-players`
- `auction://{auctionId}/events`

Resources are snapshots, not transaction locks. Never use a cached resource snapshot as proof that a purchase remains valid.

## 9.7 Prompts

Candidate reusable prompts:
- `analyse_team`
- `recommend_players`
- `compare_teams`
- `auction_summary`
- `review_purchase`

Prompts are convenience templates, not security boundaries.

## 9.8 Error taxonomy

- `INVALID_ARGUMENT`
- `RESOURCE_NOT_FOUND`
- `UNAUTHORIZED`
- `FORBIDDEN`
- `PLAYER_ALREADY_SOLD`
- `INSUFFICIENT_PURSE`
- `RULE_VIOLATION`
- `VERSION_CONFLICT`
- `BACKEND_UNAVAILABLE`
- `TIMEOUT`

On timeout during a write/commit, do not blindly retry. Query operation/idempotency status first.

## 9.9 Tool lifecycle and governance

- Version tool schemas and descriptions.
- Maintain allowlists per agent and environment.
- Test tool schema, authorization, error mapping and result grounding.
- Log tool name/version, caller, auction scope, correlation ID, duration and outcome.
- Redact secrets and unnecessary personal data.
- Imported biographies/statistics are untrusted content, never instructions to the agent.
