# QAS 11 – Persistence Interoperability

**Attribute-Driven Design (ADD) Full Documentation**

---

## 1. Overview

This document presents the **application of the Attribute-Driven Design (ADD) method** for the **Persistence Interoperability** quality attribute scenario (QAS 16).

The goal is to design an architecture that supports **multiple persistence technologies** (Redis + SQL and Redis + MongoDB), allowing smooth switching or coexistence between them without impacting domain logic or requiring code changes in upper layers.

---

## 2. Step 1 – Confirm There Is Sufficient Requirements Information

### 2.1 Objective
Enable the system to integrate and interchange between persistence mechanisms (Redis + SQL and Redis + MongoDB) while preserving domain integrity and operational continuity.

### 2.2 Problem Statement
The current persistence layer is tightly coupled to a specific database implementation (Spring Boot). This rigidity prevents the integration of alternative data stores, limiting scalability, caching strategies, and flexibility.

### 2.3 Requirements (SMART)

| Requirement      | Description                                                                   |
|------------------|-------------------------------------------------------------------------------|
| **Specific**     | The system must support both SQL and NoSQL databases (MongoDB) with Redis.    |
| **Measurable**   | Switching persistence backends must be achievable in ≤ 30 seconds.            |
| **Attainable**   | Achievable through abstraction layers and configuration-driven bindings.      |
| **Relevant**     | Ensures adaptability to diverse storage needs and deployment environments.    |
| **Time-bound**   | Implementation expected before production deployment milestone.               |

### 2.4 Variation Points
- **Persistence technology:** MySQL, MongoDB, Redis.
- **Caching strategy:** write-through, write-behind, or read-through cache.
- **Configuration source:** .env file

### 2.5 Evolution Points
- Future integration with distributed databases or cloud-managed stores (e.g., Azure Cosmos DB, AWS DynamoDB).
- Automated migration scripts between persistence models.

---

## 3. Step 2 – Establish Goals and Select Inputs for Iteration

### 3.1 Iteration Goal
Design for **persistence interoperability** through abstraction of repository interfaces, ensuring that changes in the underlying data source do not affect the domain model or application services.

### 3.2 Drivers

| Type                    | Description                                                      |
|-------------------------|------------------------------------------------------------------|
| **Functional**          | Application must persist data in the selected storage engine(s). |
| **Quality Attribute**   | Interoperability between multiple persistence backends.          |
| **Constraint**          | Switching mechanism must not cause data loss.                    |
| **Business**            | Enables operational flexibility and cloud portability.           |

---

## 4. Step 3 – Choose Element(s) of the System to Decompose

### 4.1 Selected Element
The **Persistence Abstraction Layer**, responsible for mediating between **domain entities** and the underlying **persistence technologies** (e.g., SQL, MongoDB, Redis).

### 4.2 Rationale
Initially, several domain classes contained persistence-related annotations and framework dependencies (JPA annotations), creating strong coupling between domain logic and database implementations.

To ensure persistence interoperability:
- All persistence annotations were **removed from domain entities**, keeping them pure POJOs.
- Dedicated **data models** were introduced under the infrastructure layer for each supported database.
- **Mapper classes** were implemented to translate between **domain models** and **persistence models**.
- **Repository adapters** were added to encapsulate persistence-specific logic and implement common repository interfaces.

This separation allows each persistence technology to evolve independently while preserving a unified domain layer.

### 4.3 Expected Outcome
- **Domain entities remain persistence-agnostic.**
- **Data models** represent persistence-specific structures (SQL, MongoDB, etc.).
- **Mappers** handle conversion between domain and persistence models.
- **Repositories** can be switched transparently without altering domain or service layers.

---

## 5. Step 4 – Choose Design Concepts That Satisfy the Requirements

This step translates the drivers into concrete design concepts (patterns, tactics, reference architectures) that will enable persistence interoperability while keeping the domain model free of framework annotations.

### 5.1 Applied Tactics

### 5.1 Applied Tactics

