# Member 4 — Matching Service ⭐ (port 8084, database `epola_matching`)

The core of ePola: turns a buyer's basket into three buying options. This is the feature the demo focuses on.

**Initializr:** Spring Web, Spring Data JPA, MySQL Driver, Validation, Eureka Discovery Client. Artifact `matching-service`, package `com.epola.matchingservice`.

## Entities

- **`MatchRequest`**: id, buyerId, budget (optional), maxStalls, createdAt.
- **`BasketItem`**: id, request, produce, quantityKg.
- Results can be computed on request and returned; saving them is optional (useful for "view previous result").

## Endpoints

| Method | Path | Does |
|---|---|---|
| POST | `/api/matches` | Send basket, budget, max stalls; get options |
| GET | `/api/matches/{id}` | A saved request and its result |
| GET | `/api/matches/buyer/{buyerId}` | A buyer's previous requests |

Request: buyerId, items (produce + quantityKg), budget, maxStalls.
Response: a list of options, each with strategy name, total, stall count and lines (listingId, stall, produce, kg, price per kg, amount), plus any unmet items.

## Strategies (OOP: abstraction + polymorphism + Strategy pattern)

Create one interface, e.g. `MatchingStrategy`, and three implementations:

| Strategy | Picks |
|---|---|
| Lowest total | The combination with the smallest total cost within maxStalls |
| Fewest stalls | The fewest stalls that cover the basket; cheapest among those |
| One stop | One stall that has everything; cheapest such stall |

The service loops over all strategies without knowing which is which. Explain this in the report as the Strategy design pattern.

## Rules

- Never take more than a listing's free stock or less than its minimum sale.
- Only use listings from Listing Service's `/active` endpoint.
- Respect maxStalls (1–4) and the budget if given.
- If no option can satisfy the basket, return what can be bought and which items are short, not an error.
- Empty basket, zero quantities, maxStalls out of range → 400.
- If Listing Service is down → 503 with a clear message.

## Calls

- **Listing Service** `/api/listings/active` for live stock.
- **Seller Service** `/api/sellers?ids=...` for stall numbers and zones.

Until those are ready, test your strategies with sample listings in unit tests.

## Frontend pages

- Build a basket (design *3*) and Match results (design *4*, PC Buyer).

## Be ready to explain

- How each strategy decides, with the tomato/carrot/beans example.
- Why the Strategy pattern makes adding a fourth option easy.
- What happens when stock is short or Listing Service is down.
