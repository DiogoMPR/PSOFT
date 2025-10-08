# QAS 16 – Persistence Interoperability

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
The **Persistence Abstraction Layer**, responsible for mediating between the **domain entities** and the underlying **database technologies (SQL or MongoDB)**.

### 4.2 Rationale
Originally, domain classes contained **Spring Boot persistence annotations** (`@Entity`, `@Document`, etc.), tightly coupling them to specific storage technologies and violating the SRP principle.
This design limited interoperability between relational and non-relational databases.

To achieve persistence interoperability, annotations were **removed from domain entities**.  
Instead, **dedicated data models** and **repository adapters** were introduced for each persistence type, keeping the **domain model pure** and **free of framework dependencies**.

This separation allows:
- Using the same domain model across different persistence systems.
- Defining independent **data models** (`DataModelSQL`, `DataModelMongo`).
- Allowing **repositories** (`RepoSQL`, `RepoMongo`) to convert between data and domain models.
- Simplifying future database migrations or multi-database coexistence.

### 4.3 Expected Outcome
- **No persistence annotations** in domain entities.
- **Repositories** mediate between domain objects and persistence models.
- The **domain layer** is fully independent of any database technology.

---

## 5. Step 4 – Choose Design Concepts That Satisfy the Requirements

This step translates the drivers into concrete design concepts (patterns, tactics, reference architectures) that will enable persistence interoperability while keeping the domain model free of framework annotations.

### 5.1 Applied Tactics

| Quality Attribute   | Tactic / Pattern                           | Description                                                                                      | Implementation example                                                       |
|---------------------|--------------------------------------------|--------------------------------------------------------------------------------------------------|------------------------------------------------------------------------------|
| **Modifiability**   | Separation of Concerns                     | Keep domain objects independent of persistence concerns so domain can evolve without DB changes. | Remove `@Entity`/`@Document` etc. from domain entities.                      |
| **Modifiability**   | Adapter / Repository Pattern               | Provide repository adapters that translate between domain and persistence models.                | `IRepoBook` → `RepoBookSQL` / `RepoBookMongo`.                               |
| **Extensibility**   | Strategy / Factory to select impl          | Defer binding of repository implementation to startup based on `.env`.                           | `RepositoryFactory` or DI profile reads `DB_PROVIDER` env var.               |
| **Testability**     | Dependency Injection / Mocking             | Allow swapping real repos with mocks/fakes in tests.                                             | Use Spring `@Profile` / `@MockBean` or constructor injection.                |
| **Portability**     | Abstract Common Service (Ports & Adapters) | Domain depends on port (interface); adapters implement the port for each DB.                     | `IRepoBook` as port; concrete adapters per DB.                               |
| **Reliability**     | Health checks & Failover                   | Validate repository readiness at startup and provide graceful fallback strategies.               | Startup health check; Circuit-breaker or fallback-to-cache.                  |
| **Performance**     | Cache as adapter (read-through)            | Use Redis adapter in front of primary store for hot reads.                                       | `RedisCacheAdapter` combined with `SQLRepository` in a composite repository. |
| **Maintainability** | Mapper layer                               | Isolate mapping logic between domain and persistence models; centralize it.                      | `Mapper` handles conversion between the domain and `DataModel*`.             |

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

| Component          | Responsibility                                                     | Interface / Methods                            |
|--------------------|--------------------------------------------------------------------|------------------------------------------------|
| **Domain**         | Pure domain entity (no persistence annotations).                   | `getTitle()`, `getAuthor()`, `getIsbn()`       |
| **DataModelSQL**   | Persistence model mapped with JPA annotations for relational DB.   | `@Entity`, `@Table(name="book")`               |
| **DataModelMongo** | Persistence model mapped with Mongo annotations.                   | `@Document(collection="books")`                |
| **IRepoBook**      | Repository interface shared by both implementations.               | `findById()`, `save()`, `delete()`             |
| **RepoSQL**        | Repository implementation using Spring Data JPA.                   | Implements `IRepoBook`                         |
| **RepoMongo**      | Repository implementation using Spring Data MongoDB.               | Implements `IRepoBook`                         |
| **Service**        | Application service using repository abstraction.                  | `createBook()`, `findBook()`, `updateBook()`   |

### 6.2 Data Mapping and Adaptation

- A **mapper utility** (e.g., `BookMapper`) is introduced to convert between **domain** and **data model** objects:
    - `Book → BookDataModelSQL`
    - `BookDataModelSQL → Book`
    - `Book → BookDataModelMongo`
    - `BookDataModelMongo → Book`

- This enables the same service logic to operate independently of database format or technology.

### 6.3 Class Diagram

The following diagram models the **Persistence Interoperability architecture** using the **Composite pattern** within the **Clean Architecture** structure.  
It supports multiple persistence models (e.g., SQL + Redis, MongoDB + Redis) configured via `.env` files.

[ClassDiagram.puml](ClassDiagram.puml)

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

- Persistence interoperability achieved through **adapter-based architecture**.
- Spring Boot annotations limited to **infrastructure models**.
- **.env file** controls which repository adapter (SQL or MongoDB) loads on startup.
- The domain layer remains stable and testable, even when persistence technology changes.

## 8. Step 7 – Iteration Closure and Refinement

This iteration of ADD successfully **decoupled persistence logic** from domain entities, enabling multiple database technologies (SQL + Redis, MongoDB + Redis) to coexist under a unified interface.  
The removal of Spring annotations from domain classes restored **domain purity**, while repository and mapper abstractions ensured **transparent persistence interoperability**.

Future iterations may extend this approach by:
- Introducing **NoSQL hybrid persistence strategies**.
- Exploring **runtime data replication** between SQL and NoSQL.
- Integrating **centralized transaction management** for mixed persistence contexts.