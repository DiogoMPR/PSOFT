# Technical Memo : QAS 16 – Persistence Interoperability

---

## **Issue**

---

The system’s persistence layer was tightly coupled to a specific database technology (via JPA), preventing smooth switching to alternative persistence mechanisms.  
This coupling violated the **Single Responsibility Principle (SRP)** and limited **maintainability**, **testability**, and **deployment flexibility**.  
A redesign was required to enable **persistence interoperability** across **SQL+Redis** and **MongoDB+Redis** configurations.


## **Problem**

The main challenge was to **decouple domain entities from persistence frameworks** while maintaining functionality and performance.  
Domain entities contained persistence annotations such as `@Entity` and `@Document`, directly binding business logic to the database schema.  
This prevented:
- The use of multiple persistence backends in parallel.
- Simple configuration-driven switching between databases.
- Independent testing of the domain layer.

---

## **Summary of Solution**

The architecture was restructured using **Attribute-Driven Design (ADD)** and **Clean Architecture** principles.  
The persistence layer now follows a **Ports and Adapters** model, where:
- The **domain** layer defines repository interfaces (ports).
- **Adapters** implement these interfaces for different databases (SQL, MongoDB, Redis).
- A **composite repository** can integrate multiple adapters (e.g., Redis cache + SQL).
- Configuration is driven by environment variables defined in `.env` files.

This design enables switching persistence providers without modifying domain or service logic.

---

## **Factors**

| Factor                 | Description                                                                   |
|------------------------|-------------------------------------------------------------------------------|
| **Quality Attributes** | Modifiability, Testability, Portability, Reliability, Extensibility.          |
| **Constraints**        | Must use `.env` configuration and support system restart for reconfiguration. |
| **Technologies**       | MySQL MongoDB, Redis.                                                         |
| **Architecture Style** | Clean Architecture (Hexagonal / Ports and Adapters).                          |
| **Patterns Applied**   | Repository, Adapter, Composite, Mapper, Factory, Strategy.                    |

---

## **Solution**

The adopted solution uses a **Clean Architecture** structure combined with the **Composite** and **Adapter** patterns to enable seamless interoperability between persistence mechanisms (SQL + Redis or MongoDB + Redis).  
This ensures that the **domain layer** remains independent of framework dependencies, while persistence behavior can be dynamically configured through the **`.env` file**.

### **Use intermediary because:**
An intermediary **Persistence Abstraction Layer** allows the system to decouple the domain model from persistence concerns.  
Adapters (e.g., `RepoSQL`, `RepoMongo`, `RepoRedis`) translate between domain entities and data storage formats, supporting multiple persistence backends under a unified interface (`IRepository`).

### **Abstract common service because:**
By introducing an **interface-driven repository abstraction**, the application can manage CRUD operations independently of the underlying database.  
This abstraction permits substituting or combining persistence providers (e.g., SQL + Redis) without impacting domain or service logic.

### **Defer binding because:**
Binding to specific repository implementations is deferred until **runtime configuration**, managed via `.env` variables (`DB_PROVIDER`, `CACHE_ENABLED`).  
This allows easy switching of persistence providers by modifying configuration files and restarting the system, in line with maintainability and deployment constraints.

---

## **Motivation**

This architectural refactor was motivated by the need to:
- Support **multiple persistence technologies** without modifying business logic.
- Achieve **testability** and **domain purity** by removing Spring annotations from domain classes.
- Enable **environment-based configurability** through `.env` files, improving deployment flexibility.
- Ensure **zero downtime** and **data consistency** during persistence switching.

The new design achieves alignment with **Clean Architecture principles**—the domain remains stable while the infrastructure is replaceable.

---

## **Alternatives**

| Alternative                               | Description                                                         | Advantages                               | Disadvantages                                                   | Decision                            |
|-------------------------------------------|---------------------------------------------------------------------|------------------------------------------|-----------------------------------------------------------------|-------------------------------------|
| **A1 – Annotated Domain Entities**        | Keep Spring annotations in domain objects (`@Entity`, `@Document`). | Simple, minimal refactoring.             | Tight coupling to persistence layer; violates clean boundaries. | ❌ Rejected                          |
| **A2 – Pure Domain + Adapters + Mappers** | Separate domain models and persistence models with adapter mappers. | High flexibility, strong domain purity.  | Requires mapping maintenance.                                   | ✅ Selected                          |
| **A3 – Centralized Persistence Gateway**  | Create an external microservice for persistence.                    | Centralized control, high modularity.    | Increased complexity and latency.                               | ⚠️ Consider for distributed systems |
| **A4 – Dynamic Runtime Switching (SPI)**  | Load persistence modules dynamically without restart.               | Maximum flexibility.                     | Very complex to implement; unnecessary for current scope.       | ❌ Deferred                          |
| **A5 – Hybrid Dual Write**                | Simultaneous writes to both SQL and MongoDB.                        | Simplifies migration; enables analytics. | Complex sync and transaction management.                        | 🟡 For future exploration           |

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

The solution implements **persistence interoperability** by using **adapter-driven abstraction** with a **Composite Repository pattern**, ensuring domain purity and flexibility.  
Switching between SQL + Redis or MongoDB + Redis is now controlled through the `.env` configuration, minimizing deployment effort and avoiding code-level changes.

This architecture:
- Promotes **clean separation of concerns**.
- Facilitates **maintainability and testing**.
- Aligns with **ADD** principles for modifiability and portability.
- Lays a strong foundation for **future runtime configurability** and **hybrid persistence expansion**.

Future iterations will focus on:
- Enhancing **transactional consistency** across multiple stores.
- Automating mapping generation.
- Exploring **runtime switching** with minimal downtime.