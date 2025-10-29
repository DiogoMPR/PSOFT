# Technical Memo : QAS 11 – Persistence Interoperability

---

## **Issue**

---

The system’s persistence layer was originally **tightly coupled to specific frameworks and annotations**, preventing transparent switching or coexistence between multiple persistence technologies.  
This coupling hindered **maintainability**, **testability**, and **deployment flexibility**, as domain entities directly depended on persistence frameworks such as JPA or MongoDB.  
A redesign was required to support **interoperable persistence** across multiple backend configurations (e.g., SQL + Redis or MongoDB + Redis) without altering domain logic.


## **Problem**

The main challenge was to **decouple domain logic from persistence concerns** while ensuring the same functionality and performance across different persistence configurations.  
Entities contained persistence-specific annotations (`@Entity`, `@Document`, etc.), which:

- Created a **hard dependency** between business logic and storage structure.
- Prevented **multi-backend coexistence** or easy environment-driven switching.
- Limited **independent testing** of domain and service layers.

---

## **Summary of Solution**

The architecture was redesigned following **Attribute-Driven Design (ADD)** and **Clean Architecture** principles.  
It now adopts a **Ports and Adapters** approach, separating **domain**, **infrastructure**, and **configuration** responsibilities.

Key aspects include:

- **Domain layer** defines repository interfaces (ports).
- **Infrastructure adapters** implement these interfaces for each persistence backend (SQL, MongoDB, Redis).
- **Mapper components** translate between domain entities and persistence-specific data models.
- **Environment configuration (`.env`)** determines which adapters are active at runtime.
- A **composite repository** optionally merges adapters (e.g., Redis cache + SQL storage).

This allows switching or combining persistence technologies without changing domain or service logic.

---

## **Factors**

| Factor                 | Description                                                                   |
|------------------------|-------------------------------------------------------------------------------|
| **Quality Attributes** | Modifiability, Portability, Testability, Extensibility, Reliability.          |
| **Constraints**        | Configuration-driven setup via `.env`; changes applied after restart.         |
| **Technologies**       | MySQL, MongoDB, Redis.                                                        |
| **Architecture Style** | Clean Architecture (Ports & Adapters / Hexagonal).                            |
| **Patterns Applied**   | Repository, Adapter, Composite, Mapper, Factory, Strategy.                    |

---

## **Solution**

The final solution applies **adapter-driven persistence abstraction** combined with a **composite repository strategy**.  
This ensures each persistence technology (SQL, MongoDB, Redis) is isolated in its own adapter layer while the domain remains pure and framework-independent.

### **Use intermediary because:**
The **Persistence Abstraction Layer** acts as an intermediary, enabling the domain to remain agnostic to persistence frameworks.  
Adapters and mappers handle translation between domain models and persistence schemas.

### **Abstract common service because:**
All persistence operations are defined through **shared repository interfaces**, ensuring consistent CRUD behavior regardless of backend implementation.  
Adapters can be swapped or combined without modifying business logic.

### **Defer binding because:**
Repository binding occurs at **runtime**, based on `.env` configuration variables (e.g., `DB_PROVIDER`, `CACHE_ENABLED`).  
Switching persistence backends only requires configuration changes and a restart—no code changes.
---

## **Motivation**

This architectural refactor was driven by the need to:
- Enable **multi-database interoperability** without altering core business logic.
- Preserve **domain purity** by removing persistence annotations.
- Improve **testability** via interface-driven design.
- Simplify **deployment** and **environment switching** through `.env` configuration.
- Maintain **data consistency** across hybrid persistence setups.

The approach aligns with **Clean Architecture principles**, ensuring the domain layer remains stable and independent while infrastructure components are easily replaceable.

---

## **Alternatives**

| Alternative                               | Description                                                           | Advantages                                 | Disadvantages                                                    | Decision                            |
|-------------------------------------------|-----------------------------------------------------------------------|--------------------------------------------|------------------------------------------------------------------|-------------------------------------|
| **A1 – Annotated Domain Entities**        | Keep persistence annotations within domain objects.                   | Simpler initial setup.                     | Tight coupling; violates SRP and domain isolation.               | ❌ Rejected                          |
| **A2 – Pure Domain + Adapters + Mappers** | Separate domain models and persistence models, connected via mappers. | Strong modularity and interoperability.    | Requires mapping maintenance.                                    | ✅ Selected                          |
| **A3 – Persistence Gateway Service**      | Centralize persistence in an external service.                        | High modularity and isolation.             | Increased complexity, latency, and deployment overhead.          | ⚠️ Consider for distributed systems |
| **A4 – Runtime Dynamic Switching (SPI)**  | Dynamically load adapters without restart.                            | Enables hot-swapping.                      | Complex state management and synchronization.                    | ❌ Deferred                          |
| **A5 – Hybrid Dual Write Strategy**       | Write to multiple stores (e.g., SQL + Mongo) simultaneously.          | Aids migration and analytics.              | Difficult to maintain consistency and transaction integrity.     | 🟡 Future exploration               |

---

## **Pending Issues**

1. **Transaction Consistency Across Persistence Layers**  
   Need to define how transactions behave when using hybrid setups (e.g., Redis + SQL).
2. **Mapper Code Generation**  
   Manual mapping may introduce errors; consider automated mapping tools (e.g., MapStruct).
3. **Startup Validation**  
   Implement robust startup checks to verify the active adapter’s connectivity.
4. **Migration Strategy**  
   Define schema synchronization or data migration scripts between SQL and MongoDB.
5. **Monitoring and Metrics**  
   Introduce health checks for persistence adapters to improve reliability.

---

## **Conclusion**

The implemented architecture achieves **persistence interoperability** through **abstraction, mapping, and adapter-based modularization**.  
It supports seamless configuration-driven switching between SQL + Redis and MongoDB + Redis setups while maintaining **domain independence** and **clean separation of concerns**.

This design:
- Promotes **maintainability** and **testability**.
- Follows **ADD-driven tactics** for modifiability and portability.
- Provides a clear foundation for future extensions (e.g., distributed persistence, runtime reconfiguration).

Future work includes enhancing **transactional coherence**, **automating mappings**, and exploring **live persistence switching** for zero-downtime environments.