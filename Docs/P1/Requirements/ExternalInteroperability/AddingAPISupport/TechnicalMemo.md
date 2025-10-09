# Technical Memo: QAS 12 – External API Interoperability (Part A)

---

## **Issue**
The system currently supports only a single external API (API Ninjas), which limits interoperability and increases the risk of dependency on a single provider.

---

## **Problem**
How to integrate **multiple external APIs** (Google Books and ISBNdb) to retrieve book data while maintaining **low coupling**, **modifiability**, and **runtime flexibility**.

---

## **Summary of Solution**
Introduce an **Adapter–Factory design architecture** for external APIs:
- Each API (Google Books, ISBNdb, API Ninjas) implements a common interface (`IExternalAPI`).
- A **Factory** selects the correct adapter at runtime using `.env` configuration.
- The **Service Layer** depends only on the abstraction (`IExternalAPI`), enabling new APIs to be added without code changes.

---

## **Factors**
- Different APIs expose **distinct data formats**, **authentication schemes**, and **response structures**.
- **Future expansion** may require integrating other APIs (e.g., OpenLibrary).
- **Environment-specific configuration** (e.g., development, testing, production) requires flexibility.
- System must maintain **compatibility** and **data consistency** across different providers.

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
The introduction of Google Books and ISBNdb through the **Adapter–Factory** approach successfully increases **interoperability** while maintaining **low coupling**.  
This architecture prepares the system for future integrations and decouples it from API Ninjas, ensuring long-term scalability and flexibility.
