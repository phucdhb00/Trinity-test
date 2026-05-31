# Order Pricing & Promotion Engine

A full-stack application for calculating order pricing, applying coupons/promotions, and managing promotion rules.

## Tech Stack

### Backend

* Java 17
* Spring Boot
* Spring Data JPA
* PostgreSQL
* Flyway
* Swagger/OpenAPI

### Frontend

* React
* TypeScript
* Vite
* Material UI

## Architecture

```text
┌─────────────┐
│   React UI  │
└──────┬──────┘
       │ HTTP
       ▼
┌─────────────┐
│ Spring Boot │
└──────┬──────┘
       │ JPA
       ▼
┌─────────────┐
│ PostgreSQL  │
└─────────────┘
```

## Quick Start

### Prerequisites

* Docker
* Docker Compose

### Run Entire System

```bash
docker compose up --build
```

That's it.

The following services will be started automatically:

| Service     | URL                                         |
| ----------- | ------------------------------------------- |
| Frontend    | http://localhost:3000                       |
| Backend API | http://localhost:8080                       |
| Swagger UI  | http://localhost:8080/swagger-ui/index.html |
| PostgreSQL  | localhost:5432                              |

## Sample Workflow

1. Open Frontend

```text
http://localhost:3000
```

2. Create promotions using the Promotion Management page.

3. Create orders and apply coupons.

4. Verify calculated pricing results.

## Database Migration

Database schema is managed by Flyway.

Migrations are automatically executed during application startup.

Location:

```text
backend/src/main/resources/db/migration
```

## API Documentation

Swagger UI:

```text
http://localhost:8080/swagger-ui/index.html
```

OpenAPI JSON:

```text
http://localhost:8080/v3/api-docs
```

## Project Structure

```text
.
├── backend
│   ├── src
│   ├── pom.xml
│   └── Dockerfile
│
├── frontend
│   ├── src
│   ├── package.json
│   └── Dockerfile
│
├── docs
│   ├── architecture.md
│   └── screenshots
│
├── docker-compose.yml
└── README.md
```

## Design Decisions

### Backend

* Layered Architecture
* SOLID Principles
* Strategy Pattern for promotion calculation
* Factory Pattern for promotion strategy resolution
* Flyway for schema versioning

### Frontend

* Feature-based folder structure
* Centralized API client
* Environment-based configuration

## Testing

Backend:

```bash
cd backend
./mvnw test
```

Frontend:

```bash
cd frontend
npm test
```

## Assumptions

* Promotion rules are evaluated sequentially.
* Coupon codes are case-insensitive.
* Monetary values are stored using BigDecimal.

## Future Improvements

* Authentication & Authorization
* Promotion priority configuration
* Audit logging
* Redis caching
* Kubernetes deployment

```
```
