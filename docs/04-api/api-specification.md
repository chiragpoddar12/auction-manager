# 8. API Specification

**Status:** Initial contract outline; not yet a complete OpenAPI document.  
**Base path:** `/api/v1`

## 8.1 API principles

- REST resources with explicit command endpoints for lifecycle transitions.
- UUID identifiers.
- ISO 8601 UTC timestamps.
- Money represented as minor-unit strings plus currency code.
- RFC 9457 Problem Details for errors.
- Correlation/request ID on every request.
- Pagination for collection endpoints.
- Idempotency key for non-idempotent commands.
- ETag/If-Match or version field for optimistic concurrency.
- Server-side authorization on every operation.

## 8.2 Resource groups

### Master data
- `GET /sports`
- `GET /sports/{sportId}/roles`
- `GET /sports/{sportId}/statistics`
- `GET /players`
- `POST /players`
- `GET /players/{playerId}`
- `PATCH /players/{playerId}`
- `GET /players/{playerId}/sports/{sportId}`
- `GET /players/{playerId}/statistics`
- `POST /players/imports`
- `GET /players/imports/{importId}`
- `GET /teams`
- `POST /teams`
- `GET /teams/{teamId}`

### Auctions
- `POST /auctions`
- `GET /auctions`
- `GET /auctions/{auctionId}`
- `PATCH /auctions/{auctionId}`
- `POST /auctions/{auctionId}/validate`
- `POST /auctions/{auctionId}/start`
- `POST /auctions/{auctionId}/pause`
- `POST /auctions/{auctionId}/resume`
- `POST /auctions/{auctionId}/complete`
- `POST /auctions/{auctionId}/cancel`
- `GET /auctions/{auctionId}/rules`
- `POST /auctions/{auctionId}/rules/versions`

### Auction participants
- `GET/POST /auctions/{auctionId}/teams`
- `GET /auctions/{auctionId}/teams/{auctionTeamId}`
- `GET/POST /auctions/{auctionId}/players`
- `GET /auctions/{auctionId}/players/available`
- `GET /auctions/{auctionId}/players/sold`
- `GET /auctions/{auctionId}/players/unsold`

### Operations
- `POST /auctions/{auctionId}/nominations`
- `POST /auctions/{auctionId}/purchases/validate`
- `POST /auctions/{auctionId}/purchases`
- `GET /auctions/{auctionId}/purchases/{purchaseId}`
- `POST /auctions/{auctionId}/purchases/{purchaseId}/reversals`
- `POST /auctions/{auctionId}/players/{auctionPlayerId}/mark-unsold`
- `GET /auctions/{auctionId}/events`
- `GET /auctions/{auctionId}/teams/{auctionTeamId}/squad`
- `GET /auctions/{auctionId}/teams/{auctionTeamId}/purse`

### Analytics and reporting
- `GET /auctions/{auctionId}/analytics/overview`
- `GET /auctions/{auctionId}/analytics/teams`
- `GET /auctions/{auctionId}/analytics/players`
- `GET /auctions/{auctionId}/analytics/roles`
- `POST /auctions/{auctionId}/reports`
- `GET /auctions/{auctionId}/reports/{reportId}`
- `GET /auctions/{auctionId}/reports/{reportId}/download`

### AI orchestration API
- `POST /ai/conversations`
- `GET /ai/conversations/{conversationId}`
- `POST /ai/conversations/{conversationId}/messages`
- `GET /ai/executions/{executionId}`
- `GET /ai/executions/{executionId}/traces` (privileged/filtered)
- `GET /ai/approvals`
- `POST /ai/approvals/{approvalId}/confirm`
- `POST /ai/approvals/{approvalId}/reject`

## 8.3 Purchase request example

`POST /api/v1/auctions/{auctionId}/purchases`

Headers:
```http
Authorization: Bearer <access-token>
Idempotency-Key: 8f5c...
If-Match: "auction-player-version-12"
Content-Type: application/json
```

Body:
```json
{
  "auctionPlayerId": "UUID",
  "auctionTeamId": "UUID",
  "finalPriceMinor": "1250000",
  "currency": "EUR"
}
```

Response (illustrative):
```json
{
  "purchaseId": "UUID",
  "auctionId": "UUID",
  "auctionPlayerId": "UUID",
  "auctionTeamId": "UUID",
  "finalPriceMinor": "1250000",
  "currency": "EUR",
  "status": "CONFIRMED",
  "createdAt": "2026-12-14T12:00:00Z"
}
```
The amount is a string to avoid unsafe integer handling in JavaScript. The currency must match the auction's configured currency unless an explicit conversion feature is later designed.

## 8.4 Validation endpoint semantics

`POST /purchases/validate` is read-only. It returns current validation results and does not reserve purse, squad capacity or player availability. The purchase command repeats validation inside its transaction.

## 8.5 Error model

Use `application/problem+json` with stable machine-readable `type`, `title`, `status`, `detail`, `instance` and extension fields such as `code`, `correlationId`, `violations`.

Candidate codes:
- `INVALID_ARGUMENT`
- `RESOURCE_NOT_FOUND`
- `UNAUTHORIZED`
- `FORBIDDEN`
- `AUCTION_NOT_IN_PROGRESS`
- `PLAYER_ALREADY_SOLD`
- `INSUFFICIENT_PURSE`
- `RULE_VIOLATION`
- `VERSION_CONFLICT`
- `IDEMPOTENCY_KEY_REUSED`
- `BACKEND_UNAVAILABLE`
- `RATE_LIMITED`

## 8.6 Status codes

Use 200, 201, 202, 204, 400, 401, 403, 404, 409, 412, 422, 429, 500 and 503 as appropriate. Document whether each command is synchronous or asynchronous.

## 8.7 Security

- Validate Cognito JWT issuer, audience/client, signature, expiry and scopes/claims.
- Resolve user identity from verified token, never from model-supplied arguments.
- Enforce auction membership/role in domain backend.
- Do not expose internal stack traces or secrets.
- Apply rate limits and request-size limits.
- Restrict export/report access to authorized users.

## 8.8 Contract quality

Before implementation, convert this outline into a complete `openapi.yaml` with schemas, examples, response codes, security schemes and operation IDs. Generate contract tests and consider generated clients only after schema review.
