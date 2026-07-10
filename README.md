# Car Rental Service

A Java-based car rental application that allows authenticated users to reserve, modify, and cancel vehicle rentals across four categories: **SEDAN**, **SUV**, **VAN**, and **PICKUP TRUCK**. It also provides a pricing comparison endpoint that returns all vehicle options sorted by total cost.

Built with **Java 17**, **Spring Boot 4.1**, **Spring Security (JWT)**, and **PostgreSQL**.

Features include JWT authentication, role-based authorization (customer and admin), user-scoped reservations, and a database-driven pricing engine with admin APIs for managing categories, variants, and pricing rules.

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

The application starts on **http://localhost:8080**. Flyway applies database migrations automatically on startup, including seeded demo users and pricing rules.

### 4. Authenticate and verify

Login with the seeded demo customer account to obtain a JWT:

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"demo@rental.com","password":"demo123"}'
```

Use the returned `token` in subsequent requests:

```bash
curl "http://localhost:8080/api/reservations/options?days=5&dailyMileage=50&licenseYears=5" \
  -H "Authorization: Bearer <token>"
```

You should receive a JSON array of vehicle options sorted by price.

---

## Demo Accounts

Seeded by Flyway migration `V3` for local development:

| Role | Email | Password |
|---|---|---|
| Customer | `demo@rental.com` | `demo123` |
| Admin | `admin@rental.com` | `admin123` |

Customers can manage their own reservations. Admins can additionally manage vehicle categories, variants, and pricing rules.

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
   - `users` — customer and admin accounts
   - `vehicle_categories` — rentable vehicle types
   - `vehicle_variants` — optional sub-types within categories
   - `pricing_rules` — database-driven pricing configuration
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

4. Start the application — Flyway will create all tables and seed demo data.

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

-- Pricing rules for a category
SELECT * FROM pricing_rules WHERE target_type = 'CATEGORY';

-- Check applied migrations
SELECT * FROM flyway_schema_history;
```

---

## Configuration

All settings are externalized via environment variables in `src/main/resources/application.yaml`. Defaults match the Docker Compose setup, so **no configuration is required** when using Docker Compose locally.

### Database

| Environment Variable | Default | Description |
|---|---|---|
| `DB_HOST` | `localhost` | PostgreSQL host |
| `DB_PORT` | `5432` | PostgreSQL port |
| `DB_NAME` | `car_rental` | Database name |
| `DB_USERNAME` | `postgres` | Database username |
| `DB_PASSWORD` | `postgres` | Database password |

### JWT Authentication

| Environment Variable | Default | Description |
|---|---|---|
| `JWT_SECRET` | (dev default in yaml) | HMAC signing key — **change in production** |
| `JWT_EXPIRATION_MS` | `86400000` (24 hours) | Token expiration in milliseconds |

### Server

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

All endpoints except `/api/auth/**` require a JWT in the `Authorization` header:

```
Authorization: Bearer <token>
```

A complete Postman collection is available at [`postman/Car-Rental-Service.postman_collection.json`](postman/Car-Rental-Service.postman_collection.json).

---

### Authentication (Public)

#### Register

Creates a new customer account and returns a JWT.

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john.doe@example.com",
    "password": "password123",
    "displayName": "John Doe"
  }'
```

**Response:**

```json
{
  "token": "eyJ...",
  "userId": "uuid",
  "email": "john.doe@example.com",
  "displayName": "John Doe",
  "role": "CUSTOMER"
}
```

#### Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "demo@rental.com",
    "password": "demo123"
  }'
```

---

### Reservations (Authenticated — CUSTOMER or ADMIN)

#### Get My Reservations

Returns reservations for the logged-in user, newest first.

```bash
curl http://localhost:8080/api/reservations \
  -H "Authorization: Bearer <token>"
```

#### Get Rental Options

Returns all active vehicle categories with calculated total prices, sorted ascending.

```bash
curl "http://localhost:8080/api/reservations/options?days=5&dailyMileage=50&licenseYears=5" \
  -H "Authorization: Bearer <token>"
```

| Query Parameter | Required | Description |
|---|---|---|
| `days` | Yes | Rental duration in days (> 0) |
| `dailyMileage` | Yes | Expected daily mileage (≥ 0, used for SUV pricing) |
| `licenseYears` | Yes | Years the driver has held a license (≥ 0) |

#### Reserve a Vehicle

```bash
curl -X POST http://localhost:8080/api/reservations \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "vehicleType": "SEDAN",
    "days": 5,
    "dailyMileage": 50,
    "licenseYears": 5
  }'
```

Valid `vehicleType` values: `SEDAN`, `SUV`, `VAN`, `PICKUP_TRUCK`.

#### Modify a Reservation

Only the owning user can modify an active reservation.

```bash
curl -X PUT http://localhost:8080/api/reservations/{reservationId} \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "vehicleType": "VAN",
    "days": 7,
    "dailyMileage": 50,
    "licenseYears": 5
  }'
```

#### Cancel a Reservation

```bash
curl -X POST http://localhost:8080/api/reservations/{reservationId}/cancel \
  -H "Authorization: Bearer <token>"
```

---

### Admin — Categories (Requires ADMIN role)

#### List Categories

```bash
curl http://localhost:8080/api/admin/categories \
  -H "Authorization: Bearer <adminToken>"
```

#### Create Category

```bash
curl -X POST http://localhost:8080/api/admin/categories \
  -H "Authorization: Bearer <adminToken>" \
  -H "Content-Type: application/json" \
  -d '{
    "code": "ELECTRIC_SUV",
    "name": "Electric SUV",
    "description": "Battery-powered SUV category"
  }'
```

