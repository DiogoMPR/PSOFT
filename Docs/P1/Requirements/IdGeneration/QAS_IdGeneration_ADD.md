# QAS 4 – Id Generation

**Attribute-Driven Design (ADD) Full Documentation**

---

## 1. Overview

This document presents the full application of the **Attribute-Driven Design (ADD)** method to the **Quality Attribute Scenario (QAS) 4 - "Id Generation"**.

The goal is to architect a **flexible, reliable, and high-performance Id generation mechanism** that can produce **multiple Id formats** — including **Base65 random codes** and **Timestamp + 6 hexadecimal digits** — for different entity types, while maintaining consistency and interoperability across deployment environments.

---

## 2. Step 1 –  Confirm There Is Sufficient Requirements Information

Before starting design, ADD requires confirming that there is enough clarity on the overall design problem, constraints, and requirements.  
This step ensures all architectural drivers (functional, quality, business, and constraints) are well understood and that any assumptions are explicitly stated.

### 2.1 Objective
Ensure requirements and constraints are clearly identified and aligned with project goals.

### 2.2 Problem Statement
The system must generate **unique identifiers (Ids)** for other entities in different formats based on varying specifications.

### 2.3 Requirements (SMART)

| Requirement    | Description                                                                                   |
|----------------|-----------------------------------------------------------------------------------------------|
| **Specific**   | Ids must be generated in different formats: random Base65 and timestamp+6 hexadecimal digits. |
| **Measurable** | Id generation time ≤ 5ms per request; 0% collision rate.                                      |
| **Attainable** | Possible through modular Id generation strategies.                                            |
| **Relevant**   | Supports future extensibility for new entities and formats.                                   |
| **Time-bound** | Must be operational by deployment to multi-environment CI/CD pipeline.                        |

### 2.4 Variation Points
- **Id formats**: Random Base65 | Timestamp + 6 Hexadecimal digits.
- **Invocation**: Synchronous REST call | Local cached generation.

### 2.5 Evolution Points
- Addition of **custom Id templates per entity type**.
- Plug-in model for integrating new generation algorithms.

---

## 3. Step 2 – Establish Goals and Select Inputs for Iteration

In ADD, Step 2 establishes **the design iteration’s goal** and identifies **which inputs** (requirements, drivers, and constraints) will guide architectural decisions.  
Each iteration focuses on addressing a specific sub-problem, here being **the independence and extensibility of ID generation**.

### 3.1 Iteration Goal
Design a **multi-format Id generation mechanism** that:
- Delivers low-latency (<5ms) performance,
- Ensures format consistency per entity type,
- Allows runtime configurability to add new formats.

### 3.2 Drivers

| Type                  | Description                                                              |
|-----------------------|--------------------------------------------------------------------------|
| **Functional**        | Generate unique Ids for entities with different format specifications.   |
| **Quality Attribute** | Maintain uniqueness, configurability, and low latency.                   |
| **Constraint**        | Must run in multi-environment deployments without central DB dependency. |
| **Business**          | Enhances flexibility and extensibility for future system expansion.      |

---

## 4. Step 3 – Choose Element(s) of the System to Decompose

This step identifies which element(s) in the current architecture will be decomposed or redesigned to satisfy the iteration goal.  
The focus is on those components directly responsible for fulfilling the identified drivers.

### 4.1 Selected Element
The **IdGenerationService** — a new domain-level component to be extracted from the current persistence mechanism (previously handled implicitly by the H2 Database’s auto-increment feature).

### 4.2 Rationale
Currently, entity identifiers (Ids) are being generated automatically by the **H2 Database** through its internal auto-increment mechanism.  
While this approach simplifies initial persistence, it introduces **strong coupling** between the **domain model** and the **database engine**, making entities dependent on a specific data source and schema behavior.

To align with architectural principles defined by the  Domain-Driven Design (DDD) practices, **Id generation must be moved into the domain layer**, ensuring that:

