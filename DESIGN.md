# Car Rental Service — Design Document

## Overview

This application implements a car rental service that allows users to reserve, modify, and cancel vehicle rentals across four categories: **SEDAN**, **SUV**, **VAN**, and **PICKUP TRUCK**. It also provides a **Get Options** capability that returns all vehicle types with their calculated total prices, sorted from lowest to highest.

The solution is built in Java 17 using Spring Boot and follows object-oriented design principles with a focus on extensibility, separation of concerns, and testability.

---

## Architecture

Note : The current scope does not include user authentication. Therefore, reservation retrieval is implemented as a general reservation listing API. In a production environment, this can be enhanced by associating reservations with authenticated users and exposing user-specific reservation history.

The codebase is organized into distinct layers, each with a single responsibility:

```
com.rental
├── api/            REST endpoints and request/response DTOs
├── service/        Public business interface and orchestration
├── domain/         Core business entities and value objects
├── pricing/        Vehicle-specific pricing logic (Strategy pattern)
├── repository/     Reservation persistence
└── exception/      Domain-specific error types
```

### Layer Responsibilities

| Layer | Responsibility |
|---|---|
| **API** | HTTP transport, input deserialization, output serialization |
| **Service** | Coordinates reservation lifecycle and delegates pricing |
| **Domain** | Encapsulates business entities (`Reservation`, `VehicleType`) and input validation (`RentalCriteria`) |
| **Pricing** | Encapsulates per-vehicle pricing rules behind a common interface |
| **Repository** | Abstracts reservation storage from business logic |

This layered structure keeps transport concerns (REST) separate from business rules (pricing, reservation state), making each layer independently testable and replaceable.

---

## Key Design Decisions

### 1. Strategy Pattern for Pricing

**Decision:** Each vehicle type has its own `PricingStrategy` implementation (`SedanPricingStrategy`, `VanPricingStrategy`, etc.), registered automatically via Spring and aggregated by a `PricingCalculator`.

**Why:**
- Each vehicle category has distinct pricing rules (tiered daily rates, percentage fees, mileage surcharges, license-based surcharges). Isolating these rules into separate classes keeps each strategy small, readable, and independently testable.
- Adding a new vehicle type (e.g., `ELECTRIC_SUV`) requires only a new strategy class annotated with `@Component` — no changes to existing code. This satisfies the Open/Closed Principle.
- The `PricingCalculator` discovers all strategies at startup via Spring's dependency injection, avoiding a hard-coded switch or if-else chain that would grow with every new vehicle type.

**Example — adding a new vehicle type:**
1. Add `ELECTRIC_SUV` to the `VehicleType` enum.
2. Create `ElectricSuvPricingStrategy implements PricingStrategy` with `@Component`.
3. No other files need to change.

### 2. Public Service Interface (`CarRentalService`)

**Decision:** The four required operations — reserve, modify, cancel, and get options — are defined on a Java interface (`CarRentalService`) with a single implementation (`CarRentalServiceImpl`).

**Why:**
- The assignment specifies a public interface with four methods. Defining this as a Java interface makes the contract explicit and allows the service to be consumed by REST controllers, CLI tools, or integration tests without coupling to HTTP.
- The REST controller (`CarRentalController`) is a thin adapter that translates HTTP requests into service calls. This means the core business logic is not tied to the web layer.

### 3. Value Object for Rental Input (`RentalCriteria`)

**Decision:** Booking parameters (days, daily mileage, license years) are grouped into an immutable `record` with validation in its compact constructor.

**Why:**
- These three values always travel together — every pricing calculation and every reservation needs all of them. A value object prevents parameter lists from growing and ensures validation happens in one place.
- Using a Java `record` provides immutability and concise syntax, reducing boilerplate.

### 4. PostgreSQL Persistence with Spring Data JPA

**Decision:** Reservations are persisted to PostgreSQL via a Spring Data JPA repository (`ReservationRepository extends JpaRepository`). Schema is managed by Flyway migrations, and Hibernate validates the entity mapping at startup (`ddl-auto: validate`).

**Why:**
- PostgreSQL provides durable, ACID-compliant storage suitable for production use.
- Spring Data JPA reduces boilerplate for CRUD operations while keeping the service layer decoupled from SQL.
- Flyway ensures schema changes are version-controlled and applied consistently across environments.
- Database connection settings are externalized via environment variables in `application.yaml`, allowing deployment-time configuration without code changes.
- See `DATABASE_DESIGN.md` for the full schema design, ER diagram, and operational setup.

### 5. `BigDecimal` for Monetary Calculations

**Decision:** All prices are represented and calculated using `java.math.BigDecimal` with a scale of 2 and `HALF_UP` rounding.

**Why:**
- Floating-point arithmetic (`double`) introduces rounding errors that are unacceptable for financial calculations. `BigDecimal` provides exact decimal representation.

### 6. Domain-Driven Exception Types

**Decision:** Specific exceptions (`ReservationNotFoundException`, `InvalidReservationStateException`) are thrown from the service layer and mapped to appropriate HTTP status codes (404, 409) by a global exception handler.

**Why:**
- Typed exceptions make error conditions explicit in the service contract. The API layer translates them to HTTP responses without embedding transport logic in the domain.

---

## Pricing Rules Implementation

| Vehicle Type | Rule | Implementation |
|---|---|---|
| **SEDAN** | $20/day if < 10 days; $15/day if ≥ 10 days | `SedanPricingStrategy` compares `criteria.days()` against threshold |
| **VAN** | $22/day + 10% cleaning fee on base amount | `VanPricingStrategy` calculates base, then applies percentage fee |
| **SUV** | $15/day + $0.50 per mile | `SuvPricingStrategy` adds mileage fee using `days × dailyMileage × $0.50` |
| **PICKUP TRUCK** | $30/day + 10% surcharge if licensed < 3 years | `PickupTruckPricingStrategy` conditionally applies surcharge based on `licenseYears` |

The **Get Options** method delegates to `PricingCalculator.getOptions()`, which runs every registered strategy against the given criteria and returns results sorted ascending by `totalPrice`.

---

## API Endpoints

| Method | Path | Description |
|---|---|---|
| `GET` | `/api/reservations` | List all reservations (newest first) |
| `POST` | `/api/reservations` | Reserve a vehicle |
| `PUT` | `/api/reservations/{id}` | Modify an existing reservation |
| `POST` | `/api/reservations/{id}/cancel` | Cancel a reservation |
| `GET` | `/api/reservations/options?days=&dailyMileage=&licenseYears=` | Get all vehicle options sorted by price |

---

## Testing Strategy

Unit tests cover:
- **Pricing rules** — each vehicle type's calculation logic, including edge cases (10-day sedan threshold, inexperienced driver surcharge, mileage fees).
- **Service operations** — reserve, modify, cancel lifecycle, including error cases (not found, already cancelled).
- **Get Options sorting** — verifies ascending price order across all vehicle types.

Tests use an in-memory H2 database (PostgreSQL compatibility mode) via the `test` profile for service-layer integration tests. Pricing unit tests remain pure unit tests with no database dependency.

---

## Future Extensibility

The design supports these extensions without modifying existing code:

1. **New vehicle types** — add enum value + new `PricingStrategy` class.
2. **Customer and inventory tables** — extend schema via new Flyway migrations; see `DATABASE_DESIGN.md`.
3. **Promotional discounts** — wrap or decorate existing strategies with a `DiscountPricingStrategy` (Decorator pattern).
4. **Availability checking** — add an inventory service that the reservation flow consults before confirming.
5. **Alternative transports** — implement a CLI or message-queue consumer against the same `CarRentalService` interface.
