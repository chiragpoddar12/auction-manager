# Sprint Backlog

## 1. Sprint information

**Sprint:** 1  
**Name:** Development Foundation  
**Goal:** Establish a repeatable local development environment and a reliable Spring Boot backend foundation.

**Status:** Planned

## 2. Sprint objectives

- Review the existing Spring Boot project.
- Establish backend package conventions.
- Configure PostgreSQL.
- Configure Flyway.
- Add health and readiness endpoints.
- Establish logging and testing foundations.
- Prepare Docker Compose for local development.

## 3. Sprint tasks

| Task ID | Description | Parent Story | Status      |
|---|---|---|-------------|
| TASK-001 | Review existing Spring Boot project | US-001 | Done        |
| TASK-002 | Establish Java package structure | US-001 | Done        |
| TASK-003 | Configure PostgreSQL locally | US-002 | Done        |
| TASK-004 | Configure Flyway migrations | US-002 | Not Started |
| TASK-005 | Implement health and readiness endpoints | US-003 | Not Started |
| TASK-006 | Configure structured logging | US-003 | Not Started |
| TASK-007 | Configure backend automated testing | US-001 | Not Started |
| TASK-008 | Configure Docker Compose | US-001 | Not Started |

## 4. Task tracking convention

Each task should contain:

- Task ID
- Title
- Description
- Parent user story
- Related requirements
- Related business rules
- Technical implementation notes
- Acceptance criteria
- Test cases
- Status
- Git branch
- Commit or pull request reference

## 5. Sprint completion criteria

- Spring Boot application starts successfully.
- PostgreSQL starts locally.
- Application connects to PostgreSQL.
- Flyway executes migrations.
- Health endpoints return expected responses.
- Automated tests pass.
- Docker Compose starts the required local dependencies.
- All changes are committed and documented.

## 6. Future sprint candidates

### Sprint 2 — Core Domain

- Auction entity and persistence.
- Auction creation API.
- Auction lifecycle.
- Auction rule versioning.
- Initial domain tests.

### Sprint 3 — Master Data

- Player master.
- Cricket player profiles.
- Player roles.
- Team master.
- Player and team APIs.

### Sprint 4 — Auction Operations

- Auction team registration.
- Auction player registration.
- Player nomination.
- Sold and unsold outcomes.
- Purchase transaction.
- Purse calculations.
- Reversal and audit functionality.

### Future sprints

- Frontend application.
- Authentication and authorization.
- AI orchestration.
- MCP server.
- Recommendations and reporting.
- Production infrastructure and monitoring.

## 7. Backlog maintenance

- Keep only actionable tasks in the active sprint.
- Split large tasks into smaller independently testable tasks.
- Update status as work progresses.
- Add new tasks when implementation reveals additional work.
- Do not silently change acceptance criteria.
- Record scope changes and their impact.
