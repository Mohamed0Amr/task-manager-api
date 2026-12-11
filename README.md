# Task Manager API

![CI](../../actions/workflows/ci.yml/badge.svg)

A RESTful Task Manager API built with **Spring Boot 3**, **Java 17**, Spring Data JPA, Bean Validation and H2.
Built to demonstrate a professional layered architecture and a full testing pyramid.

## Architecture

```
controller  → HTTP layer, DTO mapping, status codes
service     → business logic, transactions
repository  → Spring Data JPA
model / dto → entity vs. API contract (records)
exception   → custom exceptions + @RestControllerAdvice (consistent JSON errors)
```

## Endpoints

| Method | Path | Description | Success |
|--------|------|-------------|---------|
| GET | `/api/tasks?status=TODO` | List tasks, optional status filter | 200 |
| GET | `/api/tasks/{id}` | Get one task | 200 / 404 |
| POST | `/api/tasks` | Create a task | 201 + `Location` |
| PUT | `/api/tasks/{id}` | Update a task | 200 / 404 |
| DELETE | `/api/tasks/{id}` | Delete a task | 204 / 404 |

Statuses: `TODO` (default), `IN_PROGRESS`, `DONE`. Invalid input returns `400` with per-field errors.

## Run

```bash
mvn spring-boot:run
curl -X POST localhost:8080/api/tasks -H 'Content-Type: application/json' \
     -d '{"title":"Learn Spring Boot","description":"Build an API"}'
curl localhost:8080/api/tasks
```

## Test

```bash
mvn verify
```

| Layer | Tool | File |
|-------|------|------|
| Service (unit) | JUnit 5 + Mockito + AssertJ | `TaskServiceTest` |
| Controller (slice) | `@WebMvcTest` + MockMvc | `TaskControllerTest` |
| Repository (slice) | `@DataJpaTest` | `TaskRepositoryTest` |
| End-to-end | `@SpringBootTest` + MockMvc + H2 | `TaskApiIntegrationTest` |

CI runs `mvn verify` on every push and PR via GitHub Actions.
