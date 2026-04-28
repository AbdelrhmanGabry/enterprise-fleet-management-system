# Fleet Management System 🚛

Enterprise-grade Fleet Management System built with Java 21 + Spring Boot 3.2

## Quick Start

### Prerequisites
- Java 21+
- Maven 3.8+

### Run
```bash
mvn spring-boot:run
```

### Default Credentials
| Role       | Username     | Password   |
|------------|--------------|------------|
| Admin      | admin        | Admin@123  |
| Manager    | manager1     | Admin@123  |
| Dispatcher | dispatcher1  | Admin@123  |
| Driver     | driver_user1 | Admin@123  |

### API Documentation
- Swagger UI: http://localhost:8080/api/swagger-ui.html
- H2 Console: http://localhost:8080/api/h2-console

## Architecture

```
fleet-management/
├── src/main/java/com/fleet/
│   ├── config/          # Security, WebSocket, OpenAPI config
│   ├── controller/      # REST API controllers (9 controllers)
│   ├── dto/             # Request/Response DTOs (18 DTOs)
│   ├── entity/          # JPA entities (10 entities)
│   ├── enums/           # Domain enumerations (11 enums)
│   ├── exception/       # Custom exceptions + global handler
│   ├── repository/      # Spring Data JPA repositories (8 repos)
│   ├── security/        # JWT filter + service
│   ├── service/         # Business logic (7 services)
│   └── websocket/       # Real-time location WebSocket handler
└── src/main/resources/
    ├── db/migration/    # Flyway SQL migrations (schema + seed)
    └── application.properties
```

## API Endpoints

### Auth
- `POST /api/auth/login` — Login, returns JWT

### Dashboard
- `GET /api/dashboard/stats` — KPI stats

### Vehicles
- `GET /api/vehicles` — List (search, filter by status, paginated)
- `GET /api/vehicles/available` — Available vehicles only
- `GET /api/vehicles/{id}` — Vehicle detail
- `POST /api/vehicles` — Create vehicle
- `PUT /api/vehicles/{id}` — Update vehicle
- `PATCH /api/vehicles/{id}/status` — Change status
- `POST /api/vehicles/{id}/maintenance` — Send to maintenance

### Drivers
- `GET /api/drivers` — List (search, paginated)
- `GET /api/drivers/available` — Available drivers
- `GET /api/drivers/{id}` — Driver detail
- `POST /api/drivers` — Create driver + user account
- `PATCH /api/drivers/{id}/status` — Update status
- `GET /api/drivers/expiring-licenses` — License renewal alerts

### Trips
- `GET /api/trips` — List (search, filter, paginated)
- `GET /api/trips/active` — Live trips
- `GET /api/trips/{id}` — Trip detail
- `POST /api/trips` — Dispatch trip
- `POST /api/trips/{id}/start` — Start trip
- `POST /api/trips/{id}/complete` — Complete trip
- `POST /api/trips/{id}/cancel` — Cancel trip

### Alerts
- `GET /api/alerts` — All alerts (paginated)
- `GET /api/alerts/unread-count` — Badge count
- `POST /api/alerts/mark-all-read` — Mark read
- `POST /api/alerts/{id}/resolve` — Resolve alert

### Maintenance
- `GET /api/maintenance` — All records
- `GET /api/maintenance/vehicle/{id}` — Per-vehicle history
- `POST /api/maintenance` — Add record (auto-returns vehicle)

### Fuel
- `GET /api/fuel` — All records
- `POST /api/fuel` — Log refuel

### Users
- `GET /api/users` — User list (Admin/Manager only)
- `POST /api/users` — Create user
- `PATCH /api/users/{id}/status` — Enable/disable

## WebSocket Events (Real-time)
- `SUBSCRIBE /topic/trips` — Trip status changes
- `SUBSCRIBE /topic/alerts` — New alerts
- `SUBSCRIBE /topic/vehicles/location` — Live GPS updates
- `PUBLISH /app/location.update` — Push GPS coordinate

## Production Deployment

Switch to PostgreSQL in `application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/fleetdb
spring.datasource.username=fleet
spring.datasource.password=yourpassword
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
spring.h2.console.enabled=false
```

## Security

- JWT Bearer token authentication (24h expiry, 7d refresh)
- BCrypt password hashing (cost factor 12)
- Role-based access control: ADMIN > MANAGER > DISPATCHER > DRIVER > VIEWER
- Method-level security with `@PreAuthorize`
- CORS configured for cross-origin requests
