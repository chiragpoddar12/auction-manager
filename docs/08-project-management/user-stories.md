# User Stories

## 1. Purpose

This document defines the application capabilities from the perspective of its users.

Initial persona:

**Auction Manager:** The authenticated user responsible for creating, configuring and operating auctions.

User stories follow this format:

As a [user], I want [capability], so that [business benefit].

## 2. Foundation stories

### US-001: Establish application development environment

As a developer, I want a repeatable local development environment so that I can build, test and run Auction Manager consistently.

Acceptance criteria:
- Backend can be started locally.
- Required dependencies can be started through Docker Compose.
- Application configuration supports separate environments.
- Build and test commands are documented.
- No credentials are committed to Git.

### US-002: Establish database migration management

As a developer, I want database schema changes to be version-controlled so that database environments remain consistent.

Acceptance criteria:
- PostgreSQL connection works.
- Flyway is configured.
- Migrations execute automatically during application startup.
- Applied migrations are tracked.
- Invalid migrations cause a clear failure.
- Migration execution is covered by integration tests.

### US-003: Establish application health and observability

As an operator, I want to monitor application health so that failures can be detected and investigated.

Acceptance criteria:
- Application exposes a health endpoint.
- Database connectivity can be checked.
- Application logs are structured.
- Requests can be correlated using a correlation ID.
- Health and readiness checks have clearly defined meanings.

## 3. Auction management stories

### US-004: Create an auction

As an auction manager, I want to create an auction with its sport, season and currency so that I can prepare a new auction.

Acceptance criteria:
- Manager can provide auction details.
- Currency is configurable, with EUR as the default.
- Newly created auctions start in DRAFT.
- Invalid configurations are rejected.

### US-005: Configure auction rules

As an auction manager, I want to configure auction rules so that each auction follows its intended format.

Acceptance criteria:
- Manager can configure squad constraints.
- Manager can configure player eligibility.
- Rules are validated before saving.
- Rule versions are preserved.
- Changes after auction start follow the amendment policy.

### US-006: Add participating teams

As an auction manager, I want to add teams to an auction and configure their purse so that team participation can be managed.

Acceptance criteria:
- Existing teams can be selected.
- Initial purse is configurable.
- A team cannot be added twice to the same auction.
- Team participation is auction-specific.

## 4. Player management stories

### US-007: Maintain player master data

As an auction manager, I want to maintain reusable player records so that I can use the same players across different auctions.

Acceptance criteria:
- Player records can be created and updated.
- Cricket-specific profile information is supported.
- Multiple player roles can be assigned.
- Duplicate player records can be identified.

### US-008: Register players for an auction

As an auction manager, I want to register players in an auction with their base prices so that they can participate in the auction.

Acceptance criteria:
- Existing players can be selected.
- Base price is auction-specific.
- Eligibility is recorded.
- A player cannot be registered twice in the same auction.

## 5. Auction operations stories

### US-009: Nominate a player

As an auction manager, I want to nominate an available player so that the player can be processed during the auction.

Acceptance criteria:
- Only eligible players can be nominated.
- Auction must be IN_PROGRESS.
- Nomination is recorded in the auction timeline.
- Invalid nominations are rejected.

### US-010: Mark a player as unsold

As an auction manager, I want to mark a nominated player as unsold so that the auction records the outcome.

Acceptance criteria:
- Only a valid nominated player can be marked unsold.
- Player status is updated.
- The operation is auditable.
- Re-nomination follows configured rules.

### US-011: Record a player purchase

As an auction manager, I want to record a player's purchase by selecting a team and final price so that the team's purse and squad are updated.

Acceptance criteria:
- Player must be eligible and available.
- Team must belong to the same auction.
- Purchase price must satisfy configured rules.
- Team must have sufficient purse.
- Squad constraints must be validated.
- Purchase and related updates are atomic.
- Duplicate purchases are prevented.
- The operation is auditable.

### US-012: Reverse an erroneous purchase

As an auction manager, I want to reverse an erroneous purchase so that auction records can be corrected without losing historical information.

Acceptance criteria:
- Original purchase is retained.
- Reversal reason is mandatory.
- Purse and player status are updated according to reversal policy.
- Reversal is audited.
- Invalid or repeated reversals are rejected.

## 6. AI assistant stories

### US-013: Ask questions about an auction

As an auction manager, I want to ask questions in natural language so that I can understand auction information without manually searching multiple screens.

### US-014: Receive player recommendations

As an auction manager, I want evidence-based player recommendations so that I can identify players who fit a team's needs.

### US-015: Prepare an auction operation using AI

As an auction manager, I want AI to prepare a proposed operation so that I can review it before execution.

Acceptance criteria:
- Proposed action and arguments are displayed.
- No state change occurs before approval.
- Approval is bound to the exact proposed action.
- Backend independently validates the operation.
- Execution outcome is recorded.

## 7. Story lifecycle

A story moves through:

Backlog → Ready → In Progress → In Review → Done

A story may also be marked Blocked or Deferred.

## 8. Story management rules

- Every story must have a unique ID.
- Every story must have testable acceptance criteria.
- Stories must link to product requirements.
- Implementation tasks must link to their parent story.
- Stories must be updated when scope changes.
