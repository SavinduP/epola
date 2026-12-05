# ePola

Smart buying at the **Dambulla Economic Centre**. PUSL2109 Group 7 project: a Spring Boot microservice backend and a React web app for buyers and sellers.

Sellers (stallholders and farmers) post the produce they have today. A buyer enters a basket, a budget and how many stalls they want to visit, and ePola suggests three ways to buy it: **lowest total**, **fewest stalls** and **one stop**. Everyone can see today's market prices and price trends, and sellers get a simple sales report.

## Team and parts

| Member | Name | GitHub | Backend part | Web part |
|---|---|---|---|---|
| Member 1 (lead) | Savindu | @SavinduP | `seller-service` (Seller → Farmer / Stallholder), `discovery-server` (Eureka), root `pom.xml` | Web core: routing (`App.jsx`), API client, auth context, hooks; Stall profile page |
| Member 2 | Dinal Perera | @JustIzuya | `user-service` (register, login, JWT, BCrypt) and `api-gateway` (routes, JWT filter, CORS) | none |
| Member 3 | Sathira Dilmith | @Sathiradilmith22 | `listing-service` (produce catalogue, listings, search and filters) | My listings page |
| Member 4 | Kaminda Kavisara | @kamindakavisara | `matching-service` (3 match strategies, Strategy pattern) | none |
| Member 5 | Komul Harana | @KomulHarana9 | `price-service` (prices, trends and the seller report) | Prices page, Seller dashboard page |
| Member 6 | Vinuki Thisara | @vinukithisara2006-pixel | none | Buyer pages: Find produce, Listing details, Shop, Basket & options, Seller profile view, and their components (basket context, kg stepper, bottom sheet, data table, produce icon, status pill) |
| Member 7 | Saurika Kalhara | @Saurikakalhara11 | none | App layout and theme styles, shared components (form fields, toast, loading/empty/error states, icons), Sign in / Create account page, 404 page |

Members 1–5 also add the Postman requests for their own service (one folder per service: one success and two error requests).

## Tech stack

- **Java 21**, **Spring Boot 4.1.3**, **Spring Cloud 2025.1.5** (pinned in the root `pom.xml`)
- **Netflix Eureka** for service discovery, **Spring Cloud Gateway** as the single entry point
- **OpenFeign** for service-to-service calls
- **MariaDB (XAMPP)**, one database per service, created automatically on first start
- **React + Vite** web app that talks only to the gateway
- **Swagger UI**, **Postman**, **JUnit 5 + Mockito**, **Maven**

## Architecture

```
          React + Vite web app (5173)
                     │  /api/**
                     ▼
          API Gateway (8080)  ◄──►  Eureka Server (8761)
                     │
   ┌──────────┬──────┴─────┬────────────┬────────────┐
   ▼          ▼            ▼            ▼            ▼
  User     Listing      Matching      Price       Seller
  8081      8082          8083         8085         8086
 user_db  listing_db  matching_db   price_db    seller_db
```

The web app only calls the gateway (`/api/**`). Services call each other's `/internal/**` endpoints through Eureka; the gateway never routes `/internal`.

| Component | Port | Eureka name | Database | Gateway routes |
|---|---|---|---|---|
| discovery-server | 8761 | `discovery-server` | none | none |
| api-gateway | 8080 | `api-gateway` | none | all `/api/**` |
| user-service | 8081 | `user-service` | `user_db` | `/api/auth/**`, `/api/users/**` |
| listing-service | 8082 | `listing-service` | `listing_db` | `/api/listings/**`, `/api/produce/**` |
| matching-service | 8083 | `matching-service` | `matching_db` | `/api/match/**` |
| price-service | 8085 | `price-service` | `price_db` | `/api/prices/**`, `/api/reports/**` |
| seller-service | 8086 | `seller-service` | `seller_db` | `/api/sellers/**` |

## Coding rules (everyone)

- Base package: **`lk.epola.<service>`**, for example `lk.epola.seller`.
- Versions live only in the root `pom.xml`. Your module's `pom.xml` uses `lk.epola:epola:0.1.0` as its parent and gives no versions for Spring dependencies.
- Same layers in every service: `controller`, `service` (interface + Impl), `repository`, `model`, `dto`, `client`, `exception`, `config`.
- Database URL: `jdbc:mariadb://localhost:3306/<db>?createDatabaseIfNotExist=true`, user `root`, empty password, `ddl-auto=update`.
- Every error returns the same JSON: `timestamp`, `status`, `error`, `message`, `path`.
- Each service has Swagger UI at `http://localhost:<port>/swagger-ui/index.html` and its own unit tests.

## Getting started

You need **JDK 21**, **XAMPP**, **Node.js 22 or 24**, **Git** and **IntelliJ IDEA**. Maven does not need to be installed: use the wrapper (`mvnw.cmd`).

1. Clone the repo and make your own branch:
   ```
   git clone https://github.com/SavinduP/epola.git
   cd epola
   git checkout -b feature/<your-service>
   ```
