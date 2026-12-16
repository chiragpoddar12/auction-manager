# Development Workflow

## 1. Purpose

Define a consistent development process for Auction Manager.

## 2. Branch strategy

Use the following branch structure:

| Branch | Purpose |
|---|---|
| main | Stable and integrated code |
| feature/* | New features |
| fix/* | Bug fixes |
| chore/* | Maintenance and tooling |
| docs/* | Documentation changes |

Examples:

- feature/TASK-011-database-configuration
- feature/TASK-012-flyway-setup
- fix/TASK-025-purchase-validation
- docs/update-api-specification

Do not commit experimental or incomplete features directly to main.

## 3. Commit conventions

Use conventional commit-style messages:

| Type | Purpose |
|---|---|
| feat | New functionality |
| fix | Bug fix |
| test | Test changes |
| docs | Documentation |
| refactor | Code restructuring |
| chore | Build/tooling/maintenance |
| security | Security improvements |

Examples:

feat(backend): add auction configuration API

fix(auction): prevent duplicate player purchases

test(auction): add purchase concurrency tests

docs(domain): update purchase business rules

## 4. Pull request requirements

Every pull request should include:

- Summary of changes.
- Related user story.
- Requirement IDs.
- Business rule IDs where applicable.
- Implementation tasks.
- Tests executed.
- Security considerations.
- Documentation changes.

Example:

Related:
- US-011
- AO-005
- BR-PURCHASE-008
- TASK-031

## 5. Code review checklist

- Does the implementation satisfy acceptance criteria?
- Are business rules enforced in the backend?
- Are authorization checks present?
- Are database constraints appropriate?
- Are failure scenarios handled?
- Are tests included?
- Are logs and errors useful?
- Has sensitive information been excluded?
- Are API and documentation changes reflected?

## 6. Definition of Done

A task is complete when:

1. Code is implemented.
2. Relevant automated tests pass.
3. Code follows established conventions.
4. Security and authorization are considered.
5. Documentation is updated.
6. Changes are committed.
7. Pull request is reviewed and merged.

## 7. Environment configuration

Maintain separate configuration for:

- Local development
- Automated testing
- Production

Secrets must not be committed.

Use environment variables and a secret manager for sensitive configuration.

Commit `.env.example` files where useful.

## 8. Database migration workflow

- Use Flyway versioned migrations.
- Never edit a migration that has already been applied in a shared environment.
- Add a new migration for schema changes.
- Test migrations against PostgreSQL.
- Review destructive changes carefully.
- Keep migrations backward-compatible where deployment requires it.

## 9. Documentation workflow

Update relevant documentation when changing:

- Product requirements
- Business rules
- Domain entities
- APIs
- MCP tools
- Security controls
- Architecture decisions
- Test strategy

Material architectural changes require an ADR.

## 10. Release workflow

Production releases must use reviewed code, tested migrations and approved deployment configuration.

Release procedures, rollback procedures and environment promotion rules will be expanded before production deployment.