1. **Entities are fully independent of the database** — the same domain model can operate across different storage backends (e.g., H2, MySQL, MongoDB, etc.) without code changes.
2. **Identifiers exist before persistence**, enabling business logic, validation, and event publishing to occur independently of the database transaction.
3. **Portability and testability** are improved — entities can be instantiated and manipulated in memory or unit tests without needing a database connection.
4. **Consistency across environments** is maintained — the same id generation logic applies whether the system runs locally, in Docker, or in the Cloud.

Therefore, the **IdGenerationService** is introduced as a **domain service**, encapsulating the logic for generating Ids in multiple formats (e.g., Base65, Timestamp + Hexadecimal), completely decoupled from persistence concerns.  
This enables the **Repository** layer to simply persist pre-identified entities, rather than relying on the database to assign identifiers.

### 4.3 Expected Outcome
By decomposing Id creation into a standalone domain service:
- The system **eliminates dependency on database-specific features** like `AUTO_INCREMENT` or sequences.
- The domain model gains **autonomy**, aligning with **Clean Architecture** and **Hexagonal Architecture** principles.
- It becomes easier to integrate new persistence mechanisms or migrate databases without changing domain logic.
- It supports **deterministic and customizable Id formats**, which the database alone cannot ensure.

---

## 5. Step 4 – Choose one or more design concepts that satisfy the inputs of the iteration

This phase translates architectural drivers into **concrete design concepts** — patterns, tactics, and reference architectures — that shape how the decomposed element will fulfill its responsibilities.

### 5.1 Applied Tactics

| Quality Attribute   | Tactic                       | Description                                                                                                                       | Implementation                           |
|---------------------|------------------------------|-----------------------------------------------------------------------------------------------------------------------------------|------------------------------------------|
| **Modifiability**   | **Encapsulation**            | Isolate Id logic in a single service (IdGenerationService) so changes to algorithms do not affect entity creation or persistence. | Domain Service boundary                  |
| **Modifiability**   | **Separation of Concerns**   | Divide Id format strategies using the Strategy Pattern.                                                                           | `IIdGenerationStrategy` interface        |
| **Performance**     | **Pre-computation**          | Generate Ids in memory, avoiding database latency.                                                                                | Local generator methods                  |
| **Portability**     | **Abstraction**              | Eliminate dependency on DB vendor; abstract Id generation away from persistence.                                                  | Repository saves pre-identified entities |
| **Testability**     | **Deterministic interfaces** | Strategies can be mocked or injected for predictable test outputs.                                                                | Dependency injection                     |
| **Scalability**     | **Stateless design**         | No shared mutable state; enables scaling and future distribution.                                                                 | Stateless service methods                |
| **Reliability**     | **Timestamp inclusion**      | Embed time component to ensure uniqueness across instances.                                                                       | TimestampHexStrategy                     |
| **Extensibility**   | **Plug-in architecture**     | Allow future Id algorithms to be registered dynamically.                                                                          | Strategy registration factory            |

### 5.2 Reference Architectures and Patterns
- **Domain-Driven Design (DDD)** – domain services encapsulate behavior independent of persistence.
- **Clean Architecture / Hexagonal Architecture** – separates domain logic from infrastructure (DB, API).
- **Strategy Pattern** – interchangeable Id generation algorithms.
- **Factory Pattern** – entities receive Ids at creation time.
- **Configuration via YAML** – defines which strategy to use per environment, maintaining consistency and human readability.

### 5.3 Architectural Design Alternatives and Rationale

