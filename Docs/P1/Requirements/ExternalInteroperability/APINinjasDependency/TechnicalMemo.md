# Technical Memo: QAS 17 – Breaking Dependency on API Ninjas (Part B)

---

## **Issue**
The system is tightly coupled to the **API Ninjas** service, which hinders flexibility and maintainability. Any change in the API or its availability requires refactoring of the service layer.

---

## **Problem**
How to **remove the direct dependency** on API Ninjas while maintaining existing functionality and allowing other APIs to be easily integrated.

---

## **Summary of Solution**
Introduce a **unified abstraction layer** (`IExternalAPI`) to decouple the service layer from API Ninjas.  
Implement API Ninjas as a specific adapter (`APINinjasAdapter`) conforming to this interface.  
At runtime, the system selects which API adapter to use through the **Factory Pattern** and `.env` configuration.

---

## **Factors**
- API Ninjas’ implementation is currently **hardcoded** in the service layer.
- The **API format and authentication model** differ from other providers.
- The architecture must remain **backward-compatible** with the existing system.
- Other APIs (e.g., Google Books, ISBNdb) may become **primary data sources** in the future.
- Environment configuration should allow **dynamic switching** of providers.

---

## **Solution**

### **Use Interface Abstraction because:**
It allows the service layer to depend only on `IExternalAPI`, removing direct coupling with API Ninjas.

### **Use Adapter Pattern because:**
It encapsulates API Ninjas’ specific logic behind a standardized interface, isolating future changes.

### **Use Factory Pattern because:**
It enables runtime selection of the API adapter, allowing API Ninjas to be replaced or disabled via `.env` configuration.

---

## **Motivation**
This architectural refactor aligns with **Clean Architecture principles**, ensuring:
- **High modifiability**: new APIs can replace API Ninjas without impacting business logic.
- **Increased testability**: mock adapters can replace API Ninjas for testing.
- **Improved resilience**: system can fall back to another provider if API Ninjas fails.
- **Simplified maintenance**: reduces future effort when external APIs evolve.

---

## **Alternatives**

| Option                                    | Description                                                      | Evaluation                        |
|-------------------------------------------|------------------------------------------------------------------|-----------------------------------|
| Keep direct integration                   | Continue using API Ninjas in the service layer                   | ❌ High coupling, poor flexibility |
| Use conditional logic in service          | Add if-else branches for each API                                | ⚠️ Complex, not scalable          |
| Abstract via interface + adapter (chosen) | Encapsulate API Ninjas in an adapter implementing `IExternalAPI` | ✅ Clean, extensible, modular      |

---

## **Pending Issues**
- **Error handling** for API Ninjas failures needs centralization.
- **API response normalization** between multiple providers still requires refinement.
- **Key management** for API Ninjas and other providers should use secure storage (e.g., `.env` or vault system).

---

## **Conclusion**
By introducing an **abstraction layer** and adopting the **Adapter–Factory pattern**, the system successfully removes its dependency on API Ninjas.  
This change significantly improves **modifiability**, **maintainability**, and **future scalability**, allowing new APIs to be added seamlessly without altering the core service layer.