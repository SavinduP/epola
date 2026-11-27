# Member 3 — Listing Service (port 8083, database `epola_listing`)

Holds today's stock. Every other business service depends on it, so build and publish its API first.

**Initializr:** Spring Web, Spring Data JPA, MySQL Driver, Validation, Eureka Discovery Client. Artifact `listing-service`, package `com.epola.listingservice`.

## Entities

- **`Listing`**: id, sellerId, produce (enum: TOMATO, CARROT, BEANS, ...), quantityKg (available), reservedKg, pricePerKg, minSaleKg, qualityNotes, status (LIVE / SOLD_OUT / EXPIRED), lastConfirmedAt, expiresAt, createdAt.

## Endpoints

| Method | Path | Does |
|---|---|---|
| POST | `/api/listings` | Seller posts a listing |
| GET | `/api/listings?produce=TOMATO&minQty=50&maxPrice=200` | Search and filter |
| GET | `/api/listings/{id}` | One listing |
| GET | `/api/listings/active?produce=TOMATO,CARROT` | Live, unexpired listings with free stock (used by Matching) |
| PUT | `/api/listings/{id}` | Seller updates price, quantity, notes |
| PATCH | `/api/listings/{id}/confirm` | "Still available": resets the expiry time |
| PATCH | `/api/listings/{id}/sold-out` | Marks sold out |
| PATCH | `/api/listings/{id}/reserve` | Hold Service reserves kg |
| PATCH | `/api/listings/{id}/release` | Hold Service releases kg |
| GET | `/api/listings/seller/{sellerId}` | A seller's own listings |

## Rules

- Quantity, price and minimum sale must be positive; minimum sale ≤ quantity.
- A listing expires a set time after its last confirmation (e.g. 2 hours) unless confirmed again. Expired listings never appear in `/active`.
- Free stock = quantityKg − reservedKg. Reserving more than the free stock → 409.
- Only the owning seller can change a listing → else 403.

## Called by

- **Matching** (active listings), **Hold** (reserve / release), **Price** (prices).

## Frontend pages

- Buyer home: search bar and "Fresh near you" (design *2 · Buyer home*).
- Seller listings: add, edit, Still here / Sold out (design *5 · Seller listings*).

## Be ready to explain

- How expiry works and why stale listings matter at a market.
- How you stop two holds from reserving the same stock (transactions or optimistic locking).
