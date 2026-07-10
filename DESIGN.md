# Car Rental Service — Design Document

## Overview

This application implements a car rental service that allows authenticated users to reserve, modify, and cancel vehicle rentals across four categories: **SEDAN**, **SUV**, **VAN**, and **PICKUP TRUCK**. It also provides a **Get Options** capability that returns all active vehicle categories with their calculated total prices, sorted from lowest to highest.

The solution is built in **Java 17** using **Spring Boot**, **Spring Security**, and **PostgreSQL**. It follows object-oriented design principles with a focus on extensibility, separation of concerns, and testability.

Beyond the core rental operations, the service includes:

- **JWT-based authentication** for customer and admin users
- **Role-based authorization** (`CUSTOMER`, `ADMIN`)
- **Admin APIs** for managing vehicle categories, variants, and database-driven pricing rules
- A **configurable pricing engine** that applies composable pricing rules stored in the database

---

## Architecture

The codebase is organized into distinct layers, each with a single responsibility:

```
com.rental
├── api/                REST endpoints, request/response DTOs
│   ├── auth/           Authentication endpoints (register, login)
│   └── admin/          Admin-only catalog and pricing management
├── config/             Security, JWT, and application configuration
├── service/            Business orchestration (rental, auth, admin)
├── domain/             Core business entities and value objects
├── pricing/            Pricing engine, strategies, and rule executors
├── repository/         Spring Data JPA persistence
└── exception/          Domain-specific error types
```

### Layer Responsibilities

| Layer | Responsibility |
|---|---|
| **API** | HTTP transport, input deserialization, output serialization, DTO mapping |
| **Config** | Security filter chain, JWT token generation/validation, password encoding |
| **Service** | Coordinates reservation lifecycle, user context, admin catalog/pricing operations |
| **Domain** | Encapsulates business entities (`Reservation`, `User`, `VehicleCategory`) and validation (`RentalCriteria`) |
| **Pricing** | Resolves and applies database-driven pricing rules via pluggable strategies and executors |
| **Repository** | Abstracts data access from business logic |
| **Exception** | Typed domain errors mapped to HTTP status codes by a global handler |

This layered structure keeps transport concerns (REST), security, and business rules (pricing, reservation state) separate, making each layer independently testable and replaceable.

### Request Flow

```
Client Request
    → JwtAuthenticationFilter (validate Bearer token, set SecurityContext)
    → SecurityConfig (authorize by path and role)
    → REST Controller (deserialize DTO)
    → Service Layer (business logic, ownership checks)
    → PricingEngine / Repository
    → Response DTO
```

---

## Design Patterns Used

| Pattern | Where Applied | Purpose |
|---|---|---|
| **Strategy** | `PricingStrategy` / `RuleBasedPricingStrategy` | Select pricing algorithm per vehicle category (`RULE_BASED` today; extensible to other strategy types) |
| **Registry / Chain of Responsibility** | `PricingRuleExecutorRegistry` + `PricingRuleExecutor` implementations | Apply ordered pricing rules (daily rate, surcharges, fees) sequentially |
| **Repository** | Spring Data JPA repositories | Decouple persistence from business logic |
| **DTO / Adapter** | API layer request/response records | Isolate REST contract from domain entities |
| **Value Object** | `RentalCriteria` record | Group and validate rental input parameters |
| **Filter** | `JwtAuthenticationFilter` | Stateless authentication on every request |

---

## Authentication & Authorization

### Authentication — JWT (Stateless)

**Decision:** Use JSON Web Tokens (JWT) with a stateless session model.

**Why:**
- REST APIs are naturally stateless; JWT avoids server-side session storage and scales horizontally without sticky sessions.
- Tokens carry the user identity (`sub` = user UUID) and role, allowing authorization checks without a database lookup on every request (the filter optionally reloads the user to verify the account is still active).
- Registration and login return a token immediately, enabling a simple client flow: authenticate once, then pass `Authorization: Bearer <token>` on subsequent calls.

**Implementation:**
- `AuthService` handles registration (BCrypt password hashing) and login (credential verification).
- `JwtTokenProvider` signs tokens with HMAC-SHA using a configurable secret (`JWT_SECRET`) and expiration (`JWT_EXPIRATION_MS`, default 24 hours).
- `JwtAuthenticationFilter` intercepts requests, parses the Bearer token, and populates `SecurityContextHolder` with a `User` principal and `ROLE_CUSTOMER` or `ROLE_ADMIN` authority.

