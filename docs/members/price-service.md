# Member 6 — Price Service (port 8086, database `epola_price`) and API testing

## Part 1: Price Service

Shows buyers and sellers what produce costs today, and how prices move.

**Initializr:** Spring Web, Spring Data JPA, MySQL Driver, Validation, Eureka Discovery Client. Artifact `price-service`, package `com.epola.priceservice`.

### Entities

- **`PriceSnapshot`**: id, produce, date, averagePricePerKg, minPrice, maxPrice, listingCount.

### Endpoints

| Method | Path | Does |
|---|---|---|
| GET | `/api/prices/today` | Today's average, min and max per produce |
| GET | `/api/prices/{produce}/trend?days=7` | Daily averages for the last N days |
| GET | `/api/prices/compare?produce=CARROT&price=245` | How a seller's price compares with today's average |
| POST | `/api/prices/snapshot` | Recalculate today's snapshot (also run on a schedule) |

### Rules

- Averages use only live listings from Listing Service.
- `days` between 1 and 30 → else 400.
- No data for a produce → empty result with a clear message, not an error.
- If Listing Service is down, return the last saved snapshot and say how old it is.

### Calls

- **Listing Service** for live listing prices.

## Part 2: Postman collection and API testing

- Create the shared **ePola** Postman collection with a folder per service and an environment variable for the gateway URL (`http://localhost:8080`).
- Ask each owner to add their requests; you check they cover success **and** error cases (400, 401, 403, 404, 409, 503).
- Before each integration (end of weeks 1, 2 and 3), run the whole collection and report what fails to the owner and to Savindu.
- Export the collection to `postman/` in the repo before submission.

### Your pages

- Today's prices page, the price cards on both dashboards, and the seller's price check card (using Member 7's layout and components).

## Be ready to explain

- How averages and trends are calculated.
- How the Postman collection tests every service, including the error cases.
