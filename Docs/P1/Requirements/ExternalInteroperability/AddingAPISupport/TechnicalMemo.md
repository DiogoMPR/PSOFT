# Technical Memo: QAS 12 – External API Interoperability (Part A)

---

## **Issue**
The system currently supports only a single external API (API Ninjas), which limits interoperability and increases the risk of dependency on a single provider.

---

## **Problem**
How to integrate **multiple external APIs** (Google Books and Open Library Search) to retrieve ISBN data while maintaining **low coupling**, **modifiability**, and **runtime flexibility**.

---

## **Summary of Solution**
Introduce an **Adapter–Factory architectural approach** for external API interoperability:
- Each API (Google Books, Open Library Search, API Ninjas) implements a common interface (`IIsbnApiAdapter`).
- A **Factory** (`IsbnApiFactory`) selects the correct adapter at runtime based on the configuration in `application.yml`.
- The **Service Layer** (`IsbnService`) depends only on the abstraction (`IIsbnApiAdapter`), allowing new APIs to be added without changing business logic.

---

## **Factors**
- Different APIs expose **distinct data formats**, **authentication requirements**, and **response structures**.
- The system must remain **scalable** to include future APIs (e.g., ISBNdb).
- **Configuration flexibility** is needed to adjust API preferences per environment (development, testing, production).
- The architecture must preserve **data consistency** and **compatibility** across all adapters.

---

## **Solution**

### **Use Adapter Pattern because:**
It isolates API-specific logic, allowing new integrations without affecting domain or service logic.

### **Use Factory Pattern because:**
It dynamically selects the adapter at runtime based on `.env` configuration, supporting different deployments or API preferences.

### **Defer Binding because:**
Adapters are instantiated at startup according to configuration values, avoiding compile-time dependencies.

---

## **Motivation**
This approach:
- Promotes **extensibility** by supporting additional APIs without major redesign.
- Enhances **maintainability** by localizing changes within adapters.
- Reduces **vendor lock-in** and dependency on API Ninjas.
- Enables **runtime flexibility** through `.env`-based selection.

---

## **Alternatives**
| Option                                            | Description                                      | Evaluation                                                 |
|---------------------------------------------------|--------------------------------------------------|------------------------------------------------------------|
| Direct integration in service layer               | Add API-specific logic directly in the service   | ❌ High coupling and poor scalability                       |
| Use a single composite adapter                    | Merge all APIs under one adapter class           | ⚠️ Reduces modularity and increases maintenance complexity |
| Implement independent adapters + factory (chosen) | Create one adapter per API and select at runtime | ✅ Clean, modular, and maintainable                         |

---

## **Pending Issues**
- Handling **API prioritization** when multiple APIs provide conflicting data.
- Managing **API authentication keys** securely across environments.
- Implementing **fallback strategies** when an API is unavailable.

---

## **Conclusion**
The integration of Google Books and Open Library Search using the **Adapter–Factory** approach significantly improves **interoperability** while maintaining **low coupling** and **scalability**.  
This architecture ensures that the system can easily incorporate additional APIs in the future—such as ISBNdb—without modifying core business or service logic.