**Public endpoints (no token required):**
- `POST /api/auth/register`
- `POST /api/auth/login`

**All other endpoints require authentication.**

### Authorization — Role-Based Access Control

**Decision:** Two roles — `CUSTOMER` and `ADMIN` — enforced at the HTTP layer via Spring Security.

**Why:**
- The assignment requires user-scoped reservations (customers see only their own bookings) and admin management of catalog/pricing.
- Role checks at the security filter level (`/api/admin/**` requires `ROLE_ADMIN`) provide a clear, centralized authorization boundary before any controller code runs.
- New registrations always receive the `CUSTOMER` role; admin accounts are seeded or provisioned separately.

**Access matrix:**

| Endpoint Group | Required Role | Notes |
|---|---|---|
| `/api/auth/**` | None | Public |
| `/api/reservations/**` | Authenticated (`CUSTOMER` or `ADMIN`) | User-scoped reservation operations |
| `/api/admin/**` | `ADMIN` | Category, variant, and pricing rule management |

### User-Scoped Reservations

**Decision:** Reservations are linked to the authenticated user via `user_id` foreign key. Modify and cancel operations verify ownership.

**Why:**
- Prevents one customer from modifying or cancelling another customer's reservation.
- `getReservations()` returns only the current user's bookings, ordered newest first.
- `findByIdAndUserId` in the repository enforces ownership at the data access layer.

### Password Security

**Decision:** Passwords are hashed with **BCrypt** before storage; plain-text passwords are never persisted.

**Why:**
- BCrypt is a well-established, adaptive hashing algorithm suitable for credential storage.
- Spring Security's `PasswordEncoder` abstraction allows algorithm changes without touching business logic.

---

## Admin Capabilities

### Vehicle Catalog Management

**Decision:** Admins manage a two-level catalog — **categories** (SEDAN, SUV, etc.) and optional **variants** (e.g., Toyota Camry under Sedan).

**Why:**
- Categories define the rental types exposed to customers and drive pricing strategy selection.
- Variants allow future per-model pricing overrides without changing the public API's `vehicleType` enum.
- Soft deactivation via `active` flags lets admins retire categories/variants without deleting historical reservation data.

**Admin endpoints:**
- Categories: list, create, update (`/api/admin/categories`)
- Variants: list by category, create, update (`/api/admin/categories/{id}/variants`, `/api/admin/variants/{id}`)

### Database-Driven Pricing Rules

**Decision:** Pricing rules are stored in the `pricing_rules` table and managed via admin APIs, rather than hard-coded in Java classes.

**Why:**
- Business users (via admin APIs) can change rates, add fees, or adjust tiers without redeploying the application.
- Rules are versioned in the database with `effective_from` / `effective_to` date ranges for scheduled pricing changes.
- The original requirement pricing (Sedan tiers, SUV mileage, Van cleaning fee, Pickup Truck surcharge) is seeded as demo data in Flyway migration `V3`.

**Admin endpoints:**
- List all rules or filter by target: `GET /api/admin/pricing-rules?targetType=CATEGORY&targetId={uuid}`
- Create rule: `POST /api/admin/pricing-rules`
- Update rule: `PUT /api/admin/pricing-rules/{id}`

---

## Pricing Engine

The pricing system uses a two-level extensibility model: **strategy selection** at the category level, then **rule execution** within the selected strategy.

### Level 1 — Strategy Pattern (`PricingEngine`)

**Decision:** Each `VehicleCategory` declares a `pricing_strategy_type` (currently `RULE_BASED`). The `PricingEngine` selects the matching `PricingStrategy` implementation.

**Why:**
- Different categories may eventually use fundamentally different pricing models (e.g., subscription-based, auction-based). The strategy interface isolates that choice.
- Spring auto-discovers all `PricingStrategy` beans and registers them in an `EnumMap`, avoiding hard-coded switch statements.
- Adding a new strategy type requires a new enum value, a new strategy class, and no changes to existing strategies.

### Level 2 — Rule Executor Pattern (`RuleBasedPricingStrategy`)

**Decision:** The `RULE_BASED` strategy loads active pricing rules from the database and applies them in priority order via dedicated executor classes.

