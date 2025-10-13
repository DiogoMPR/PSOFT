# Technical Memo : QAS 10 – Runtime Configurability

---

## **Issue**

The system currently binds its components (persistence, ID generation, and external API providers) statically at compile time.  
Any configuration change—such as switching databases or ID generation strategies—requires code modification and redeployment, reducing flexibility and maintainability.

---

## **Problem**

The architecture lacks **configuration-driven adaptability**.  
This limitation prevents operators from adjusting system behavior across environments (e.g., switching from (Redis + MySQL) to (Redis + MongoDB), or changing the ID generation strategy) without modifying the codebase.  
As a result, deployment and maintenance processes are inefficient, and the system violates **Clean Architecture’s principle of independence from infrastructure**.

---

## **Summary of Solution**

Implement **startup-time deferred binding** through a **YAML-based configuration system**.  
The `application.yml` file defines which concrete implementations should be used at startup.  
When the system restarts, the **StartupBinder** reads this configuration and dynamically binds the appropriate implementations to their respective interfaces.

This ensures:
- No code changes are needed for reconfiguration.
- Startup validation guarantees consistency before activation.
- The same executable can be reused across environments.

---

## **Factors**

- **Quality Attributes:** Modifiability, Portability, Maintainability.
- **Constraints:** Configuration must be applied **between executions**, not at runtime.
- **Drivers:**
  - Independence from infrastructure and database implementations.
  - Simplified environment-specific configuration.
  - Support for extensibility through new adapters or strategies.
- **Trade-offs:** Slightly longer startup time and higher configuration complexity.

---

## **Solution**

### **Use intermediary because:**
An **intermediary component (StartupBinder)** interprets the YAML configuration file and dynamically assigns the correct implementation to each interface.  
This promotes **loose coupling** and **deferred dependency resolution**, isolating configuration logic from business logic.

### **Abstract common service because:**
Common abstractions (`IPersistenceAdapter`, `IIdGenerationStrategy`, `IIsbnProvider`) allow multiple implementations (e.g., `MySQLAdapter`, `MongoAdapter`, `TimestampHexStrategy`, `Base65IdStrategy`, `GoogleBooksProvider`) to coexist under a shared contract.  
This supports **polymorphism**, **testability**, and **future extensibility**.

### **Defer binding because:**
Deferring binding to **startup time** enables reconfiguration through the YAML file rather than recompilation.  
This aligns with the **Dependency Inversion Principle** and Clean Architecture, ensuring the domain layer remains unaffected by infrastructural changes.

---

## **Motivation**

By restarting the system, new configurations from the YAML file are applied predictably and safely.  
This reduces operational risk while maintaining strong adherence to **DDD** and **Clean Architecture** principles.

---

## **Alternatives**

| Alternative                                         | Description                                                   | Decision     | Rationale                                                 |
|-----------------------------------------------------|---------------------------------------------------------------|--------------|-----------------------------------------------------------|
| **A1 – Hard-coded Binding**                         | Implementations referenced directly in code.                  | ❌ Rejected   | Inflexible; violates modifiability requirements.          |
| **A2 – YAML-based Startup Deferred Binding**        | Resolve implementations via YAML configuration on startup.    | ✅ **Chosen** | Balances flexibility, safety, and maintainability.        |
| **A3 – Runtime Rebinding**                          | Change bindings dynamically while running.                    | 🔜 Future    | Adds complexity; unnecessary for current project scope.   |
| **A4 – Centralized Config Service**                 | Manage configuration centrally (e.g., Consul, Etcd).          | 🟡 Future    | Improves scalability; requires additional infrastructure. |

---

## **Pending Issues**

- YAML configuration validation schema must be formalized to prevent startup errors.
- Health checks should be extended to validate connectivity and adapter compatibility.
- Centralized configuration management (A4) may be introduced in later iterations.

---

## **Conclusion**

The adopted **YAML-based startup-time configuration binding** provides a flexible yet predictable mechanism to reconfigure the system across environments.  
It improves **modifiability**, **maintainability**, and **portability** without introducing runtime complexity.  
Future enhancements may include **centralized configuration management** or **dynamic reconfiguration**, but the current design fully satisfies the **quality attribute scenario (QAS 10)** objectives for this iteration.
