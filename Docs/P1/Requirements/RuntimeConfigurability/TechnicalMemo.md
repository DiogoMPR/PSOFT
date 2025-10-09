# Technical Memo : QAS 10 – Runtime Configurability

---

## **Issue**

The system currently binds its components (persistence, Id generation, and external API providers) statically at compile time.  
Any configuration change—such as switching databases or Id generation strategies—requires code modification and redeployment, reducing flexibility and maintainability.

---

## **Problem**

The architecture lacks **configuration-driven adaptability**.  
This limitation prevents operators from adjusting system behavior across environments (e.g., switching from (Redis + MySQL) to (Redis + MongoDB), or changing the Id generation strategy) without modifying the codebase.  
As a result, deployment and maintenance processes are inefficient, and the system violates Clean Architecture’s independence from infrastructure.

---

## **Summary of Solution**

Implement **startup-time deferred binding** through a **configuration-driven initialization process**.  
Configuration files (YAML, JSON, or `.env`) define which concrete implementations should be used at startup.  
When the system restarts, the **StartupBinder** reads these definitions and dynamically binds the appropriate implementations to the system interfaces.

This ensures:
- No code changes are needed for reconfiguration.
- Startup validation guarantees consistency before activation.
- The same executable can be reused across environments.

---

## **Factors**

- **Quality Attributes:** Modifiability, Portability, Maintainability.
- **Constraints:** Configuration must be applied **between executions**, not at runtime.
- **Drivers:**
    - Independence from infrastructure and DB.
    - Simplified environment-specific configuration.
    - Support for extensibility through new adapters or strategies.
- **Trade-offs:** Slightly longer startup time and higher configuration complexity.

---

## **Solution**

### **Use intermediary because:**
An **intermediary component (StartupBinder)** is needed to interpret the configuration file and dynamically assign the correct implementation to each interface.  
This promotes **loose coupling** and **deferred dependency resolution**, isolating configuration logic from business logic.

### **Abstract common service because:**
Common abstractions (`IPersistenceAdapter`, `IIdGenerationStrategy`, `IIsbnProvider`) allow multiple implementations (e.g., `MySQLAdapter`, `MongoAdapter`, `TimestampStrategy`, `GoogleBooksProvider`) to coexist under a shared contract.  
This supports **polymorphism**, **testability**, and **future extensibility**.

### **Defer binding because:**
Deferring binding to **startup time** enables system reconfiguration through files rather than recompilation.  
This aligns with the **Dependency Inversion Principle** and Clean Architecture, ensuring the domain layer remains unaffected by infrastructural changes.

---

## **Motivation**

By restarting the system, new configurations are applied predictably and safely.  
This reduces operational risk while maintaining strong adherence to **DDD** and **Clean Architecture** principles.

---

## **Alternatives**

| Alternative                                       | Description                                                   | Decision     | Rationale                                                 |
|---------------------------------------------------|---------------------------------------------------------------|--------------|-----------------------------------------------------------|
| **A1 – Hard-coded Binding**                       | Implementations referenced directly in code.                  | ❌ Rejected   | Inflexible; violates modifiability requirements.          |
| **A2 – Startup Deferred Binding (Config-driven)** | Resolve implementations via configuration on startup.         | ✅ **Chosen** | Balances flexibility, safety, and simplicity.             |
| **A3 – Runtime Rebinding**                        | Change bindings dynamically while running.                    | 🔜 Future    | Adds complexity; unnecessary for project scope.           |
| **A4 – Centralized Config Service**               | Store and manage configuration centrally (e.g., Consul/Etcd). | 🟡 Future    | Improves scalability; requires additional infrastructure. |

---

## **Pending Issues**

- Configuration validation schema must be formalized to prevent startup errors.
- Health checks should be extended to validate connectivity and adapter compatibility.
- Centralized configuration management (A4) may be introduced in later iterations.

---

## **Conclusion**

The adopted **startup-time configuration binding** provides a flexible yet predictable mechanism to reconfigure the system across environments.  
It improves **modifiability**, **maintainability**, and **portability** without adding runtime complexity.  
Future refinements may include **centralized configuration management** and **dynamic reconfiguration capabilities**, but the current design meets all academic and operational requirements for this iteration.