**Why:**
- Original requirements combine multiple pricing components per vehicle (base rate + mileage + conditional surcharge). Modeling each component as a separate rule keeps rules composable and independently configurable.
- Rules are targeted at either a **category** or a **variant**. When a variant is specified, variant-level rules override category-level rules of the same `rule_type`.
- Priority ordering ensures base rates are applied before percentage fees that depend on the base amount.

**Rule resolution flow:**
1. Load active category rules (filtered by `effective_from` / `effective_to`).
2. If a variant is present, merge variant rules (variant overrides category for the same rule type).
3. Sort merged rules by `priority` ascending.
4. Apply each rule sequentially via `PricingRuleExecutorRegistry`.

**Pricing state:** A mutable `PricingState` object tracks `baseAmount` (set by daily rate rules) and `totalAmount` (updated by surcharges and fees). At least one daily rate rule must set the base; otherwise calculation fails.

### Supported Rule Types

| Rule Type | Parameters (JSON) | Effect | Used By |
|---|---|---|---|
| `TIERED_DAILY_RATE` | `thresholdDays`, `shortRate`, `longRate` | Sets base: short rate if days < threshold, else long rate | Sedan |
| `FLAT_DAILY_RATE` | `rate` | Sets base: rate × days | SUV, Van, Pickup Truck |
| `MILEAGE_SURCHARGE` | `ratePerMile` | Adds days × dailyMileage × ratePerMile to total | SUV |
| `PERCENTAGE_FEE` | `percent`, `label` | Adds percent of base amount to total | Van (cleaning) |
| `CONDITIONAL_PERCENTAGE_FEE` | `percent`, `condition`, `threshold` | Adds percent of base if condition met | Pickup Truck (license < 3 years) |

**Adding a new rule type:**
1. Add value to `PricingRuleType` enum.
2. Create a `@Component` class implementing `PricingRuleExecutor`.
3. Insert rules via admin API — no changes to existing executors.

### Monetary Precision

**Decision:** All prices use `java.math.BigDecimal` with scale 2 and `HALF_UP` rounding via `AbstractPricingStrategy` helpers.

**Why:** Floating-point arithmetic introduces rounding errors unacceptable for financial calculations. PostgreSQL `NUMERIC(10, 2)` aligns with Java `BigDecimal` at the persistence layer.

### Backward Compatibility — `VehicleType` Enum

**Decision:** The public API continues to accept `vehicleType` as an enum (`SEDAN`, `SUV`, `VAN`, `PICKUP_TRUCK`). Internally, `VehicleTypeMapper` translates between the enum and database category codes.

**Why:**
- Preserves the original API contract while allowing the catalog to be database-driven.
- Admin-created categories beyond the four original types would require extending the enum or changing the API — a deliberate trade-off for assignment compatibility.

---

## Database Design

### Entity Relationship Diagram

```mermaid
erDiagram
    users ||--o{ reservations : "owns"
    vehicle_categories ||--o{ reservations : "booked as"
    vehicle_categories ||--o{ vehicle_variants : "contains"
    vehicle_variants ||--o{ reservations : "optional variant"
    vehicle_categories ||--o{ pricing_rules : "targeted by"
    vehicle_variants ||--o{ pricing_rules : "targeted by"

    users {
        UUID id PK
        VARCHAR email UK
        VARCHAR password_hash
        VARCHAR display_name
        VARCHAR role
        BOOLEAN active
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    vehicle_categories {
        UUID id PK
        VARCHAR code UK
        VARCHAR name
        VARCHAR description
        VARCHAR pricing_strategy_type
        BOOLEAN active
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    vehicle_variants {
        UUID id PK
        UUID category_id FK
        VARCHAR code
        VARCHAR name
        BOOLEAN active
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    pricing_rules {
        UUID id PK
        VARCHAR target_type
        UUID target_id
        VARCHAR rule_type
        TEXT parameters
        INTEGER priority
        BOOLEAN active
        DATE effective_from
        DATE effective_to
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    reservations {
        UUID id PK
        UUID user_id FK
        UUID vehicle_category_id FK
        UUID vehicle_variant_id FK
        INTEGER days
        INTEGER daily_mileage
        INTEGER license_years
        NUMERIC total_price
        VARCHAR status
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }
```

### Tables

#### `users`

