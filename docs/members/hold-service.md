# Member 5 — Hold Service (port 8085, database `epola_hold`)

Lets a buyer hold stock for 20 minutes while walking to the stall, and stops the same stock being promised twice.

**Initializr:** Spring Web, Spring Data JPA, MySQL Driver, Validation, Eureka Discovery Client. Artifact `hold-service`, package `com.epola.holdservice`.

## Entities

- **`Hold`**: id, buyerId, sellerId, listingId, quantityKg, status (PENDING / ACCEPTED / DECLINED / EXPIRED / COMPLETED / CANCELLED), createdAt, expiresAt.

## Endpoints

| Method | Path | Does |
|---|---|---|
| POST | `/api/holds` | Buyer requests a hold (reserves stock in Listing) |
| GET | `/api/holds/{id}` | One hold |
| GET | `/api/holds?buyerId=...` | A buyer's holds |
| GET | `/api/holds?sellerId=...&status=PENDING` | Requests waiting for a seller |
| PATCH | `/api/holds/{id}/accept` | Seller accepts |
| PATCH | `/api/holds/{id}/decline` | Seller declines (stock released) |
| PATCH | `/api/holds/{id}/complete` | Seller marks sold |
| PATCH | `/api/holds/{id}/cancel` | Buyer cancels (stock released) |

## Rules

- A hold lasts 20 minutes. When it expires, its stock is released and status becomes EXPIRED (a scheduled job is one way to do this).
- Creating a hold calls Listing `/reserve`; not enough free stock → 409.
- Only the listing's seller can accept, decline or complete; only the buyer can cancel → else 403.
- A hold can only move along allowed status changes (e.g. EXPIRED cannot become ACCEPTED) → else 409.
- If Listing Service is down, the hold is not created → 503.

## Calls

- **Listing Service** `/reserve` and `/release`.

## Frontend pages

- "Hold for 20 min" button on Match results, buyer's My holds page, seller's Hold requests panel.

## Be ready to explain

- The hold's life cycle (draw the status diagram for the report).
- How expiry releases stock, and how you avoid two buyers holding the same kilograms.
