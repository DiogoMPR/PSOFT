# Technical Memo: QAS 12 – External API Interoperability (Part A)

---

## **Issue**
The system previously depended solely on **API Ninjas** for event retrieval, creating tight coupling and limiting flexibility for future integrations.

---

## **Problem**
How to **decouple** the system from API Ninjas and enable **interoperability** with multiple event APIs while maintaining **modularity**, **maintainability**, and **runtime configurability**.

---

## **Summary of Solution**
Introduce an **Adapter–Factory–Mapper** architectural approach for event API interoperability:
- Each API (e.g., API Ninjas, Historical Events API) implements a common interface (`IEventsApiAdapter`).
- A **Factory** (`EventsApiFactory`) dynamically selects the appropriate adapter based on the configuration in `application.yml`.
- A **Mapper** (`IEventMapper`) converts provider-specific responses to a standardized internal `EventDTO`.
- A **Spring Configuration** class (`EventsApiConfig`) exposes the active adapter as a bean, enabling **Dependency Injection**.
- The **Service Layer** depends only on the abstraction (`IEventsApiAdapter`), ensuring no direct dependency on external APIs.

---

## **Factors**
- Different event APIs expose **varied endpoints**, **response formats**, and **authentication methods**.
- Future extensibility to new providers (e.g., Time Machine API, World History API).
- **Centralized configuration** in `application.yml` to control the active provider.
- **Mapper layer** ensures internal model consistency across different APIs.
---

## **Solution**

### **Use Adapter Pattern because:**
It encapsulates each API’s logic, providing a unified interface for retrieving events regardless of the provider.

### **Use Factory Pattern because:**
It enables **runtime selection** of the active provider based on configuration, ensuring the system is flexible and environment-independent.

### **Use Mapper Pattern because:**
It standardizes data transformation between external API formats and internal DTOs (`EventDTO`), preserving internal data integrity.

### **Use Spring Configuration because:**
It centralizes bean creation (`EventsApiConfig`), ensuring adapters are injected cleanly without manual wiring.

---

## **Motivation**
This approach:
- Ensures **low coupling** and **high cohesion**.
- Improves **maintainability** by isolating API-specific code.
- Enables **scalability** to integrate new event APIs with minimal impact.
- Aligns with **Clean Architecture** and **Dependency Inversion** principles.

---

## **Alternatives**
| Option                                             | Description                                      | Evaluation                                                   |
|----------------------------------------------------|--------------------------------------------------|--------------------------------------------------------------|
| Direct integration with API Ninjas                 | Keep current direct dependency                   | ❌ High coupling and poor maintainability                     |
| Composite adapter for all APIs                     | Merge all APIs under one adapter class           | ⚠️ Reduces modularity and flexibility                        |
| Independent adapters + factory + mapper (chosen)   | Modular, extendable, and easily configurable     | ✅ Clean, maintainable, and future-proof                      |


---

## **Pending Issues**
- Implementing **fallback mechanisms** when the primary API fails.
- Managing **rate limits** and **authentication tokens** per provider.
- Adding **logging and tracing** for adapter-level observability.

---

## **Conclusion**
Decoupling API Ninjas through the **Adapter–Factory–Mapper** architecture eliminates vendor lock-in and introduces **runtime flexibility**.  
This structure allows seamless integration of future event providers by simply implementing the `IEventsApiAdapter` interface and updating the configuration file.  
The system now adheres to **Clean Architecture** and supports sustainable growth through a well-defined, modular, and extensible design.