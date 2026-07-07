# Customer Management API

A production-ready Spring Boot 3 REST API for managing customers with automatic tier calculation,
full CRUD operations, pagination, search, validation, and Swagger/OpenAPI documentation.

## Features
- Full CRUD — Create, Read, Update, Delete customers
- Automatic Tier Calculation based on annualSpend:
  | Tier     | Annual Spend        |
  |----------|---------------------|
  | SILVER   | < $1,000            |
  | GOLD     | $1,000 – $10,000    |
  | PLATINUM | >= $10,000          |
- Search & Filter — full-text + status + tier filters
- Pagination & Sorting on all list endpoints
- Jakarta Bean Validation on all request bodies
- Global JSON error responses
- Swagger UI — interactive API docs
- H2 in-memory database (zero config)
- 5 pre-loaded sample customers
- 19 unit + integration tests

## Prerequisites
- Java 17+
- Maven 3.8+

## Quick Start
```bash
cd customer-management-api
mvn spring-boot:run
```
API starts on http://localhost:8080

## URLs
| URL | Description |
|-----|-------------|
| http://localhost:8080/swagger-ui.html | Swagger UI |
| http://localhost:8080/api-docs        | OpenAPI JSON |
| http://localhost:8080/h2-console      | H2 Console (JDBC: jdbc:h2:mem:customerdb, user: sa) |

## Endpoints
| Method | Path | Description |
|--------|------|-------------|
| GET    | /api/v1/customers              | List all (paginated) |
| POST   | /api/v1/customers              | Create customer |
| GET    | /api/v1/customers/{id}         | Get by ID |
| PUT    | /api/v1/customers/{id}         | Update (partial) |
| DELETE | /api/v1/customers/{id}         | Delete |
| GET    | /api/v1/customers/search       | Search/filter |
| GET    | /api/v1/customers/by-email     | Lookup by email |
| GET    | /api/v1/customers/tier-preview | Preview tier for spend |

## Sample Request — Create Customer
```bash
curl -X POST http://localhost:8080/api/v1/customers \
  -H "Content-Type: application/json" \
  -d '{"firstName":"Jane","lastName":"Doe","email":"jane@example.com","annualSpend":8500}'
# Response: {"id":6,...,"tier":"GOLD","status":"ACTIVE"}
```

## Run Tests
```bash
mvn test
```

## Stack
Spring Boot 3.2.5 · Java 17 · H2 · Spring Data JPA · SpringDoc OpenAPI 2.5 · Lombok · JUnit 5 · Mockito
