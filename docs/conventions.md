# ePola — Team Conventions

Everyone follows these rules so the services fit together and the report can show one consistent design.

## Assignment rules

- **Write your own code.** Generative AI may be used only for idea generation, planning, code architecture, research, language refinement, code review and testing support (A1–A6, A9). Declare every use on the Generative AI Declaration form.
- Reference any code taken from outside sources in a comment.
- Commit your own work from your own GitHub account, often and with clear messages.
- Be able to explain your own part **and** how the whole system works.
- Deadline: **16 December 2026, 4:00 PM** Sri Lanka time.

## Versions

| Item | Version |
|---|---|
| JDK | 21 |
| Spring Boot | 4.1.3 (pinned in the root `pom.xml`) |
| Spring Cloud | 2025.1.5 (pinned in the root `pom.xml`) |
| Build | Maven, with the wrapper `mvnw.cmd` in the repo root |
| Config file | `application.yml` |

## Creating a service (start.spring.io)

| Field | Value |
|---|---|
| Project | Maven |
| Language | Java |
| Spring Boot | 4.1.x (the root `pom.xml` decides the exact version) |
| Group | `lk.epola` |
| Artifact | e.g. `listing-service` |
| Package name | e.g. `lk.epola.listing` (**no hyphen**) |
| Packaging | Jar |
| Configuration | YAML |
| Java | 21 |

Business services add: **Spring Web, Spring Data JPA, MariaDB Driver, Validation, Eureka Discovery Client**, and **OpenFeign** if the service calls another service.
Add `springdoc-openapi-starter-webmvc-ui` to `pom.xml` by hand for Swagger UI (no version: the root `pom.xml` sets it).

After you unzip your module into the repo:

1. In your module's `pom.xml`, change `<parent>` to `lk.epola` / `epola` / `0.1.0` and remove the `<version>` lines and the `spring-cloud.version` property that Spring added.
2. Delete the module's own `mvnw`, `mvnw.cmd`, `.mvn/` and `HELP.md`. The repo has one wrapper at the root.
3. Add `<module><your-service></module>` to the root `pom.xml`.

The web app (Member 7) is a separate **React + Vite** app in `epola-web/`, not a Spring Boot project. Pages call services only through its API client and the gateway (`http://localhost:8080`), never a service port directly.

After extracting the zip, the folder must be `epola/<service-name>/pom.xml`, not `epola/<service-name>/<service-name>/pom.xml`.

## Package structure (every business service)

```
lk.epola.<service>
 ├─ controller/    REST endpoints only, no business logic
 ├─ service/       Interface + Impl, all business logic
 ├─ repository/    JpaRepository interfaces
 ├─ model/         JPA entities (private fields) and BaseEntity
 ├─ dto/           Request and response objects
 ├─ exception/     Custom exceptions + GlobalExceptionHandler
 ├─ client/        Classes that call other services
 └─ config/        Configuration classes
```

Controllers receive and return **DTOs**, never entities.

## application.yml (every business service)

Set these keys with your own values from the README ports table:

- `spring.application.name` = your service name, e.g. `listing-service`
- `server.port`
- `spring.datasource.url` = `jdbc:mariadb://localhost:3306/<your_database>?createDatabaseIfNotExist=true`
- `spring.datasource.username` = `root`, `spring.datasource.password` = empty
- `spring.jpa.hibernate.ddl-auto` = `update` (tables are created from entities; do not create tables by hand)
- `eureka.client.service-url.defaultZone` = `http://localhost:8761/eureka/`

## API rules

- Every path starts with `/api/`, plural nouns: `/api/listings`, `/api/listings/{id}`.
- `GET` reads, `POST` creates, `PUT` replaces, `PATCH` changes part, `DELETE` removes.
- Validate request bodies with `@Valid` and Bean Validation annotations.
- Prices are stored as whole rupees or `BigDecimal`, never `double`.

## Error format (every service)

Every error response has the same JSON shape, produced by a `@RestControllerAdvice`:

| Field | Example |
|---|---|
| `timestamp` | `2026-11-23T12:00:00` |
| `status` | `404` |
| `error` | `LISTING_NOT_FOUND` |
| `message` | `Listing 99 does not exist` |
| `path` | `/api/listings/99` |

| Situation | Status |
|---|---|
| Validation failed | 400 |
| Not logged in / bad token | 401 |
| Wrong role | 403 |
| ID not found | 404 |
| Not enough stock, listing expired | 409 |
| A service this one depends on is down | 503 |

## Git workflow

1. Never push straight to `main`.
2. Work on your own branch: `feature/<service-name>`.
3. Commit small and often with clear messages, e.g. `Add Listing entity and repository`.
4. When a part works, open a **Pull Request** to `main`. Savindu reviews and merges.
5. Pull `main` into your branch regularly so you stay up to date.
6. Never commit `.idea/`, `target/`, `node_modules/`, `.env` files or passwords.

## Done checklist (every service)

- [ ] Runs and shows on the Eureka dashboard
- [ ] Reachable through the gateway on port 8080
- [ ] Controller → Service → Repository layers, DTOs
- [ ] Validation and the shared error format
- [ ] Swagger UI works
- [ ] Requests added to the team Postman collection
- [ ] Unit tests for the service layer
- [ ] React pages for this service, using Member 7's layout, components and API client
- [ ] Your AI use written in `docs/ai-log.md`
- [ ] You can explain your service and how it talks to the others
