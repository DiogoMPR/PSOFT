# Technical Memo: QAS 8 – External API Interoperability (Part A)

---

## **Issue**

The current architecture only supports a single external API (API Ninjas) to retrieve book metadata. This creates a dependency risk and reduces data accuracy by not allowing fallback or enriched metadata from additional sources.


---

## **Problem**

The system is not designed to easily integrate new external APIs. Adding each new provider requires direct modifications in the service layer, causing:
- Tight coupling between internal services and external APIs
- Increased maintenance complexity
- Reduced scalability for future growth

---

## **Summary of Solution**

Introduce an abstraction layer using the **Adapter Pattern** and the **Factory Pattern**:
- A new interface `IIsbnApiAdapter` defines a standard contract for any external provider.
- Implement provider-specific adapters (Google Books, Open Library Search).
- A new `IsbnApiFactory` dynamically selects the active provider via configuration.

This approach enables interoperability, extensibility, and low-impact changes when adding new APIs later.


---

## **Factors**

- Different API response formats require transformation.
- Authentication credentials vary per provider.
- Performance and availability differ by API.
- Future evolution must remain simple and low-risk.

---

## **Solution**

Refactor the external API integration into an isolated adapter-based service layer:

| Component                  | Purpose                                                  |
|----------------------------|----------------------------------------------------------|
| `IIsbnApiAdapter`          | Defines the contract for requesting ISBN metadata        |
| `GoogleBooksAdapter`       | Retrieves book data from Google Books API                |
| `OpenLibrarySearchAdapter` | Communicates with OpenLibrarySearch API                  |
| `IsbnApiFactory`           | Creates the correct adapter based on configuration       |
| `IsbnService`              | Uses the abstraction without provider-specific knowledge |

Result: The service and controller remain unchanged when new APIs are added.

---

## **Motivation**

| Quality Attribute   | Improvement                                            |
|---------------------|--------------------------------------------------------|
| Interoperability    | Multiple API providers supported seamlessly            |
| Maintainability     | Minimal impact when adding or replacing providers      |
| Scalability         | Future integrations require only creating new adapters |
| Availability        | Fallback providers ensure data can still be retrieved  |

---

## **Alternatives**

| Option                                   | Description                                                    | Outcome                             |
|------------------------------------------|----------------------------------------------------------------|-------------------------------------|
| 1. Direct integration into service layer | Add API logic directly in services                             | ❌ High coupling, poor extensibility |
| 2. Adapter + Factory Architecture        | Create standard interfaces and configurable provider selection | ✅ Clean, scalable, maintainable     |

---

## **Pending Issues**

- Error handling standardization across providers.
- Data normalization for missing metadata across APIs.
- Configuration of provider priority for fallback logic (future upgrade).
- Automated integration testing for each provider.

---

## **Conclusion**
By implementing a layered architecture using adapters and a factory, the system now supports adding external APIs such as Google Books and ISBNdb with no architectural redesign. This achieves QAS 8 goals by maximizing flexibility, maintainability, and interoperability — ensuring future expansions can happen quickly and safely.

