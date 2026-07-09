# Car Rental Service

A Java-based car rental application that allows users to reserve, modify, and cancel vehicle rentals across four categories: **SEDAN**, **SUV**, **VAN**, and **PICKUP TRUCK**. It also provides a pricing comparison endpoint that returns all vehicle options sorted by total cost.

Built with **Java 17**, **Spring Boot 4.1**, and **PostgreSQL**.

---

## Prerequisites

| Tool | Version | Required |
|---|---|---|
| Java JDK | 17+ | Yes |
| Docker & Docker Compose | Latest | Recommended (for local PostgreSQL) |
| Maven | 3.9+ | Optional (project includes `./mvnw` wrapper) |

Verify your Java installation:

```bash
java -version
# Expected: openjdk version "17" or higher
```

---

## Quick Start

### 1. Clone the repository

```bash
git clone <repository-url>
cd car-rental-service
```

### 2. Start PostgreSQL

**Option A — Docker Compose (recommended)**

```bash
docker compose up -d
```

This starts PostgreSQL 16 and pgAdmin (database UI). No additional configuration is needed.

**Option B — Existing PostgreSQL installation**

If you already have PostgreSQL running locally, create the database:

```sql
CREATE DATABASE car_rental;
```

Then set the environment variables described in the [Configuration](#configuration) section to match your instance.

### 3. Run the application

```bash
./mvnw spring-boot:run
```

The application starts on **http://localhost:8080**. Flyway applies database migrations automatically on startup.

### 4. Verify it works

```bash
curl "http://localhost:8080/api/reservations/options?days=5&dailyMileage=50&licenseYears=5"
```

You should receive a JSON array of vehicle options sorted by price.

---

## Local Database Setup

### Using Docker Compose

The included `docker-compose.yml` provisions PostgreSQL and pgAdmin for local development:

| Service | Setting | Value |
|---|---|---|
| **PostgreSQL** | Host (from your machine) | `localhost` |
| | Host (from pgAdmin container) | `postgres` |
| | Port | `5432` |
| | Database | `car_rental` |
| | Username | `postgres` |
| | Password | `postgres` |
| **pgAdmin** | URL | http://localhost:5050 |
| | Email | `admin@local.dev` |
| | Password | `admin` |

```bash
# Start PostgreSQL and pgAdmin
docker compose up -d

# Verify the containers are running
docker compose ps

# View database logs
docker compose logs postgres

# Stop the services
docker compose down

# Stop and remove persisted data
docker compose down -v
```

The database schema is created automatically by **Flyway** when the Spring Boot application starts. You do not need to run SQL scripts manually.

### View the database in pgAdmin

pgAdmin is included in `docker-compose.yml` so you can browse tables and run SQL from a web UI.

**Step 1 — Start the containers**

```bash
docker compose up -d
```

**Step 2 — Open pgAdmin**

Go to **http://localhost:5050** in your browser.

**Step 3 — Log in to pgAdmin**

| Field | Value |
|---|---|
| Email | `admin@local.dev` |
| Password | `admin` |

**Step 4 — Register the PostgreSQL server**

1. Right-click **Servers** → **Register** → **Server…**
2. On the **General** tab:
   - **Name:** `Car Rental Local` (any name you prefer)
3. On the **Connection** tab:

| Field | Value | Notes |
|---|---|---|
| Host name/address | `postgres` | Use the Docker service name, **not** `localhost` |
| Port | `5432` | |
| Maintenance database | `car_rental` | |
| Username | `postgres` | |
| Password | `postgres` | |
| Save password | ✅ (optional) | Saves credentials for next time |

4. Click **Save**.

**Why `postgres` as the host?**

pgAdmin runs inside Docker on the same network as PostgreSQL. Inside that network, the database is reachable by the service name `postgres` from `docker-compose.yml`. `localhost` inside the pgAdmin container refers to the pgAdmin container itself, not PostgreSQL.

**Step 5 — Browse the database**

1. Expand **Servers → Car Rental Local → Databases → car_rental → Schemas → public → Tables**
2. You should see:
   - `reservations` — rental booking data
   - `flyway_schema_history` — applied migration history

Right-click a table → **View/Edit Data** → **All Rows** to see the data.

> **Note:** Tables appear only after you start the Spring Boot application at least once, because Flyway creates the schema on app startup.

**Alternative — pgAdmin installed on your machine (not in Docker)**

If you use a desktop pgAdmin app instead of the Docker one, connect with:

| Field | Value |
|---|---|
| Host | `localhost` |
| Port | `5432` |
| Database | `car_rental` |
| Username | `postgres` |
| Password | `postgres` |

Use `localhost` here because your pgAdmin runs on the host machine, where port `5432` is mapped to the PostgreSQL container.

### Using a Local PostgreSQL Installation

1. Install PostgreSQL 14+ on your machine.
2. Create the database:

```sql
CREATE DATABASE car_rental;
```

3. Export the connection settings before starting the app:

```bash
export DB_HOST=localhost
export DB_PORT=5432
export DB_NAME=car_rental
export DB_USERNAME=your_username
export DB_PASSWORD=your_password
```

4. Start the application — Flyway will create the `reservations` table and indexes.

### Connecting to the Database

With Docker Compose running, connect using any PostgreSQL client:

```bash
# Using psql via Docker
docker exec -it car-rental-postgres psql -U postgres -d car_rental

# Or using a local psql client
psql -h localhost -p 5432 -U postgres -d car_rental
```

Useful queries:

```sql
-- List all reservations
SELECT * FROM reservations;

-- Active reservations only
SELECT * FROM reservations WHERE status = 'ACTIVE';

-- Check applied migrations
SELECT * FROM flyway_schema_history;
```

---

## Configuration

All database settings are externalized via environment variables in `src/main/resources/application.yaml`. Defaults match the Docker Compose setup, so **no configuration is required** when using Docker Compose locally.

| Environment Variable | Default | Description |
|---|---|---|
| `DB_HOST` | `localhost` | PostgreSQL host |
| `DB_PORT` | `5432` | PostgreSQL port |
| `DB_NAME` | `car_rental` | Database name |
| `DB_USERNAME` | `postgres` | Database username |
| `DB_PASSWORD` | `postgres` | Database password |

The application listens on port **8080** by default. To change it:

```bash
export SERVER_PORT=9090
```

Or add to `application.yaml`:

```yaml
server:
  port: 9090
```

### VM Arguments

**No VM arguments are required** to run this application. It is a standard Spring Boot application that runs with default JVM settings on Java 17.

You do not need to pass:
- `-Dspring.profiles.active=...` (the default profile works for local development)
- Memory flags like `-Xmx` (defaults are sufficient for local use)
- Agent or module flags

If you run from an IDE (IntelliJ IDEA, VS Code), simply run the `CarRentalServiceApplication` main class with no special VM options.

### IDE Setup

**IntelliJ IDEA**

1. Open the project root as a Maven project.
2. Ensure Project SDK is set to Java 17 (`File → Project Structure → Project SDK`).
3. Start PostgreSQL via `docker compose up -d`.
4. Run `CarRentalServiceApplication` — no run configuration changes needed.

**VS Code**

1. Install the "Extension Pack for Java" extension.
2. Open the project folder.
3. Start PostgreSQL via `docker compose up -d`.
4. Run the application from the Spring Boot Dashboard or via `./mvnw spring-boot:run`.

---

## Running Tests

Tests use an in-memory H2 database (PostgreSQL compatibility mode) and do **not** require a running PostgreSQL instance.

```bash
./mvnw test
```

The test profile is activated automatically via `@ActiveProfiles("test")` and uses `src/test/resources/application-test.yaml`.

---

## API Reference

Base URL: `http://localhost:8080`

### Get All Reservations

Returns all reservations, newest first. Use this to list bookings in the UI and select one to modify or cancel.

```bash
curl http://localhost:8080/api/reservations
```

### Get Rental Options

Returns all vehicle types with calculated total prices, sorted ascending.

```bash
curl "http://localhost:8080/api/reservations/options?days=5&dailyMileage=50&licenseYears=5"
```

### Reserve a Vehicle

```bash
curl -X POST http://localhost:8080/api/reservations \
  -H "Content-Type: application/json" \
  -d '{
    "vehicleType": "SEDAN",
    "days": 5,
    "dailyMileage": 50,
    "licenseYears": 5
  }'
```

Valid `vehicleType` values: `SEDAN`, `SUV`, `VAN`, `PICKUP_TRUCK`.

### Modify a Reservation

```bash
curl -X PUT http://localhost:8080/api/reservations/{reservationId} \
  -H "Content-Type: application/json" \
  -d '{
    "vehicleType": "VAN",
    "days": 7,
    "dailyMileage": 50,
    "licenseYears": 5
  }'
```

### Cancel a Reservation

```bash
curl -X POST http://localhost:8080/api/reservations/{reservationId}/cancel
```

---

## Project Structure

```
src/main/java/com/rental/
├── api/            REST controllers and DTOs
├── service/        Business logic (CarRentalService)
├── domain/         Entities and value objects
├── pricing/        Vehicle-specific pricing strategies
├── repository/     Spring Data JPA repositories
└── exception/      Domain exceptions and error handling

src/main/resources/
├── application.yaml
└── db/migration/   Flyway SQL migrations
```

---

## Documentation

| Document | Description |
|---|---|
| [DESIGN.md](DESIGN.md) | Application architecture, design patterns, and design decisions |
| [DATABASE_DESIGN.md](DATABASE_DESIGN.md) | Database schema, ER diagram, and migration strategy |

---

## Troubleshooting

### Application fails to start — database connection refused

PostgreSQL is not running. Start it with:

```bash
docker compose up -d
```

### Port 5432 already in use

Another PostgreSQL instance is running on your machine. Either stop it, or change the Docker Compose port mapping in `docker-compose.yml`:

```yaml
ports:
  - "5433:5432"
```

Then set `DB_PORT=5433` before starting the application.

### Flyway migration errors on startup

If you modified migration files after they were already applied, reset the local database:

```bash
docker compose down -v
docker compose up -d
./mvnw spring-boot:run
```

Never modify existing Flyway migration files in a shared environment. Add new migration files instead (e.g., `V2__description.sql`).

### Java version mismatch

Ensure Java 17 is active:

```bash
java -version
```

If multiple JDK versions are installed, set `JAVA_HOME` to your Java 17 installation before running the application.
