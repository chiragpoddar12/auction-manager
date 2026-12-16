# Requirements Traceability Matrix

## 1. Purpose

This document maintains end-to-end traceability between product requirements, business rules, user stories, implementation tasks and automated tests.

Every significant feature must have a clear business justification and verifiable acceptance criteria.

## 2. Identifier conventions

| Prefix | Description | Example |
|---|---|---|
| AU | Auction requirements | AU-001 |
| TM | Team requirements | TM-001 |
| PL | Player requirements | PL-001 |
| AO | Auction operations requirements | AO-005 |
| AI | AI requirements | AI-001 |
| NFR | Non-functional requirements | NFR-001 |
| BR | Business rules | BR-PURCHASE-001 |
| ADR | Architecture decisions | ADR-001 |
| US | User stories | US-001 |
| TASK | Development tasks | TASK-001 |
| TEST | Test cases | TEST-001 |

Identifiers must remain stable even when descriptions change.

## 3. Traceability matrix

| Requirement | Business Rule | User Story | Tasks | Tests | Status |
|---|---|---|---|---|---|
| NFR-010 | N/A | US-001 | TASK-001, TASK-002 | TEST-001 | Not Started |
| NFR-002 | N/A | US-002 | TASK-003, TASK-004 | TEST-002 | Not Started |
| NFR-011 | N/A | US-003 | TASK-005, TASK-006 | TEST-003 | Not Started |
| AO-005 | BR-PURCHASE-008 | US-012 | TBD | TBD | Not Started |
| AO-011 | BR-PURCHASE-009, BR-PURCHASE-010 | US-012 | TBD | TBD | Not Started |
| AI-007 | Approval policy | TBD | TBD | TBD | Not Started |

N/A means no separate business rule is required. TBD means the mapping has not yet been established.

## 4. Traceability example

### Feature: Record player purchase

- Requirement: AO-005
- Business rules:
    - BR-PURCHASE-001
    - BR-PURCHASE-005
    - BR-PURCHASE-008
    - BR-PURCHASE-009
    - BR-PURCHASE-010
- User story: US-012
- API: POST /api/v1/auctions/{auctionId}/purchases
- Database entities:
    - PlayerPurchase
    - AuctionPlayer
    - AuctionTeam
    - AuditLog
    - AuctionEvent
- MCP capability: prepare_player_purchase
- Tests:
    - Successful purchase
    - Insufficient purse
    - Duplicate purchase
    - Concurrent purchase
    - Transaction rollback

## 5. Status definitions

- Not Started
- In Progress
- In Review
- Completed
- Blocked
- Deferred

## 6. Maintenance rules

1. Every implemented feature must reference at least one requirement or approved technical task.
2. Every user story must have acceptance criteria.
3. Every business-critical requirement must have automated tests.
4. Every completed task must reference its implementation commit or pull request.
5. Requirements must not be silently removed or renumbered.
6. Changes to requirements must be reflected in this matrix.
7. Update this document as part of the relevant implementation pull request.

## 7. Definition of Done

A feature is complete when:

- Acceptance criteria are satisfied.
- Relevant automated tests pass.
- Security and authorization checks are implemented.
- API and database documentation is updated.
- Relevant traceability entries are updated.
- Code is committed and reviewed.
