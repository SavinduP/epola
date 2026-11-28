# Member 2 — Seller Service (port 8082, database `epola_seller`) and demo data

Stores who sells at the market and where they are, so buyers know which stall to walk to.

**Initializr:** Spring Web, Spring Data JPA, MySQL Driver, Validation, Eureka Discovery Client. Artifact `seller-service`, package `com.epola.sellerservice`.

## Entities

- **`Seller`** (abstract): id, userId (from Auth), name, phone, zone, createdAt.
  - **`Farmer`** extends Seller: home district, temporary spot in the farmer zone.
  - **`Stallholder`** extends Seller: fixed stall number (e.g. `B-12`), business name.
- **`MarketZone`**: code (e.g. `A`), name, description.

This inheritance is one of the team's OOP examples; use a JPA inheritance strategy and be ready to explain your choice.

## Endpoints

| Method | Path | Does |
|---|---|---|
| POST | `/api/sellers` | Create a seller profile (farmer or stallholder) for the logged-in seller |
| GET | `/api/sellers/{id}` | One seller with stall and zone |
| GET | `/api/sellers?ids=1,2,3` | Several sellers at once (used by Matching) |
| PUT | `/api/sellers/{id}` | Update own profile |
| GET | `/api/stalls?zone=A` | Stalls in a zone |
| GET | `/api/zones` | All market zones |

## Rules

- Stall numbers are unique; duplicate → 409.
- A seller can only update their own profile (`X-User-Id` header from the gateway) → else 403.
- Phone number format validated.

## Called by

- **Matching Service** — stall numbers and zones for its options.

## Extra: demo data

The presentation needs a market that looks real. Prepare and load sample data for every service:
- The three test accounts in the main README (`buyer@epola.demo`, `seller@epola.demo`, `farmer@epola.demo`, password `demo1234`), registered through the Auth Service.
- 10–15 sellers (farmers and stallholders) across zones A–D with stall numbers.
- 30–40 listings for 6–8 produce types with realistic Dambulla prices, quantities and minimum sales.
- A few buyers and holds in different states (waiting, accepted, expired).
- Agree the data with each owner and load it through their APIs (a Postman run or a data-loader class), not straight into their databases.
- Make sure the demo basket (tomatoes 100 kg, carrots 50 kg, beans 30 kg) gives three different options.

## Frontend pages

- Seller registration (farmer or stallholder) and stall profile.

## Be ready to explain

- Why Seller is abstract and how Farmer and Stallholder differ.
- How Matching gets stall details from your service.
