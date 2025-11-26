# University Events Management Microservices

This project provides a simple microservice architecture for posting and listing university events.

## Services
- **discovery-server**: Eureka service registry.
- **api-gateway**: Spring Cloud Gateway routing external requests to internal services.
- **event-service**: Core domain service (CRUD for events, upcoming events listing, simple admin UI form using Thymeleaf).

## Tech Stack
Java 17, Spring Boot 3, Spring Cloud 2024.x, Spring Data JPA (H2), Thymeleaf.

## Event Domain
Table: `events` with columns:
- `event_id` (PK, auto)
- `event_title`
- `event_date` (DATE)
- `location`
- `details`

## Key Endpoints (via Gateway)
- `POST /events` – Create a new event (JSON)
- `GET /events` – List all events
- `GET /events/upcoming` – List events with `event_date >= today`
- Admin form pages (served directly by `event-service`):
  - `GET /admin/events/new` – Show form
  - `POST /admin/events` – Submit new event
 - `POST /admin/login` – Admin login. Send JSON `{ "username": "...", "password": "..." }`. Returns token `{ "token":"...", "expiresAt": <ms> }`.

## Run Order
1. `discovery-server` (port 8761)
2. `event-service` (port 8090)
3. `api-gateway` (port 8080)

## Quick Start
```bash
# From repo root build all modules
mvn -q -DskipTests clean package

# Terminal 1: start Eureka registry
mvn -pl discovery-server spring-boot:run

# Terminal 2: start event service
mvn -pl event-service spring-boot:run

# Terminal 3: start API gateway
mvn -pl api-gateway spring-boot:run
```
Gateway will expose routes at `http://localhost:8080`. Eureka dashboard: `http://localhost:8761`.

## Database (MySQL Default)
The `event-service` uses MySQL by default (profile `mysql`). Adjust credentials via environment variables or edit `event-service/src/main/resources/application.yml`.

Expected database: `university_events` (auto-created when `ddl-auto=update`).

```bash
# Start a local MySQL (example using Docker)
docker run --name mysql-events -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=university_events -p 3306:3306 -d mysql:8.0

# (Optional) Use H2 instead for quick dev
export SPRING_PROFILES_ACTIVE=h2
mvn -pl event-service spring-boot:run
```

Environment overrides:
```bash
export EVENT_DB_URL='jdbc:mysql://localhost:3306/university_events?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC'
export EVENT_DB_USER='root'
export EVENT_DB_PASS='root'
```
Then adjust `application.yml` or add to `event-service` JVM args:
```bash
mvn -pl event-service spring-boot:run -Dspring-boot.run.arguments="--spring.datasource.url=$EVENT_DB_URL --spring.datasource.username=$EVENT_DB_USER --spring.datasource.password=$EVENT_DB_PASS"
```

## Sample Usage
```bash
# Create new event via JSON API
curl -X POST http://localhost:8080/events \
  -H 'Content-Type: application/json' \
  -d '{"eventTitle":"Science Fair","eventDate":"2025-12-05","location":"Hall A","details":"Projects showcase"}'

# List upcoming events (date >= today)
curl http://localhost:8080/events/upcoming

# Access admin UI (direct to event-service, bypass gateway optional)
open http://localhost:8090/admin/events/new
```

## Next Steps
Add authentication/authorization, persistence to external DB (PostgreSQL), and CI workflow.

## Admin Credentials and Login
 - Default admin credentials are set in `event-service/src/main/resources/application.yml` but should be overridden in production via environment variables: `ADMIN_USERNAME` and `ADMIN_PASSWORD`.
 - After login, include header `Authorization: Bearer <token>` when calling protected admin endpoints (POST/PUT/DELETE under `/admin`).
