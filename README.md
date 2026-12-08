# ePola

Smart buying at the Dambulla Economic Centre. PUSL2109 Group 7 project: a Spring Boot microservice backend and a React web app for buyers and sellers.

Sellers (stallholders and farmers) post the produce they have today. A buyer enters a basket, a budget and how many stalls they want to visit, and ePola suggests three ways to buy it: **lowest total**, **fewest stalls** and **one stop**. Everyone can see today's market prices and trends, and sellers get a simple sales report.

The design is in [docs/architecture.md](docs/architecture.md), the team rules in [docs/conventions.md](docs/conventions.md), and AI use is logged in [docs/ai-log.md](docs/ai-log.md).

## Team and parts

| Member | Name | GitHub | Backend part | Web part |
|---|---|---|---|---|
| Member 1 (lead) | Savindu | @SavinduP | `seller-service` (Seller → Farmer / Stallholder), `discovery-server` (Eureka), root `pom.xml` | Web core: routing (`App.jsx`), API client, auth context, hooks; Stall profile page |
| Member 2 | Dinal Perera | @JustIzuya | `user-service` (register, login, JWT, BCrypt) and `api-gateway` (routes, JWT filter, CORS) | none |
| Member 3 | Sathira Dilmith | @Sathiradilmith22 | `listing-service` (produce catalogue, listings, search and filters) | My listings page |
| Member 4 | Kaminda Kavisara | @kamindakavisara | `matching-service` (3 match strategies, Strategy pattern) | none |
| Member 5 | Komul Harana | @KomulHarana9 | `price-service` (prices, trends and the seller report) | Prices page, Seller dashboard page |
| Member 6 | Vinuki Thisara | @vinuki2006 | none | Buyer pages: Find produce, Shop, Listing details, Basket & options, and their components (basket context, kg stepper, data table, produce icon, status pill) |
| Member 7 | Saurika Kalhara | @Saurikakalhara11 | none | App layout and theme styles (tokens, global and page styles), top bar (AppShell), shared components (icons, form fields, page bits), Sign in / Create account page |
| Member 8 | Abhi | @Abhiiman | none | Shared components (loading/empty/error states, toast, bottom sheet), 404 page, UI gallery page, Seller profile view |

Members 1–5 also add the Postman requests for their own service (one folder per service: one success and two error requests).

## What runs where

| Component | Port | Eureka name | Database |
|---|---|---|---|
| Eureka discovery server | 8761 | `discovery-server` | none |
| API gateway | 8080 | `api-gateway` | none |
| user-service | 8081 | `user-service` | `user_db` |
| listing-service | 8082 | `listing-service` | `listing_db` |
| matching-service | 8083 | `matching-service` | `matching_db` |
| price-service | 8085 | `price-service` | `price_db` |
| seller-service | 8086 | `seller-service` | `seller_db` |
| Web app (Vite dev / preview) | 5173 / 4173 | n/a | browser storage (session, basket) |
| XAMPP MariaDB | 3306 | n/a | the 5 databases above |

The web app only talks to the gateway (`/api/**`). Services call each other's `/internal/**` endpoints directly through Eureka; the gateway never routes `/internal`.

### Gateway routes

| Path | Service |
|---|---|
| `/api/auth/**`, `/api/users/**` | user-service |
| `/api/sellers/**` | seller-service |
| `/api/listings/**`, `/api/produce/**` | listing-service |
| `/api/match/**` | matching-service |
| `/api/prices/**`, `/api/reports/**` | price-service |

The gateway checks the JWT and passes the user on in the `X-User-Id` and `X-User-Role` headers. **"Seller id" everywhere means the seller's user id.**

## Requirements

- **Java 21** (`java -version` must say 21)
- **XAMPP** with MySQL (MariaDB) started in the XAMPP Control Panel. Apache is not needed.
- **Node 22 or 24 LTS** for the web app
- IntelliJ IDEA and Postman are recommended. Maven does not need to be installed: use the wrapper (`mvnw`).

## Run it

### Once, after you clone or pull

