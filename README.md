# SmartERP

Cloud-based Billing, Inventory & Accounting Management System (inspired by TallyPrime).

## Tech Stack
Java 21 · Spring Boot 3.5 · Spring Security · JWT · Spring Data JPA · PostgreSQL · Hibernate · Lombok · MapStruct · Bean Validation · springdoc OpenAPI · Apache POI · JasperReports · Docker · Gradle

## Modules (delivery order)
0. Foundation (build, config, common, exception, security)  — **done**
1. Authentication & Authorization (user + auth)              — **done**
2. Multi-Company Management — _pending approval_
3. Ledger Management
4. Inventory Management
5–9. Vouchers (Purchase / Sales / Payment / Receipt / Journal)
10. GST Management
11. Banking Operations
12. Financial Reports (JasperReports + Apache POI)
13. Dashboard Analytics

## Run locally (Docker)
```bash
docker compose up --build
```
App: http://localhost:8080  ·  Swagger UI: http://localhost:8080/swagger-ui.html

## Run locally (without Docker)
1. Start PostgreSQL and create db/user `smarterp` / `smarterp`.
2. `./gradlew bootRun`

## Auth quick test
```bash
# Register
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"fullName":"Admin","email":"admin@smarterp.com","password":"password123","roles":["ADMIN"]}'

# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@smarterp.com","password":"password123"}'

# Call a protected endpoint
curl http://localhost:8080/api/users/me -H "Authorization: Bearer <TOKEN>"
```

> **Note:** Generate the Gradle wrapper once with `gradle wrapper --gradle-version 8.10`
> if `./gradlew` is not present, or rely on the Docker build which uses a Gradle base image.
