# Fleet Tracking Platform — FuelPanda

A RESTful backend for real-time fleet, driver, and delivery tracking for a fuel logistics company.

## Tech Stack

- Java 21 + Spring Boot 3.5
- PostgreSQL 15
- Docker Compose
- Lombok, Spring Data JPA, Bean Validation
- SpringDoc OpenAPI (Swagger UI)

---

## Setup & Run

### Prerequisites
- Java 21+
- Maven
- Docker + Docker Compose

### 1. Start the database

```bash
docker-compose up -d
```

### 2. Run the application

```bash
./mvnw spring-boot:run
```

App starts at `http://localhost:8080`

### 3. Swagger UI

```
http://localhost:8080/swagger-ui.html
```

### 4. Import Postman Collection

Import `docs/fleet-api.postman_collection.json` into Postman for ready-to-use requests.

---

## Running Tests

```bash
./mvnw test
```

Unit tests cover:
- `VehicleAllocationServiceTest` — allocation conflict, inactive driver, unavailable vehicle
- `ShiftServiceTest` — shift lifecycle, wrong allocation owner, state transitions
- `OrderServiceTest` — inventory update on completion, no update on failure, edge cases

---

## API Overview

| Resource | Endpoints |
|---|---|
| Vehicles | `POST/PUT/GET /api/vehicles` |
| Drivers | `POST/PUT/GET /api/drivers` |
| Locations | `POST/PUT/GET /api/locations` |
| Products | `POST/PUT/GET /api/products` |
| Allocations | `POST/GET /api/allocations` |
| Shifts | `POST/GET /api/shifts`, `/start`, `/end` |
| Orders | `POST/GET /api/orders`, `/items/{id}/complete` |
| Fleet/GPS | `POST /api/fleet/location`, `GET /api/fleet/status` |
| Inventory | `GET /api/inventory`, `/location/{id}` |

---

## Example Flow

```
1. POST /api/vehicles          → create truck
2. POST /api/drivers           → create driver
3. POST /api/locations         → create terminal
4. POST /api/products          → create Diesel
5. POST /api/allocations       → assign vehicle to driver for today
6. POST /api/shifts            → create shift
7. POST /api/shifts/1/start    → driver starts shift
8. POST /api/orders            → assign delivery order
9. POST /api/fleet/location    → driver sends GPS ping
10. POST /api/orders/items/1/complete  → mark delivery done → inventory updates
11. POST /api/shifts/1/end     → end shift → vehicle released
```

---

## Project Structure

```
src/main/java/com/fuelpanda/fleet/
├── controller/     REST endpoints
├── service/        Business logic interfaces
│   └── impl/       Business logic implementations
├── repository/     JPA repositories
├── entity/         JPA entities (DB tables)
├── dto/            Request/Response objects
├── exception/      Custom exceptions + global handler
├── enums/          Status enums
└── config/         Spring config
```

---

## Documentation

- `docs/DATABASE.md` — Schema design and ERD
- `docs/DECISIONS.md` — Technical decisions and trade-offs
- `docs/fleet-api.postman_collection.json` — Postman collection