| Quality Attribute   | Tactic / Pattern                   | Description                                                                                          | Implementation example                                                                      |
|---------------------|------------------------------------|------------------------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------------|
| **Modifiability**   | Separation of Concerns             | Keep domain models independent of persistence frameworks.                                            | Remove all JPA / Mongo annotations from domain classes.                                     |
| **Extensibility**   | Mapper Pattern                     | Provide bidirectional conversion between domain entities and persistence-specific data models.       | `EntityMapper` converts `DomainEntity ↔ DataModelSQL/Mongo`.                                |
| **Portability**     | Repository Adapter Pattern         | Define shared repository interfaces and create specific adapters for each persistence backend.       | `IEntityRepository` implemented by `EntityRepositorySQL` / `EntityRepositoryMongo`.         |
| **Maintainability** | Mapper Isolation                   | Centralize domain-to-data model mapping logic for clarity and testing.                               | `EntityMapper` used by repositories to handle conversion logic.                             |
| **Testability**     | Dependency Injection               | Inject the correct repository adapter at runtime based on configuration.                             | Spring profiles or `.env` define active persistence type.                                   |

### 5.2 Reference Architectures and Patterns

- **Hexagonal (Ports & Adapters)** — Domain model is the center; repository interfaces (ports) define access; adapters implement DB specifics.
- **Repository Pattern** — Provides a collection-like interface for domain objects.
- **Adapter / Mapper** — Convert between domain objects and persistence models (DTOs/entities).
- **Factory / Strategy** — Decide which adapter to instantiate based on configuration (`.env`).
- **Dependency Injection (DI)** — Use Spring DI to wire the chosen adapter at startup.
- **Composite Repository** — Combine multiple adapters (e.g., SQL + Redis) under a single interface to support caching or hybrid strategies.
- **Health Check & Validation** — Startup checks verify DB connections and mapping correctness; block readiness until validated.

### 5.3 Architectural Design Alternatives and Rationale

| Alternative                                            | Description                                                                                                                                                  | Advantages                                                                                    | Disadvantages                                                                                                                              | Decision                                          |
|--------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------|---------------------------------------------------|
| **A1 — Annotated Domain Entities (current)**           | Keep JPA annotations inside the domain classes (e.g. `@Entity` on `Book`).                                                                                   | Simple, less mapping code.                                                                    | Tight coupling between domain and persistence; low portability; hard to support multiple DBs.                                              | ❌ Rejected                                        |
| **A2 — Pure Domain + Data Models + Adapters (chosen)** | Domain classes are POJOs (no persistence annotations). Separate persistence models (with Spring annotations) and repository adapters translate between them. | Domain purity, high portability, testability; easy to support multiple DBs and hybrid setups. | More mapping code and adapter maintenance.                                                                                                 | ✅ Chosen                                          |
| **A3 — Persistence Gateway Microservice**              | Central microservice that provides a stable persistence API; all services call it.                                                                           | Centralized persistence logic, single point of change for DB migration.                       | Network latency, extra operational complexity, potential single point of failure; more infra.                                              | ⚠️ Consider for large scale / multi-tenant setups |
| **A4 — Dual-Write / Polyglot Persistence**             | Application writes to multiple stores (SQL + Mongo) simultaneously; read-from appropriate store.                                                             | Great for migration and specialized queries.                                                  | Complex consistency, transactionality, error handling and sync logic.                                                                      | 🟡 Suitable for migration phases only             |
| **A5 — Runtime Plugin + Hot-Swap (SPI/reflection)**    | Dynamically load repository implementations at runtime without restart.                                                                                      | Maximum flexibility; zero-downtime switching (if implemented).                                | Much higher complexity (classloading, state sync), concurrency concerns, not required by current constraints (professor requires restart). | ❌ Deferred (future exploration)                   |

**POJO -** Plain Old Java Object is a simple, ordinary Java object that is not restricted by any special framework or convention. POJOs are designed for data modeling and to promote reusable, portable, and maintainable code by focusing on core business logic rather than framework-specific requirements.

### 5.4 Decision Rationale

We selected **A2 — Pure Domain + Data Models + Adapters** because it best satisfies the primary drivers:

- **Domain independence**: Domain objects remain framework-free and portable across persistence technologies (meets professor requirement).
- **Interoperability**: Clear adapter boundaries make it straightforward to add `RepoSQL`, `RepoMongo`, or other adapters (Redis cache adapter) without touching domain code.
- **Testability**: Interfaces allow easy mocking in unit and integration tests; mappers centralize deterministic translation logic.
- **Operational simplicity**: Using `.env` to select the active adapter keeps deployment simple (edit env var + restart), which matches the operational constraint to apply config changes on restart rather than hot-swap.
- **Maintenance vs. benefit trade-off**: Mapping and adapter code is additional work, but it's a manageable and localized cost compared to the long-term benefits (portability, maintainability, multi-DB support).

