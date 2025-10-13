# Technical Memo : QAS 3 – Id Generation

---

## **Issue**

The current system relies on the **H2 Database’s auto-increment feature** to generate entity identifiers.  
This approach introduces **tight coupling** between the domain model and the underlying database, making the system **non-portable** and **difficult to test** or deploy across multiple DBMS environments.

---

## **Problem**

Identifiers are generated only after entities are persisted in the database, violating **Domain-Driven Design (DDD)** principles and preventing entities from existing independently of persistence.  
This limits flexibility, complicates unit testing, and hinders adaptation to other database technologies (e.g., MySQL, MongoDB).

---

## **Summary of Solution**

Implement a **domain-level IdGenerationService** using the **Strategy Pattern**, decoupled from any persistence layer.  
This service generates unique identifiers in multiple formats (e.g., Base65, Timestamp+Hexadecimal) before entities are persisted.  
Configuration of which strategy to use per entity or environment is defined via **YAML-based configuration**, ensuring readability and deployment consistency.

To achieve this, the architecture adopts the following **tactics**:

- **Reduce Coupling** — isolate Id generation from database concerns.
- **Use Intermediary** — introduce an intermediary service between entity creation and persistence.
- **Abstract Common Service** — encapsulate reusable Id logic in a domain service with interchangeable strategies.
- **Defer Binding** — allow runtime configuration of which Id strategy to use, through YAML mappings per environment.

---

## **Factors**

The refactoring must:

- Maintain compatibility with existing persistence repositories.
- Support multiple Id formats and easy future extensions.
- Use **YAML configuration** for per-environment flexibility (e.g., local, CI/CD, production).
- Ensure uniqueness and low latency (<5 ms) per Id generation.
- Remain fully testable without requiring a running database.

--- 

## **Solution**

### **Use intermediary because:**
An intermediary (`IdGenerationService`) separates **entity creation** from **database persistence**, ensuring entities receive Ids **before** they reach the repository.  
This reduces coupling and aligns with **Clean Architecture** principles, allowing persistence technologies to evolve independently.

### **Abstract common service because:**
Encapsulating Id logic within a **common abstract service** (`IIdGenerationStrategy`) enables consistent behavior across all entity types while supporting multiple formats through strategy implementations (`Base65IdStrategy`, `TimestampHexStrategy`).  
This abstraction ensures **modifiability** and **testability**, allowing new algorithms to be introduced without changing domain logic.

### **Defer binding because:**
By **deferring binding** of the concrete strategy until runtime, the system can **select the appropriate Id format dynamically** via **YAML configuration**.  
This enables **multi-client adaptability**, allowing deployments to tailor Id formats or algorithms to their specific data model and DBMS constraints without code modifications.

---

## **Motivation**

Enable the adoption of a **single shared code base** for different clients and deployment environments, each with its own database schema or DBMS technology, while maintaining consistent behavior and predictable Id generation logic.  
YAML configuration ensures a **clear, declarative setup** that avoids environment-variable sprawl while supporting automated CI/CD pipelines.

---

## **Alternatives**

| Option                                | Description                      | Drawbacks                                |
|---------------------------------------|----------------------------------|------------------------------------------|
| **Database auto-increment (current)** | Simple, handled by DB engine     | Strong coupling, no portability          |
| **UUID libraries**                    | Built-in uniqueness              | Poor readability, fixed format           |
| **External Id service (REST)**        | Centralized global Id generation | Network latency, unnecessary dependency  |
| **Domain-based strategies (chosen)**  | Local, flexible, extensible      | Requires minimal additional maintenance  |

---

## **Integration Scope**

Integration testing will focus on the **IdGenerationService** as the **System Under Test (SUT)**, together with its strategies and configuration provider:

- Validate strategy resolution from YAML configuration.
- Ensure Base65 and Timestamp+Hex strategies produce valid, unique results.
- Verify service integration within the entity factory (Ids generated before persistence).
- Confirm portability across multiple DBMS environments (e.g., H2, MySQL).

---

## **Pending Issues**

- **Refactoring effort:** Assess required changes to remove current database-generated Ids and update entity construction logic.
- **Impact scope:** Identify affected domain and repository layers that rely on post-persistence Id generation.
- **Support targets:** Confirm target **DBMS platforms** (H2, MySQL) and **environments** (local, CI/CD).
- **Migration strategy:** Plan for handling of legacy records that already use database-generated Ids.

---

## **Conclusion**

The proposed design introduces a **domain-driven, decoupled Id generation mechanism** that enhances portability, modifiability, and testability.  
By applying the tactics of **Reduce Coupling**, **Use Intermediary**, **Abstract Common Service**, and **Defer Binding** via **YAML configuration**, the system gains the flexibility required to support **multiple clients, databases, and future architectural evolutions** while maintaining consistent and performant behavior.
