# ePola — Architecture

ePola is five Spring Boot microservices behind one API gateway, with Eureka for service discovery and a React web app. Every service owns its own MariaDB database.

```
          React + Vite web app (5173)
                     │  /api/**
                     ▼
          API Gateway (8080)  ◄──►  Discovery server / Eureka (8761)
                     │
   ┌──────────┬──────┴─────┬────────────┬────────────┐
   ▼          ▼            ▼            ▼            ▼
  User     Listing      Matching      Price       Seller
  8081      8082          8083         8085         8086
 user_db  listing_db  matching_db   price_db    seller_db
```

## Components

| Component | Port | Eureka name | Database | Owner |
|---|---|---|---|---|
| discovery-server | 8761 | `discovery-server` | none | Member 1 |
| api-gateway | 8080 | `api-gateway` | none | Member 2 |
| user-service | 8081 | `user-service` | `user_db` | Member 2 |
| listing-service | 8082 | `listing-service` | `listing_db` | Member 3 |
| matching-service | 8083 | `matching-service` | `matching_db` | Member 4 |
| price-service | 8085 | `price-service` | `price_db` | Member 5 |
| seller-service | 8086 | `seller-service` | `seller_db` | Member 1 |
| epola-web | 5173 | none | browser storage | Members 6 and 7 (core: Member 1) |

## Gateway routes

| Path | Service |
|---|---|
| `/api/auth/**`, `/api/users/**` | user-service |
| `/api/sellers/**` | seller-service |
| `/api/listings/**`, `/api/produce/**` | listing-service |
| `/api/match/**` | matching-service |
| `/api/prices/**`, `/api/reports/**` | price-service |

The gateway checks the JWT on every request except sign in and register, then passes the user on to the service in the `X-User-Id` and `X-User-Role` headers.

## Service-to-service calls

Services call each other with OpenFeign, through Eureka, on `/internal/**` endpoints. The gateway never routes `/internal`.

| Caller | Calls | Why |
|---|---|---|
| user-service | seller-service | create the seller profile when a seller registers |
| listing-service | seller-service | stall and seller details for a listing |
| matching-service | listing-service | today's listings and stock for a basket |
| price-service | listing-service | today's prices for the price board and trends |
| price-service (report) | matching-service | how often a stall appeared in buyers' options |

## Main design choices

- **Database per service:** no service reads another service's tables; it asks the owning service over REST.
- **Inheritance:** `Seller` is an abstract class with `Farmer` and `Stallholder` subclasses (seller-service).
- **Strategy pattern:** `MatchStrategy` with `LowestTotalStrategy`, `FewestStallsStrategy` and `OneStopStrategy` (matching-service).
- **Common error JSON** in every service: `timestamp`, `status`, `error`, `message`, `path`.

## API contracts

Services and pages talk to each other only through these paths and JSON shapes. Keep the paths and field names exactly as written, so code from different members fits together. How each service works inside is up to its owner.

### seller-service (Member 1)

`{id}` is always the seller's **user id**.

| Method and path | Called by | Request body | Response |
|---|---|---|---|
| `GET /api/sellers/me` | web: Stall profile page | | `SellerResponse` |
| `PUT /api/sellers/me` | web: Stall profile page | `UpdateSellerRequest` | `SellerResponse` |
| `GET /api/sellers/{id}` | web: buyer's Seller profile view | | `SellerResponse` |
| `POST /internal/sellers` | user-service, when a seller registers | `CreateSellerRequest` | `SellerSummary` (201) |
| `GET /internal/sellers/{id}` | listing-service, when a listing is created | | `SellerSummary` |

| JSON | Fields |
|---|---|
| `SellerResponse` | `id`, `type`, `displayName`, `phone`, `about`, `stallCode`, `zone`, `farmLocation`, `farmSize`, `locationLabel` |
| `SellerSummary` | `id`, `displayName`, `type`, `stallCode`, `locationLabel`, `phone` |
| `CreateSellerRequest` | `userId`, `type`, `displayName`, `phone`, `stallCode`, `zone`, `farmLocation`, `farmSize` |
| `UpdateSellerRequest` | `displayName`, `phone`, `about`, `stallCode`, `zone`, `farmLocation`, `farmSize` |

- `type` is the text `"FARMER"` or `"STALLHOLDER"`.
- `locationLabel` is `"Stall B-12, zone B"` for a stallholder and the farm location (for example `"Galewela"`) for a farmer.
- Stallholder-only fields are `null` for a farmer, and farmer-only fields are `null` for a stallholder.
- Validation (400): `phone` must look like `07XXXXXXXX`, `stallCode` like `B-12`, `zone` must be `A` to `D`.