2. Create your service with [start.spring.io](https://start.spring.io) (Maven, Java 21, Group `lk.epola`, Artifact `<your-service>`) and unzip it into the repo folder. Then:
   - in your module's `pom.xml`, change `<parent>` to `lk.epola` / `epola` / `0.1.0` and remove the version lines Spring added;
   - delete the module's own `mvnw`, `mvnw.cmd`, `.mvn` and `HELP.md` (the repo has one wrapper at the root);
   - add `<module><your-service></module>` to the root `pom.xml`.
3. Write your part, commit small steps often and push your branch:
   ```
   git add .
   git commit -m "Short message about what you did"
   git push -u origin feature/<your-service>
   ```
4. Open a **pull request** to `main` on GitHub. Nobody pushes straight to `main`.

Never commit `target/`, `.idea/`, `node_modules/`, `.env` or passwords.

## Run it

1. Start **MySQL** in the XAMPP Control Panel (Apache is not needed). The services create their databases on first start; `db/create-databases.sql` is there to create them by hand in phpMyAdmin.
   Build everything once with `.\mvnw.cmd -DskipTests package`.
2. Run **discovery-server** first and wait until http://localhost:8761 opens.
3. Run the five services: user, seller, listing, matching, price.
4. Run **api-gateway**.
5. Start the web app:
   ```
   cd epola-web
   npm install
   npm run dev
   ```
   Open http://localhost:5173.

Check: the Eureka dashboard lists 6 applications (5 services + the gateway).

## Shared rules between services

These rules keep the services working together. Every member follows them in their own code.

### Ids and the signed-in user

- The gateway checks the JWT and passes the user on in the `X-User-Id` and `X-User-Role` headers. Services read the user from these headers, never from the request body.
- **"Seller id" always means the seller's user id** (the same number as in user-service), so seller-service, listing-service, matching-service and price-service all use one id per seller.

### Test accounts (seed data in user-service)

All test accounts use the password **`Epola@123`**.

| User id | Account | Email | Role |
|---|---|---|---|
| 1 | Nimal Stores | nimal@epola.test | Buyer |
| 2 | Green Leaf Hotel | greenleaf@epola.test | Buyer |
| 3 | Sunil Perera, stall B-12, zone B | sunil@epola.test | Seller (stallholder) |
| 4 | Ruwan Bandara, stall A-05, zone A | ruwan@epola.test | Seller (stallholder) |
| 5 | Chamari Silva, stall C-03, zone C | chamari@epola.test | Seller (stallholder) |
| 6 | Dinesh Kumara, stall D-02, zone D | dinesh@epola.test | Seller (stallholder) |
| 7 | Kamal Farm, Galewela | kamal@epola.test | Seller (farmer) |
| 8 | Saman's Hill Farm, Nuwara Eliya | saman@epola.test | Seller (farmer) |

### Seed data per service

Each service loads its own test data on start in `config/SeedData.java`, only when its table is empty. Services refer to each other's rows by id, so keep these ids the same:

| Service | Owner | Seed data |
|---|---|---|
| user-service | Member 2 | the 8 accounts above (user ids 1 to 8) |
| seller-service | Member 1 | 6 seller profiles for users 3 to 8 |
| listing-service | Member 3 | 15 produce items (produce ids 1 to 15) and listings for today |
| matching-service | Member 4 | one previous basket for Nimal Stores (user 1) |
| price-service | Member 5 | 7 days of price history before today |

The ids are only right on a fresh database. To start again, drop the five databases in phpMyAdmin and restart the services.

### Common error format

Every service returns errors in the same JSON shape, from its `GlobalExceptionHandler`:

```json
{ "timestamp": "2026-12-09T09:41:12", "status": 404, "error": "NOT_FOUND",
  "message": "Listing 5 was not found", "path": "/api/listings/5" }
```

| Code | Status | When |
|---|---|---|
| `VALIDATION_FAILED` | 400 | a request field is missing or wrong (add a `fields` map with one message per field) |
| `UNAUTHORIZED` | 401 | no token or a bad token |
| `FORBIDDEN` | 403 | wrong role |
| `NOT_FOUND` | 404 | the id does not exist |
| `CONFLICT` | 409 | not enough stock, or two edits at once |
| `RULE_BROKEN` | 422 | a business rule is broken |
| `SERVICE_UNAVAILABLE` | 503 | a service this one calls is down |

### Useful options

- **Swagger UI** for each service: `http://localhost:<port>/swagger-ui/index.html`
- **JWT secret:** user-service and api-gateway read the `EPOLA_JWT_SECRET` environment variable (at least 32 characters). Both must use the same value; a development default is fine for the demo.
- **Different MySQL port or password:** add `--spring.datasource.url=...` or `--spring.datasource.password=...` to the run configuration.

## Project layout

```
epola/
 ├─ pom.xml            root: pins Spring Boot 4.1.3, Spring Cloud 2025.1.5, springdoc, jjwt
 ├─ mvnw, mvnw.cmd, .mvn/  Maven wrapper
 ├─ discovery-server/  Eureka service discovery
 ├─ api-gateway/       routes, JWT filter, CORS
 ├─ user-service/  seller-service/  listing-service/
 ├─ matching-service/  price-service/
 ├─ epola-web/         React + Vite web app
 ├─ postman/           Postman collection and environment
 ├─ db/create-databases.sql
 └─ docs/              architecture, conventions and AI use log
```

## AI use

AI tools were used for planning, explanations and UI design ideas. Every use is recorded in `docs/ai-log.md`, as the module brief requires.