| Alternative                                      | Description                                              | Advantages                                        | Disadvantages                                                        | Decision                 |
|--------------------------------------------------|----------------------------------------------------------|---------------------------------------------------|----------------------------------------------------------------------|--------------------------|
| **A1 – Database-generated IDs**                  | Continue using AUTO_INCREMENT or sequences in the DB.    | Simple to implement; handled by DB.               | Tight coupling to DB; breaks portability; violates DDD independence. | ❌ Rejected               |
| **A2 – Application-layer ID Service (Domain)**   | Generate IDs within the domain service using strategies. | Independent of DB; easily extended; portable.     | Slightly more code; must ensure uniqueness logic.                    | ✅ **Chosen**             |
| **A3 – Distributed ID Generator (Microservice)** | Centralized service issuing IDs via REST.                | Global uniqueness across systems; cloud-scalable. | Adds network latency; unnecessary within current architecture scope. | ❌ Rejected for now       |
| **A4 – UUID v4 / v7 Generator**                  | Use built-in UUID libraries.                             | Guaranteed uniqueness; easy to implement.         | Low readability; fixed format (non-customizable).                    | 🟡 Optional fallback     |

### 5.4 Decision Rationale
The team selected **Alternative A2 (Domain-level ID Service)** as it:
- Best aligns with **DDD and Clean Architecture** principles.
- Supports **multiple formats and extensibility**.
- Avoids DB-specific dependencies.
- Integrates directly with **YAML-based configuration**, enabling per-environment strategy selection without code changes.
- Balances **performance and maintainability** within the current project scope.

---

## 6. Step 5 – Instantiate Architectural Elements, Allocate Responsibilities, and Define Interfaces

In this step, design concepts are instantiated into **specific architectural elements**.  
Responsibilities are assigned, and interfaces are defined to ensure clear communication paths between components.

### 6.1 Main Components

| Component                 | Responsibility                                 | Interface / Methods                |
|---------------------------|------------------------------------------------|------------------------------------|
| **IdGenerationService**   | Central domain service for Id creation.        | `generateId(EntityType type)`      |
| **IIdGenerationStrategy** | Defines contract for Id algorithms.            | `generate(): String`               |
| **Base65IdStrategy**      | Generates Base65 encoded random IDs.           | Implements `IIdGenerationStrategy` |
| **TimestampHexStrategy**  | Generates timestamp + 6 hexadecimal digit IDs. | Implements `IIdGenerationStrategy` |
| **YamlConfigProvider**    | Reads and maps Id strategy definitions.        | `getStrategyConfig(String key)`    |
| **EntityFactory**         | Creates domain entities with pre-assigned IDs. | `create<T>()`                      |

---

### 6.2 Interaction Diagram

![InteractionDiagram.png](InteractionDiagram.png)

## 7. Step 6 – Evaluate and Refine the Architecture

This step validates that the chosen architecture satisfies quality goals and identifies necessary refinements or trade-offs.  
The analysis combines **tactic evaluation**, **alternative comparison**, and **scenario-based testing**.

### 7.1 Trade-Off Analysis

| Concern                        | Benefit                      | Cost                                    |
|--------------------------------|------------------------------|-----------------------------------------|
| **Decoupling from DB**         | Portability, flexibility     | Slightly higher complexity              |
| **Extensibility via Strategy** | Easy addition of new formats | Slight increase in abstraction overhead |
| **Timestamp tactic**           | Guarantees uniqueness        | Slightly longer Id length               |
| **YAML-based configuration**   | Declarative flexibility      | Slightly slower startup due to parsing  |
| **Stateless design**           | Scalability, concurrency     | Requires deterministic algorithms       |

### 7.2 Outcome
- The applied tactics collectively achieve the desired **modifiability**, **portability**, and **reliability** goals.
- YAML configuration ensures **clean separation of environment settings** from code.
- Performance remains within required thresholds (< 5 ms / Id).
- Architecture is **ready for future integration** with distributed Id services if scalability demands increase.

---

## 8. Step 7 – Iteration Closure and Refinement

This iteration of ADD successfully transitioned Id creation from the **infrastructure layer** to the **domain layer**, applying relevant tactics and evaluating architectural options.  
The refined approach using **YAML-based configuration** allows new strategies to be defined declaratively, minimizing coupling and maximizing testability.  
Future iterations may explore **distributed Id microservices**, **metadata-based Id templates**, or **parallelized generators** to evolve the design further.may explore **distributed Id microservices**, **centralized registries**, or **metadata-based Id configuration** to evolve the design further.