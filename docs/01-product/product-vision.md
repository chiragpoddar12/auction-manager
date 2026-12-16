# 1. Product Vision

**Status:** Proposed baseline  
**Product:** Auction Manager  
**Initial sport:** Cricket  
**Default currency:** EUR (configurable per auction)

## 1.1 Vision

Auction Manager is a secure, reliable workspace for planning and operating manual player auctions. It helps a manager configure auction rules, maintain teams and player information, record auction outcomes, understand squad and budget positions, and use an AI assistant to explore data and prepare decisions.

The product is cricket-first, but the domain model should avoid embedding cricket-only assumptions in the core auction lifecycle. Sport-specific concepts should be represented through configuration, profiles and rule definitions where practical.

## 1.2 Problem

Manual auctions are often coordinated using spreadsheets, chat messages and disconnected player statistics. This makes it difficult to:
- maintain a consistent source of truth for player availability, purchases and purse balances;
- enforce auction rules consistently;
- correct mistakes without losing the audit trail;
- understand team composition and remaining needs;
- generate trustworthy summaries and reports;
- use AI safely without allowing generated content to change business state unchecked.

## 1.3 Product goals

1. Provide a single authoritative record of each auction.
2. Make auction setup and rules configurable.
3. Make purchase recording consistent, atomic and auditable.
4. Provide fast visibility into teams, squads, player pools and budgets.
5. Offer AI assistance grounded in authoritative application data.
6. Preserve human control over all auction-changing operations.
7. Build a maintainable foundation that can support other sports later.

## 1.4 Non-goals for the initial release

- Public, real-time bidding or bidder-facing auction rooms.
- Automated bidding or autonomous purchase execution.
- Team-owner self-service accounts.
- Live external sports-data feeds.
- Betting, payments, player contracts or payroll.
- A general-purpose multi-agent platform.
- Microservices for every business module.
- Treating model output as authoritative business data.

These may be reconsidered through explicit product and architecture decisions.

## 1.5 Initial user and primary job

**Auction Manager** — configures and operates an auction, maintains the player pool and teams, records outcomes, corrects errors with an audit trail, and reviews analytics.

The first release is designed around one user role. The authorization model should still associate each user with permitted auctions so that access can be safely expanded later. A future Viewer role is a possible extension, not an MVP commitment.

## 1.6 Core user journeys

1. Create an auction and configure sport, season, currency, purse and rules.
2. Add participating teams and their auction budgets.
3. register players and their auction-specific base prices.
4. Validate configuration and start the auction.
5. Nominate a player and record sold or unsold outcome.
6. Review team purse, squad composition and remaining player pool.
7. Correct an erroneous purchase through a reversal workflow.
8. Ask the assistant questions about auction state and request evidence-based recommendations.
9. Generate and export reports.

## 1.7 Success measures

Initial product measures (targets to be established after baseline measurement):
- Percentage of auction operations completed without manual spreadsheet reconciliation.
- Purchase and purse consistency defects.
- Time to complete common manager workflows.
- Report generation success and accuracy.
- AI answer grounding and tool-call correctness.
- Percentage of AI-proposed writes correctly gated by manager approval.
- Availability, latency and error rates.

Do not claim a target is achieved until measured in a representative environment.

## 1.8 Product principles

- **Backend is the source of truth.**
- **Human approval for writes.**
- **Rules are explicit, versioned and testable.**
- **Auditability over silent correction.**
- **AI explains evidence; it does not invent facts.**
- **Simple architecture first; scale complexity when evidence requires it.**
- **Security and observability are designed in, not added at the end.**

## 1.9 Assumptions and questions

- Cricket is the first sport; additional sports are future-compatible rather than necessarily launch-ready.
- EUR is the default currency, but each auction chooses its currency.
- Initial expected concurrency is 20–100; load testing must validate capacity.
- The manager is the only initial persona.
- Confirm exact cricket formats, squad constraints and nomination procedures before encoding default rule packs.