Stores customer and admin accounts.

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | `UUID` | `PRIMARY KEY` | Application-generated user identifier |
| `email` | `VARCHAR(255)` | `NOT NULL UNIQUE` | Login email |
| `password_hash` | `VARCHAR(255)` | `NOT NULL` | BCrypt-hashed password |
| `display_name` | `VARCHAR(255)` | `NOT NULL` | User display name |
| `role` | `VARCHAR(20)` | `NOT NULL`, `CHECK (role IN ('CUSTOMER', 'ADMIN'))` | Authorization role |
| `active` | `BOOLEAN` | `NOT NULL DEFAULT TRUE` | Account enabled flag |
| `created_at` | `TIMESTAMP` | `NOT NULL` | Record creation timestamp |
| `updated_at` | `TIMESTAMP` | `NOT NULL` | Last modification timestamp |

#### `vehicle_categories`

Defines rentable vehicle types and their pricing strategy.

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | `UUID` | `PRIMARY KEY` | Category identifier |
| `code` | `VARCHAR(50)` | `NOT NULL UNIQUE` | Machine-readable code (e.g., `SEDAN`) |
| `name` | `VARCHAR(255)` | `NOT NULL` | Display name |
| `description` | `VARCHAR(500)` | | Optional description |
| `pricing_strategy_type` | `VARCHAR(50)` | `NOT NULL DEFAULT 'RULE_BASED'` | Strategy selector for pricing engine |
| `active` | `BOOLEAN` | `NOT NULL DEFAULT TRUE` | Whether category is available for booking |
| `created_at` / `updated_at` | `TIMESTAMP` | `NOT NULL` | Audit timestamps |

#### `vehicle_variants`

Optional sub-types within a category (e.g., specific car models).

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | `UUID` | `PRIMARY KEY` | Variant identifier |
| `category_id` | `UUID` | `NOT NULL FK → vehicle_categories` | Parent category |
| `code` | `VARCHAR(50)` | `NOT NULL`, `UNIQUE (category_id, code)` | Variant code within category |
| `name` | `VARCHAR(255)` | `NOT NULL` | Display name |
| `active` | `BOOLEAN` | `NOT NULL DEFAULT TRUE` | Whether variant is available |
| `created_at` / `updated_at` | `TIMESTAMP` | `NOT NULL` | Audit timestamps |

#### `pricing_rules`

Database-driven pricing configuration.

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | `UUID` | `PRIMARY KEY` | Rule identifier |
| `target_type` | `VARCHAR(20)` | `NOT NULL`, `CHECK (target_type IN ('CATEGORY', 'VARIANT'))` | What the rule applies to |
| `target_id` | `UUID` | `NOT NULL` | Category or variant UUID |
| `rule_type` | `VARCHAR(50)` | `NOT NULL` | Executor type (e.g., `FLAT_DAILY_RATE`) |
| `parameters` | `TEXT` | `NOT NULL` | JSON parameters for the executor |
| `priority` | `INTEGER` | `NOT NULL DEFAULT 0` | Application order (lower first) |
| `active` | `BOOLEAN` | `NOT NULL DEFAULT TRUE` | Whether rule is enabled |
| `effective_from` | `DATE` | | Optional start date |
| `effective_to` | `DATE` | | Optional end date |
| `created_at` / `updated_at` | `TIMESTAMP` | `NOT NULL` | Audit timestamps |

**Index:** `idx_pricing_rules_target` on `(target_type, target_id)` for efficient rule lookup.

#### `reservations`

Stores rental bookings linked to users and categories.

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | `UUID` | `PRIMARY KEY` | Reservation identifier |
| `user_id` | `UUID` | `NOT NULL FK → users` | Owning customer |
| `vehicle_category_id` | `UUID` | `NOT NULL FK → vehicle_categories` | Booked category |
| `vehicle_variant_id` | `UUID` | `FK → vehicle_variants` | Optional specific variant |
| `days` | `INTEGER` | `NOT NULL`, `CHECK (days > 0)` | Rental duration |
| `daily_mileage` | `INTEGER` | `NOT NULL`, `CHECK (daily_mileage >= 0)` | Expected daily mileage |
| `license_years` | `INTEGER` | `NOT NULL`, `CHECK (license_years >= 0)` | Driver license tenure |
| `total_price` | `NUMERIC(10, 2)` | `NOT NULL` | Calculated price at booking/modification time |
| `status` | `VARCHAR(20)` | `NOT NULL`, `CHECK (status IN ('ACTIVE', 'CANCELLED'))` | Reservation state |
| `created_at` / `updated_at` | `TIMESTAMP` | `NOT NULL` | Audit timestamps |