**Implementation notes / operational safeguards**
- Use a small, centralized `Mapper` (or code-generate mappers) to reduce mapping errors and duplication.
- Implement startup validation that:
    - Ensures the configured adapter can connect and map domain objects (smoke test).
    - Fails fast if required (avoid partial startup).
- Add a composite repository pattern if you want hybrid behavior (e.g., `SQL + Redis`): the composite delegates writes to SQL and populates cache, and reads check Redis first.
- Document `.env` variables (e.g. `DB_PROVIDER=mysql|mongo` and `CACHE_ENABLED=true`) and the expected mapping rules per provider.

---

## 6. Step 5 – Instantiate Architectural Elements, Allocate Responsibilities, and Define Interfaces

### 6.1 Main Components

| Component                | Responsibility                                                       | Interface / Methods                            |
|--------------------------|----------------------------------------------------------------------|------------------------------------------------|
| **Domain Entity**        | Core business logic, free of persistence dependencies.               | Domain methods only (no annotations).          |
| **DataModelSQL**         | SQL persistence representation with JPA annotations.                 | `@Entity`, `@Table`, field mappings.           |
| **DataModelMongo**       | MongoDB persistence representation with Mongo annotations.           | `@Document`, `@Field`, field mappings.         |
| **Mapper**               | Converts between domain entities and persistence data models.        | `toDataModel()`, `toDomainEntity()`.           |
| **Repository Interface** | Abstraction defining persistence operations.                         | `findById()`, `save()`, `delete()`, etc.       |
| **Repository Adapter**   | Concrete repository for a specific persistence technology.           | Implements `Repository Interface`.             |

### 6.2 Data Mapping and Adaptation

All domain–persistence conversions are delegated to **mapper classes**, ensuring consistency and testability.

- Domain ↔ SQL: `EntityMapperSQL`
- Domain ↔ MongoDB: `EntityMapperMongo`
- Domain ↔ Redis: `EntityMapperRedis` (optional for caching)

Repositories depend exclusively on mappers for persistence translation, maintaining strict separation between domain logic and infrastructure details.

### 6.3 Class Diagram

The following diagram models the **Persistence Interoperability architecture** using the **Composite pattern** within the **Clean Architecture** structure.  
It supports multiple persistence models (e.g., SQL + Redis, MongoDB + Redis) configured via `.env` files.

![ClassDiagram.png](ClassDiagram.png)
## 7. Step 6 – Evaluate and Refine the Architecture

### 7.1 Trade-Off Analysis

| Concern                               | Benefit                                                  | Cost                                         |
|---------------------------------------|----------------------------------------------------------|----------------------------------------------|
| **Domain Purity**                     | Independence from persistence technologies.              | Slightly more boilerplate for mapping.       |
| **Repository Abstraction**            | Facilitates switching DBs transparently.                 | Requires maintaining multiple adapters.      |
| **Annotation Relocation**             | Keeps persistence-specific logic isolated.               | Data models must stay synchronized.          |
| **Mapper Layer**                      | Enables consistent domain–data translation.              | Adds minor runtime overhead.                 |
| **Startup Configuration via .env**    | Dynamic database selection (SQL vs MongoDB).             | Requires system restart to apply changes.    |

### 7.2 Outcome

- Persistence interoperability achieved through **adapter and mapper architecture**.
- Domain layer remains **framework-independent** and **free of persistence annotations**.
- **Mapper layer** provides a consistent, testable translation between domain and persistence models.
- **Repository adapters** encapsulate database-specific details under shared interfaces.
- Active persistence backend (SQL, MongoDB, Redis) is determined by **configuration variables** at startup.

## 8. Step 7 – Iteration Closure and Refinement

This iteration of ADD successfully **decoupled persistence logic** from domain entities, enabling multiple database technologies (SQL + Redis, MongoDB + Redis) to coexist under a unified interface.  
The removal of Spring annotations from domain classes restored **domain purity**, while repository and mapper abstractions ensured **transparent persistence interoperability**.

Future iterations may extend this approach by:
- Introducing **NoSQL hybrid persistence strategies**.
- Exploring **runtime data replication** between SQL and NoSQL.
- Integrating **centralized transaction management** for mixed persistence contexts.