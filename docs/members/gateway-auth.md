# Member 1 (Savindu) — Eureka, API Gateway, Auth & security, integration

You own the parts that hold the system together: service discovery, the single entry point, security for every request, and merging everyone's work.

## 1. Eureka Server (port 8761) — done ✅

- Registry that every service registers with.
- Check: `http://localhost:8761` lists every running service.

## 2. API Gateway (port 8080)

**Initializr:** Gateway (Reactive), Eureka Discovery Client. Artifact `api-gateway`, package `com.epola.apigateway`.

**Build:**
- Routes for every service, using Eureka names (`lb://listing-service`), see [../architecture.md](../architecture.md).
- A **token filter**: every request except `/api/auth/**` must carry a valid token; reject others with 401.
- **Role rules** at the gateway:
  - Only SELLER can `POST/PUT/PATCH/DELETE` on `/api/listings/**` and `/api/sellers/**`.
  - Only BUYER can `POST /api/holds`.
  - Wrong role → 403.
- Pass the user's id and role to the services in request headers (e.g. `X-User-Id`, `X-User-Role`) so they know who is calling.
- When a service is down, return 503 in the shared error format instead of a raw error page.
- Enable **CORS** for the React app (`http://localhost:5173`): allow its origin, the `Authorization` header and the methods we use.

## 3. Auth Service (port 8081, database `epola_auth`)

**Initializr:** Spring Web, Spring Data JPA, MySQL Driver, Validation, Eureka Discovery Client. Add a JWT library and Spring Security Crypto (BCrypt) to `pom.xml`.

**Entity `User`:** id, name, email (unique), passwordHash, role (BUYER / SELLER), phone, createdAt.

**Endpoints:**

| Method | Path | Does |
|---|---|---|
| POST | `/api/auth/register` | Create a buyer or seller account |
| POST | `/api/auth/login` | Check password, return a token with id and role |
| GET | `/api/auth/me` | Current user's profile |

**Rules:**
- Email format and unique email checked; duplicate → 409.
- Password at least 8 characters; stored with BCrypt, never plain.
- Wrong email or password → 401 with one message for both (do not say which was wrong).

## 4. Integration lead

- Add members as GitHub collaborators; set up the Projects board.
- Review and merge Pull Requests into `main`.
- Keep the gateway routes up to date as services are added.
- Run the full system end to end every few days and report what breaks.
- Collect everyone's GitHub username and contribution for the report.

## Frontend pages

- Welcome, Login, Register (design: *1 · Welcome*).

## Be ready to explain

- What service discovery is and why we use it instead of fixed ports.
- How a request travels: browser → frontend → gateway → Eureka → service → database.
- How the token is created at login and checked at the gateway.
- Why passwords are hashed.