**Indexes:** `idx_reservations_status`, `idx_reservations_user_id`, `idx_reservations_category_id`.

### Database Design Decisions

#### UUID Primary Keys

**Decision:** All tables use `UUID` primary keys generated by the application.

**Why:**
- IDs can be assigned before insert, avoiding a database round-trip.
- UUIDs are safe to expose in API responses without revealing sequential business volume.
- They simplify future distributed or multi-instance deployments.

#### Enum Values as Strings

**Decision:** Roles, statuses, rule types, and strategy types are stored as `VARCHAR`, mapped from Java enums via `@Enumerated(EnumType.STRING)`.

**Why:**
- Human-readable in raw SQL and database tools.
- Adding a new enum value in the application does not require PostgreSQL enum type migrations.

#### Denormalized Pricing Inputs on Reservations

**Decision:** `days`, `daily_mileage`, `license_years`, and `total_price` are stored directly on the reservation record.

**Why:**
- Preserves the exact inputs and computed price at the time of booking, even if pricing rules change later.
- Enables auditability and accurate historical reporting without reconstructing past rule configurations.

#### Check Constraints

**Decision:** Database-level checks enforce `days > 0`, `daily_mileage >= 0`, and `license_years >= 0`.

**Why:**
- Safety net beyond application-level validation in `RentalCriteria`.
- Prevents invalid data from entering via direct SQL or future integrations.

#### Flyway for Schema Management

**Decision:** Schema is version-controlled via Flyway SQL migrations in `src/main/resources/db/migration/`. Hibernate `ddl-auto` is set to `validate`.

**Why:**
- Schema changes are explicit, reviewable, and reproducible across environments.
- The application verifies entity mappings match the schema but does not auto-modify tables.

### Schema Migrations

| Version | File | Description |
|---|---|---|
| V1 | `V1__create_reservations_table.sql` | Initial reservations table (original single-table design) |
| V2 | `V2__create_catalog_and_users.sql` | Users, categories, variants, pricing rules tables |
| V3 | `V3__seed_demo_data.sql` | Demo users, four categories, and requirement-matching pricing rules |
| V4 | `V4__link_reservations_to_users_and_categories.sql` | Adds FK columns to reservations, migrates data, drops `vehicle_type` column |

New schema changes should be added as incremental Flyway scripts (e.g., `V5__add_inventory.sql`), never by modifying existing migration files.

---

## Key Application Design Decisions

### Public Service Interface (`CarRentalService`)

**Decision:** The four required operations — reserve, modify, cancel, and get options — are defined on a Java interface with a single implementation (`CarRentalServiceImpl`).

**Why:**
- Makes the business contract explicit and allows the service to be consumed by REST controllers, CLI tools, or integration tests without coupling to HTTP.
- The REST controller is a thin adapter that translates HTTP requests into service calls.

### Value Object for Rental Input (`RentalCriteria`)

**Decision:** Booking parameters (days, daily mileage, license years) are grouped into an immutable `record` with validation in its compact constructor.

**Why:**
- These three values always travel together. A value object prevents parameter lists from growing and ensures validation happens in one place.
- Java `record` provides immutability and concise syntax.

### Domain-Driven Exception Types

**Decision:** Specific exceptions (`ReservationNotFoundException`, `InvalidReservationStateException`, `CategoryNotFoundException`, etc.) are thrown from the service layer and mapped to HTTP status codes by `GlobalExceptionHandler`.

**Why:**
- Typed exceptions make error conditions explicit in the service contract.
- The API layer translates them to HTTP responses (404, 409, 400, 401, 403) without embedding transport logic in the domain.

| Exception | HTTP Status |
|---|---|
| `ReservationNotFoundException` | 404 Not Found |
| `CategoryNotFoundException`, `VariantNotFoundException` | 404 Not Found |
| `InvalidReservationStateException` | 409 Conflict |
| `UnauthorizedAccessException` | 403 Forbidden |
| `IllegalArgumentException` | 400 Bad Request |
| `IllegalStateException` (no authenticated user) | 401 Unauthorized |

### Separation of Admin and Customer Services

**Decision:** Admin operations (`AdminCatalogService`, `AdminPricingService`) are separate from customer rental operations (`CarRentalServiceImpl`).

