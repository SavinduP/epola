# ePola

ePola helps buyers at a wholesale produce market, such as the Dambulla Economic Centre, find what they need and buy a full list across stalls the smart way. Sellers post the produce they have today; a buyer enters a basket, a budget and how many stalls they will visit, and ePola suggests the lowest-total, fewest-stalls and one-stop options. Buyers can hold stock for 20 minutes, and everyone can see today's market prices.

The full plan, features and business rules are in [docs/project-plan.md](docs/project-plan.md).

## Tech stack

- **Java 21 + Spring Boot 4.2** for six microservices: Auth, Seller, Listing, Matching, Hold and Price, each with its **own database**
- **Spring Cloud Gateway** as the single entry point and **Netflix Eureka** for service discovery
- **MariaDB (XAMPP)** running locally on each laptop, one database per service
- **React + Vite + Tailwind CSS** for the web app, talking to the services only through the gateway
- **Swagger UI** and **Postman** for API testing, **JUnit** for unit tests, **Maven** for builds

## Architecture

```
React + Tailwind web app (5173)
            │
            ▼
      API Gateway (8080) ◄──► Eureka Server (8761)
            │
  ┌─────────┼──────────┬──────────┬──────────┬──────────┐
  ▼         ▼          ▼          ▼          ▼          ▼
 Auth     Seller     Listing   Matching     Hold      Price
 8081      8082       8083       8084       8085       8086
```

Every service has its own database. Matching calls Listing and Seller, Hold calls Listing, and Price reads from Listing, all over REST. Routes, service-to-service calls and a full request walk-through are in [docs/architecture.md](docs/architecture.md).

**Step-by-step guides for each team member are in [docs/members/](docs/members/).** Start with your own guide.

## Getting started (every team member)

You need [JDK 21](https://adoptium.net/), [XAMPP](https://www.apachefriends.org/), [Node.js 22](https://nodejs.org/), Git and IntelliJ IDEA.

1. Clone the repo and make your own branch:
   ```bash
   git clone https://github.com/SavinduP/epola.git
   cd epola
   git checkout -b feature/<your-part>
   ```

2. Start the database. Open the XAMPP Control Panel and start **MySQL**, then open `http://localhost/phpmyadmin` and create these databases (collation `utf8mb4_unicode_ci`):
   ```
   epola_auth   epola_seller   epola_listing   epola_matching   epola_hold   epola_price
   ```
   You don't create tables: each service creates its own when it starts.

3. Open the `epola` folder in IntelliJ. For each service you need, right-click its `pom.xml` and choose **Add as Maven Project**.

4. Start the backend **in this order**:
   1. `eureka-server` (wait until the log says *Started*)
   2. the services you need, for example `auth-service`, `listing-service`
   3. `api-gateway`

   Open `http://localhost:8761` and check every running service is listed.

5. Start the web app:
   ```bash
   cd frontend
   npm install
   npm run dev
   ```
   Open `http://localhost:5173` and sign in with a test account below.

### Test accounts (local only, from the demo data)

All use the password `demo1234`.

| Email | Role |
|---|---|
| `buyer@epola.demo` | Buyer (Nimal Stores) |
| `seller@epola.demo` | Seller, stall owner (Sunil Perera, stall B-12) |
| `farmer@epola.demo` | Seller, farmer (K. Bandara, farmer zone A) |

You can also register new accounts in the app.

### Useful local pages

| Page | URL |
|---|---|
| Web app | `http://localhost:5173` |
| Eureka dashboard | `http://localhost:8761` |
| API Gateway | `http://localhost:8080/api/...` |
| phpMyAdmin | `http://localhost/phpmyadmin` |
| Auth Swagger | `http://localhost:8081/swagger-ui.html` |
| Seller Swagger | `http://localhost:8082/swagger-ui.html` |
| Listing Swagger | `http://localhost:8083/swagger-ui.html` |
| Matching Swagger | `http://localhost:8084/swagger-ui.html` |
| Hold Swagger | `http://localhost:8085/swagger-ui.html` |
| Price Swagger | `http://localhost:8086/swagger-ui.html` |

## Team

| Member | GitHub | Part |
|---|---|---|
| Savindu (lead) | [@SavinduP](https://github.com/SavinduP) | Eureka, API Gateway, Auth Service, integration |
| [MEMBER 2] | @TBD | Seller Service, demo data |
| [MEMBER 3] | @TBD | Listing Service |
| [MEMBER 4] | @TBD | Matching Service |
| [MEMBER 5] | @TBD | Hold Service |
| [MEMBER 6] | @TBD | Price Service, Postman collection |
| [MEMBER 7] | @TBD | Frontend (React + Tailwind) |

Before you start coding, read [docs/conventions.md](docs/conventions.md): package structure, API rules, error format and the Git workflow everyone follows.