1. Open the **`epola` root folder** in IntelliJ (not only your service folder).
2. In the **Maven** tab on the right, click **Reload All Maven Projects** (the circle arrows) and wait until it finishes.
3. Start **MySQL** in the XAMPP Control Panel. If it will not start because port 3306 is in use, stop the `MySQL80` Windows service in `services.msc`.

### Every time, in IntelliJ

1. **XAMPP:** MySQL must be green (port 3306). The services create their own databases on first start; `db/create-databases.sql` is there to create them by hand in phpMyAdmin.
2. **Eureka:** open `discovery-server/src/main/java/lk/epola/discovery/DiscoveryServerApplication.java` and click the green **Run** arrow next to the class. Wait for `Started DiscoveryServerApplication`, then open **http://localhost:8761**. You should see the Eureka dashboard with "No instances available".
3. **Your service:** keep Eureka running, open your `...Application.java` (for example `ListingServiceApplication.java`) and click **Run**. Refresh http://localhost:8761: your service should be listed as **UP**.
4. **Full demo:** run user, seller, listing, matching and price the same way, then **api-gateway** last.
5. **Web app:**
   ```powershell
   cd epola-web
   npm install
   npm run dev
   ```
   Open http://localhost:5173. Vite forwards `/api` to the gateway on :8080.

Check: the Eureka dashboard lists 6 applications (5 services + gateway), and `GET http://localhost:8080/api/produce` answers 401 without a token.

### From the command line instead

Build everything once:
   ```powershell
   .\mvnw.cmd -DskipTests package
   ```
Then start in this order, each in its own terminal (or use IntelliJ run configurations):
   ```powershell
   java -jar discovery-server\target\discovery-server-0.1.0.jar
   ```
   Wait until http://localhost:8761 opens, then start the five services and the gateway:
   ```powershell
   java -Xmx256m -jar user-service\target\user-service-0.1.0.jar
   java -Xmx256m -jar seller-service\target\seller-service-0.1.0.jar
   java -Xmx256m -jar listing-service\target\listing-service-0.1.0.jar
   java -Xmx256m -jar matching-service\target\matching-service-0.1.0.jar
   java -Xmx256m -jar price-service\target\price-service-0.1.0.jar
   java -Xmx256m -jar api-gateway\target\api-gateway-0.1.0.jar
   ```
   You can also run one module from source: `.\mvnw.cmd -pl listing-service spring-boot:run`.

## Useful options

- **Different database port or password:** add `--spring.datasource.url=jdbc:mariadb://localhost:3307/listing_db?createDatabaseIfNotExist=true` or `--spring.datasource.password=...` to the run configuration or the `java -jar` line.
- **JWT secret:** set the `EPOLA_JWT_SECRET` environment variable (at least 32 characters) for both user-service and the gateway. A development default is built in.
- **Swagger UI** for each service: `http://localhost:<port>/swagger-ui/index.html`.

## Test accounts

All seed accounts use the password **`Epola@123`**.

| User id | Account | Email | Role |
|---|---|---|---|
| 1 | Nimal Stores (Nimal Fernando) | nimal@epola.test | Buyer |
| 2 | Green Leaf Hotel (Ayesha Perera) | greenleaf@epola.test | Buyer |
| 3 | Sunil Perera, stall B-12, zone B | sunil@epola.test | Seller (stallholder) |
| 4 | Ruwan Bandara, stall A-05, zone A | ruwan@epola.test | Seller (stallholder) |
| 5 | Chamari Silva, stall C-03, zone C | chamari@epola.test | Seller (stallholder) |
| 6 | Dinesh Kumara, stall D-02, zone D | dinesh@epola.test | Seller (stallholder) |
| 7 | Kamal Farm (Kamal Herath), Galewela | kamal@epola.test | Seller (farmer) |
| 8 | Saman's Hill Farm (Saman Wijesinghe), Nuwara Eliya | saman@epola.test | Seller (farmer) |

## Seed data

Each service loads its own seed data on start (`config/SeedData.java`):

| Service | Seed |
|---|---|
| user | the 8 accounts above (only into an empty table) |
| seller | 6 seller profiles for users 3–8 |
| listing | 15 produce items; 31 listings for **today**, added whenever today has none |
| matching | a previous basket for Nimal Stores (tomato 100, carrot 50, beans 30 kg; budget Rs 45,000) |
| price | 7 days of price history before today (missing days are filled in on every start) |