**Why:**
- Admin and customer concerns have different validation rules and authorization requirements.
- Keeps the customer-facing service focused on the four core rental operations.

---

## API Endpoints Summary

### Authentication (Public)

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/auth/register` | Register a new customer account |
| `POST` | `/api/auth/login` | Login and receive JWT |

### Reservations (Authenticated)

| Method | Path | Description |
|---|---|---|
| `GET` | `/api/reservations` | List current user's reservations (newest first) |
| `POST` | `/api/reservations` | Reserve a vehicle |
| `PUT` | `/api/reservations/{id}` | Modify an existing reservation |
| `POST` | `/api/reservations/{id}/cancel` | Cancel a reservation |
| `GET` | `/api/reservations/options?days=&dailyMileage=&licenseYears=` | Get all vehicle options sorted by price |

### Admin — Categories (ADMIN role)

| Method | Path | Description |
|---|---|---|
| `GET` | `/api/admin/categories` | List all categories |
| `POST` | `/api/admin/categories` | Create a category |
| `PUT` | `/api/admin/categories/{id}` | Update a category |

### Admin — Variants (ADMIN role)

| Method | Path | Description |
|---|---|---|
| `GET` | `/api/admin/categories/{categoryId}/variants` | List variants for a category |
| `POST` | `/api/admin/categories/{categoryId}/variants` | Create a variant |
| `PUT` | `/api/admin/variants/{variantId}` | Update a variant |

### Admin — Pricing Rules (ADMIN role)

| Method | Path | Description |
|---|---|---|
| `GET` | `/api/admin/pricing-rules` | List all rules (optional `targetType` + `targetId` filter) |
| `POST` | `/api/admin/pricing-rules` | Create a pricing rule |
| `PUT` | `/api/admin/pricing-rules/{id}` | Update a pricing rule |

---

## Seeded Demo Data

Migration `V3` seeds the following for local development and testing:

| Type | Email | Password | Role |
|---|---|---|---|
| Customer | `demo@rental.com` | `demo123` | `CUSTOMER` |
| Admin | `admin@rental.com` | `admin123` | `ADMIN` |

Four vehicle categories (SEDAN, SUV, VAN, PICKUP_TRUCK) with pricing rules matching the original requirements are also seeded.

---

## Testing Strategy

Unit and integration tests cover:

- **Pricing engine** — rule executors, tiered rates, mileage surcharges, conditional fees, rule priority ordering, variant override behavior
- **Service operations** — reserve, modify, cancel lifecycle, ownership enforcement, error cases (not found, already cancelled)
- **Get Options sorting** — verifies ascending price order across all active categories

Tests use an in-memory H2 database (PostgreSQL compatibility mode) via the `test` profile. The same Flyway migrations run against H2, ensuring schema consistency between test and production environments. Pricing unit tests remain pure unit tests with no database dependency where possible.

---

## Configuration

| Variable | Default | Description |
|---|---|---|
| `DB_HOST` | `localhost` | PostgreSQL host |
| `DB_PORT` | `5432` | PostgreSQL port |
| `DB_NAME` | `car_rental` | Database name |
| `DB_USERNAME` | `postgres` | Database user |
| `DB_PASSWORD` | `postgres` | Database password |
| `JWT_SECRET` | (dev default in yaml) | HMAC signing key — **must be changed in production** |
| `JWT_EXPIRATION_MS` | `86400000` (24 hours) | Token expiration |

---

## Future Extensibility

The design supports these extensions without modifying existing code:

1. **New pricing rule types** — add enum value + new `PricingRuleExecutor` class + admin API rule creation.
2. **New pricing strategies** — add enum value + new `PricingStrategy` implementation (e.g., subscription-based pricing).
3. **Variant-level booking** — reservation entity already supports `vehicle_variant_id`; expose variant selection in the public API.
4. **Promotional discounts** — add a `DISCOUNT` rule type or wrap strategies with a decorator.
5. **Vehicle inventory / availability** — add inventory table; consult before confirming reservations.
6. **Multi-location** — add `locations` table with pickup/return location FKs on reservations.
7. **Alternative transports** — implement a CLI or message-queue consumer against the same `CarRentalService` interface.
8. **OAuth2 / social login** — extend `AuthService` with additional authentication providers while keeping JWT issuance.
