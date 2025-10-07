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

To achieve this, the architecture adopts the following **tactics**:

- **Reduce Coupling** — isolate Id generation from database concerns.
- **Use Intermediary** — introduce an intermediary service between entity creation and persistence.
- **Abstract Common Service** — encapsulate reusable Id logic in a domain service with interchangeable strategies.
- **Defer Binding** — allow runtime configuration of which Id strategy to use, promoting flexibility across environments.

---

## **Factors**

The refactoring must:

- Maintain compatibility with existing persistence repositories.
- Support multiple Id formats and easy future extensions.
- Be deployable in CI/CD environments using different DBMS backends.
- Ensure uniqueness and low latency (<5ms) per Id generation.

--- 

## **Solution**

### **Use intermediary because:**
An intermediary (`IdGenerationService`) separates **entity creation** from **database persistence**, ensuring entities receive Ids **before** they reach the repository.  
This reduces coupling and aligns with **Clean Architecture** principles, allowing persistence technologies to evolve independently.

### **Abstract common service because:**
Encapsulating Id logic within a **common abstract service** (`IIdGenerationStrategy`) enables consistent behavior across all entity types while supporting multiple formats through strategy implementations (`Base65IdStrategy`, `TimestampHexStrategy`).  
This abstraction ensures **modifiability** and **testability**, allowing new algorithms to be introduced without changing domain logic.

### **Defer binding because:**
By **deferring binding** of the concrete strategy until runtime, the system can **select the appropriate Id format dynamically** (via configuration).  
This enables **multi-client adaptability**, allowing deployments to tailor Id formats or algorithms to their specific data model and DBMS constraints without code modifications.

---

## **Motivation**

Enable the adoption of a **single shared code base** for different clients and deployment environments, each with its own database schema or DBMS technology, while maintaining consistent behavior and predictable Id generation logic.

---

## **Alternatives**

| Option                                | Description                      | Drawbacks                                |
|---------------------------------------|----------------------------------|------------------------------------------|
| **Database auto-increment (current)** | Simple, handled by DB engine     | Strong coupling, no portability          |
| **UUID libraries**                    | Built-in uniqueness              | Poor readability, fixed format           |
| **External Id service (REST)**        | Centralized global Id generation | Network latency, external dependency     |
| **Domain-based strategies (chosen)**  | Local, flexible, extensible      | Requires additional code and maintenance |

---

## **Pending Issues**
- **Refactoring effort:** How complex and time-consuming will it be to remove current database-generated Ids and update all entity creation logic?
- **Impact scope:** Which parts of the domain and repository layers require modification to adopt pre-assigned Ids?
- **Support targets:** What **data models** and **DBMS** must the refactored solution explicitly support (e.g., MySQL, MongoDB)?
- **Migration strategy:** How to handle legacy records currently using database-generated Ids?

---

## **Conclusion**

The proposed design introduces a **domain-driven, decoupled Id generation mechanism** that enhances portability, modifiability, and testability.  
By applying the tactics of **Reduce Coupling**, **Use Intermediary**, **Abstract Common Service**, and **Defer Binding**, the system gains the flexibility required to support **multiple clients, databases, and future architectural evolutions** without compromising quality attributes.