#### Update Category

```bash
curl -X PUT http://localhost:8080/api/admin/categories/{categoryId} \
  -H "Authorization: Bearer <adminToken>" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Sedan (Updated)",
    "description": "Updated description",
    "active": true
  }'
```

---

### Admin — Variants (Requires ADMIN role)

#### List Variants for a Category

```bash
curl http://localhost:8080/api/admin/categories/{categoryId}/variants \
  -H "Authorization: Bearer <adminToken>"
```

#### Create Variant

```bash
curl -X POST http://localhost:8080/api/admin/categories/{categoryId}/variants \
  -H "Authorization: Bearer <adminToken>" \
  -H "Content-Type: application/json" \
  -d '{
    "code": "CAMRY",
    "name": "Toyota Camry"
  }'
```

#### Update Variant

```bash
curl -X PUT http://localhost:8080/api/admin/variants/{variantId} \
  -H "Authorization: Bearer <adminToken>" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Toyota Camry (2024)",
    "active": true
  }'
```

---

### Admin — Pricing Rules (Requires ADMIN role)

Pricing rules are stored in the database and drive the pricing engine. The `parameters` field is a JSON string whose shape depends on the `ruleType`.

#### List All Pricing Rules

```bash
curl http://localhost:8080/api/admin/pricing-rules \
  -H "Authorization: Bearer <adminToken>"
```

#### List Rules for a Category

```bash
curl "http://localhost:8080/api/admin/pricing-rules?targetType=CATEGORY&targetId={categoryId}" \
  -H "Authorization: Bearer <adminToken>"
```

#### Create Pricing Rule

Supported `ruleType` values and example parameters:

| Rule Type | Parameters JSON | Description |
|---|---|---|
| `FLAT_DAILY_RATE` | `{"rate": 15}` | Fixed daily rate × days |
| `TIERED_DAILY_RATE` | `{"thresholdDays": 10, "shortRate": 20, "longRate": 15}` | Rate changes at day threshold |
| `MILEAGE_SURCHARGE` | `{"ratePerMile": 0.50}` | Per-mile fee based on daily mileage |
| `PERCENTAGE_FEE` | `{"percent": 10, "label": "cleaning"}` | Percentage of base amount |
| `CONDITIONAL_PERCENTAGE_FEE` | `{"percent": 10, "condition": "LICENSE_YEARS_LT", "threshold": 3}` | Percentage fee if condition met |

```bash
curl -X POST http://localhost:8080/api/admin/pricing-rules \
  -H "Authorization: Bearer <adminToken>" \
  -H "Content-Type: application/json" \
  -d '{
    "targetType": "CATEGORY",
    "targetId": "10000000-0000-0000-0000-000000000001",
    "ruleType": "TIERED_DAILY_RATE",
    "parameters": "{\"thresholdDays\":10,\"shortRate\":20,\"longRate\":15}",
    "priority": 1
  }'
```

#### Update Pricing Rule

```bash
curl -X PUT http://localhost:8080/api/admin/pricing-rules/{ruleId} \
  -H "Authorization: Bearer <adminToken>" \
  -H "Content-Type: application/json" \
  -d '{
    "parameters": "{\"thresholdDays\":10,\"shortRate\":22,\"longRate\":18}",
    "priority": 1,
    "active": true
  }'
```

---

### Error Responses

All errors return a JSON body:

```json
{
  "message": "Description of the error"
}
```

| HTTP Status | Typical Cause |
|---|---|
| 400 Bad Request | Invalid input (validation failure, duplicate email) |
| 401 Unauthorized | Missing or invalid JWT |
| 403 Forbidden | Insufficient role (e.g., customer accessing admin endpoint) |
| 404 Not Found | Reservation, category, or variant not found |
| 409 Conflict | Operation on a cancelled reservation |

---

## Project Structure

```
src/main/java/com/rental/
├── api/                REST controllers and DTOs
│   ├── auth/           Authentication (register, login)
│   └── admin/          Admin catalog and pricing management
├── config/             Security, JWT, application configuration
├── service/            Business logic (rental, auth, admin)
├── domain/             Entities and value objects
├── pricing/            Pricing engine, strategies, rule executors
├── repository/         Spring Data JPA repositories
└── exception/          Domain exceptions and error handling

src/main/resources/
├── application.yaml
└── db/migration/       Flyway SQL migrations (V1–V4)

postman/
└── Car-Rental-Service.postman_collection.json
```

---

## Documentation

| Document | Description |
|---|---|
| [DESIGN.md](DESIGN.md) | Architecture, design patterns, authentication, pricing engine, database schema, and all design decisions |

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

### 401 Unauthorized on API calls

All endpoints except `/api/auth/**` require a valid JWT. Login first and include the token:

```bash
curl -H "Authorization: Bearer <token>" http://localhost:8080/api/reservations
```

### 403 Forbidden on admin endpoints

Admin endpoints require the `ADMIN` role. Login with `admin@rental.com` / `admin123` to obtain an admin token.

### Flyway migration errors on startup

If you modified migration files after they were already applied, reset the local database:

```bash
docker compose down -v
docker compose up -d
./mvnw spring-boot:run
```

Never modify existing Flyway migration files in a shared environment. Add new migration files instead (e.g., `V5__description.sql`).

### Java version mismatch

Ensure Java 17 is active:

```bash
java -version
```

If multiple JDK versions are installed, set `JAVA_HOME` to your Java 17 installation before running the application.
