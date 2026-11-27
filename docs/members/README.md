# Team: who does what

Each member owns **one part** and builds the **frontend pages for that part**, using the shared layout, components and theme from Member 7. Read your own guide first, then [../conventions.md](../conventions.md) and [../architecture.md](../architecture.md).

| # | Member | Guide | Owns | Port | Database | Branch |
|---|---|---|---|---|---|---|
| 1 | Savindu (lead) | [gateway-auth.md](gateway-auth.md) | Eureka Server, API Gateway, Auth Service, integration | 8761, 8080, 8081 | `epola_auth` | `feature/gateway`, `feature/auth-service` |
| 2 | [MEMBER 2] | [seller-service.md](seller-service.md) | Seller Service, demo data | 8082 | `epola_seller` | `feature/seller-service` |
| 3 | [MEMBER 3] | [listing-service.md](listing-service.md) | Listing Service | 8083 | `epola_listing` | `feature/listing-service` |
| 4 | [MEMBER 4] | [matching-service.md](matching-service.md) | Matching Service (core feature) | 8084 | `epola_matching` | `feature/matching-service` |
| 5 | [MEMBER 5] | [hold-service.md](hold-service.md) | Hold Service | 8085 | `epola_hold` | `feature/hold-service` |
| 6 | [MEMBER 6] | [price-service.md](price-service.md) | Price Service, Postman collection and API testing | 8086 | `epola_price` | `feature/price-service` |
| 7 | [MEMBER 7] | [frontend.md](frontend.md) | Frontend lead (React + Tailwind) | 5173 | – | `feature/frontend` |

## 1 · Savindu: Eureka, API Gateway, Auth, integration lead
- **Eureka Server** (done ✅): the registry every service registers with.
- **API Gateway:** routes every `/api/**` request to the right service, checks the login token, applies role rules (only sellers manage listings, only buyers request holds), returns a clear 503 when a service is down, and allows the React app through CORS.
- **Auth Service:** register and log in buyers and sellers, BCrypt passwords, issue tokens.
- **Lead:** reviews and merges Pull Requests, keeps gateway routes up to date, runs the whole system end to end, collects contributions for the report.
- **Pages:** Login and Register logic (layout by Member 7).

## 2 · [MEMBER 2]: Seller Service and demo data
- Seller profiles: abstract `Seller` with `Farmer` and `Stallholder` subclasses (our main inheritance example), stall numbers, market zones.
- Gives Matching the stall number and zone for each seller.
- **Demo data:** realistic sample sellers, listings and prices so the presentation demo looks real.
- **Pages:** Seller registration and stall profile.

## 3 · [MEMBER 3]: Listing Service
- Today's stock: produce, quantity, price per kg, minimum sale, quality notes.
- Search and filter, "Still available" / "Sold out", automatic expiry of unconfirmed listings.
- Reserve and release stock for holds. **Every other service depends on this one, so finish its API first.**
- **Pages:** Browse produce, listing details, seller's My listings, add / edit listing.

## 4 · [MEMBER 4]: Matching Service ⭐
- The core feature: turns a buyer's basket into three buying options.
- One `MatchingStrategy` interface with three implementations (Strategy pattern): lowest total, fewest stalls, one stop.
- Respects stock, minimum sale, budget and stall limit; shows what can be bought when stock is short.
- Calls Listing (live stock) and Seller (stall details).
- **Pages:** Build a basket, Match results.

## 5 · [MEMBER 5]: Hold Service
- Lets a buyer hold stock for 20 minutes; the seller accepts or declines.
- Holds expire and release stock automatically; the same stock can never be held twice.
- Calls Listing to reserve and release stock.
- **Pages:** "Hold for 20 min" button, buyer's My holds, seller's Hold requests.

## 6 · [MEMBER 6]: Price Service and API testing
- Daily average, lowest and highest price per produce, 7-day trends, seller price tips.
- Reads prices from Listing.
- **Postman collection:** one shared collection with a folder per service; checks every service's APIs, including error cases, before each integration.
- **Pages:** Today's prices, price cards on the dashboards.

## 7 · [MEMBER 7]: Frontend lead (React + Tailwind)
- The `frontend` React app everyone's pages live in.
- Tailwind theme (green `#176B3A`, yellow `#F2B705`, fonts), main layout, routing and navigation by role, shared components.
- One API client that calls the gateway and sends the login token.
- Welcome, Login / Register screens, buyer and seller dashboards.
- Responsive design and accessibility (our HCI evidence for the report).

## What depends on what

```
Listing (3) ──► Matching (4), Hold (5), Price (6)
Seller (2)  ──► Matching (4)
Auth (1)    ──► Gateway (1) ──► Frontend (7) ──► everyone's pages
```

## Timeline

| Week | Work |
|---|---|
| 1 | Listing, Seller, Auth, Price, Gateway, frontend layout and theme. Matching and Hold build their own logic with sample data |
| 2 | Matching and Hold connect to Listing and Seller; all gateway routes added |
| 3 | Frontend pages, validation, error handling, Swagger, tests |
| 4 | Report, architecture diagram, slides, recording. Submit by 16 Dec, 4:00 PM |
