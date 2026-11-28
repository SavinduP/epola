# ePola — Architecture

Every request goes through the API Gateway, which finds each service through Eureka. Each service follows Controller → Service → Repository layers and owns its own database.

```
Browser (PC / phone)
        │
        ▼
Frontend (React + Tailwind)  :5173
        │  all requests
        ▼
API Gateway                     :8080  ──looks up──▶  Eureka Server :8761
        │  routes /api/**                                  ▲
        ▼                                                  │ every service registers
┌───────────────────────────────────────────────────────────┐
│ Auth :8081      Matching :8084 ⭐      Hold :8085          │
│ Seller :8082    Listing :8083          Price :8086         │
│              (each with its own database)                 │
└───────────────────────────────────────────────────────────┘
```

## Services

| Service | Port | Database | Responsibility |
|---|---|---|---|
| eureka-server | 8761 | – | Service registry |
| api-gateway | 8080 | – | Single entry point, routing, token check, role rules |
| auth-service | 8081 | `epola_auth` | Register, login, roles (BUYER / SELLER), issues tokens |
| seller-service | 8082 | `epola_seller` | Farmer and stallholder profiles, stalls, zones |
| listing-service | 8083 | `epola_listing` | Today's stock, prices, minimum sale, expiry, reserve |
| matching-service | 8084 | `epola_matching` | Basket → three buying options |
| hold-service | 8085 | `epola_hold` | 20-minute holds, accept / decline, expiry |
| price-service | 8086 | `epola_price` | Daily averages, trends, price tips |
| frontend | 5173 | – | React + Tailwind web UI for buyers and sellers (Member 7) |

## Gateway routes

| Path | Service |
|---|---|
| `/api/auth/**` | auth-service |
| `/api/sellers/**`, `/api/stalls/**` | seller-service |
| `/api/listings/**` | listing-service |
| `/api/matches/**` | matching-service |
| `/api/holds/**` | hold-service |
| `/api/prices/**` | price-service |

## Calls between services (REST)

| Caller | Calls | Why |
|---|---|---|
| matching-service | listing-service | Gets live listings for the requested produce |
| matching-service | seller-service | Gets stall numbers and zones for the options |
| hold-service | listing-service | Reserves and releases stock |
| price-service | listing-service | Reads listing prices to compute averages |

The React frontend is not a Spring service and does not register with Eureka; it calls only the gateway, which allows it through CORS.

Services find each other by name through Eureka (for example `http://listing-service`), never by a hard-coded port.

## Example request flow: "Find best options"

1. The buyer submits a basket on the frontend.
2. The frontend sends `POST /api/matches` to the gateway (port 8080).
3. The gateway checks the buyer's token and role, asks Eureka where `matching-service` is, and forwards the request.
4. Matching calls `listing-service` for live listings and `seller-service` for stall details.
5. Matching runs its three strategies and returns the options.
6. The frontend shows the options to the buyer.