The services refer to each other's seed rows by id: users 1–8 and produce 1–15. These ids are only right on a **fresh** database. To start again cleanly, drop the five databases (see the end of `db/create-databases.sql`) and restart the services.

**"Seller id" everywhere means the seller's user id**, because that is what the gateway passes on in `X-User-Id`.

## Project layout

```
epola/
 ├─ pom.xml               root: pins Spring Boot 4.1.3, Spring Cloud 2025.1.5, springdoc, jjwt
 ├─ mvnw, mvnw.cmd, .mvn/ Maven wrapper (no Maven install needed)
 ├─ discovery-server/     Eureka
 ├─ api-gateway/          routes, JWT filter, CORS
 ├─ user-service/  seller-service/  listing-service/
 ├─ matching-service/  price-service/
 ├─ epola-web/            React + Vite web app
 ├─ postman/              Postman collection and environment
 ├─ db/create-databases.sql
 └─ docs/                 architecture.md, conventions.md, ai-log.md
```

Every service uses the same packages under `lk.epola.<service>`: `controller`, `service` (interface + Impl), `repository`, `model` (entities, `BaseEntity`), `dto`, `client` (Feign clients and `RemoteErrorDecoder`), `exception` (`ApiException`, `GlobalExceptionHandler` and the common error JSON `ApiError`), `config` (seed data, OpenAPI).

## Common error format

```json
{ "timestamp": "2026-12-09T09:41:12", "status": 422, "error": "RULE_BROKEN",
  "message": "Minimum order cannot be more than the quantity", "path": "/api/listings/12" }
```

Code throws one exception type, for example `throw ApiException.notFound("Listing 5 was not found")`; `GlobalExceptionHandler` turns it into this JSON. Codes: `VALIDATION_FAILED` (400, with `fields`), `UNAUTHORIZED` (401), `FORBIDDEN` (403), `NOT_FOUND` (404), `CONFLICT` (409, two edits of the same listing at once), `RULE_BROKEN` (422), `SERVICE_UNAVAILABLE` (503).

## Coding rules (everyone)

- Base package: **`lk.epola.<service>`**, for example `lk.epola.listing`.
- Versions live only in the root `pom.xml`. Your module's `pom.xml` uses `lk.epola:epola:0.1.0` as its parent and gives no versions for Spring dependencies.
- Database URL: `jdbc:mariadb://localhost:3306/<db>?createDatabaseIfNotExist=true`, user `root`, empty password, `ddl-auto=update`.
- Each service has Swagger UI and its own unit tests.

## Getting started (Git workflow)

1. Clone the repo and make your own branch:
   ```
   git clone https://github.com/SavinduP/epola.git
   cd epola
   git checkout -b feature/<your-part>
   ```
   Web members start from the `web` branch instead: `git checkout web`, `git pull`, then make your branch.
2. Backend: create your service with [start.spring.io](https://start.spring.io) (Maven, Java 21, Group `lk.epola`, Artifact `<your-service>`) and unzip it into the repo folder. Then:
   - in your module's `pom.xml`, change `<parent>` to `lk.epola` / `epola` / `0.1.0` and remove the version lines Spring added;
   - delete the module's own `mvnw`, `mvnw.cmd`, `.mvn` and `HELP.md` (the repo has one wrapper at the root);
   - add `<module><your-service></module>` to the root `pom.xml`.
3. Write your part yourself, commit small steps often and push your branch:
   ```
   git add <your files>
   git commit -m "Short message about what you did"
   git push -u origin feature/<your-part>
   ```
4. Open a **pull request**: backend to `main`, web to `web`. Post the link (and an Eureka screenshot for a service) in the group. **Do not click "Merge pull request"**: Savindu reviews and merges.

Never commit `target/`, `.idea/`, `node_modules/`, `.env` or passwords.

## AI use

AI tools were used for planning, explanations, code review and UI design ideas, and a reference project was used to agree on the structure. Every use is recorded in [docs/ai-log.md](docs/ai-log.md), as the module brief requires.
