# QAS 12 – External API Interoperability

**Attribute-Driven Design (ADD) Full Documentation**

---

## 1. Overview

This document applies the **Attribute-Driven Design (ADD)** method to the **External API Interoperability** quality attribute scenario (QAS 17).  
Two distinct architectural problems are analyzed and addressed:

- **Part A:** Adding support for **Google Books** and **Open Library Search** APIs to increase interoperability.
- **Part B:** **Breaking dependency** on the **API Ninjas** integration to reduce coupling and improve modifiability.

Each sub-problem is treated as a separate ADD iteration.

---

# **Part A – Adding Google Books and ISBNdb API Support**

---

## 2. Step 1 – Confirm There Is Sufficient Requirements Information

### 2.1 Objective
Allow the system to interoperate with new external APIs (Google Books, Open Library Search) without architectural redesign.

### 2.2 Problem Statement
Currently, only one API (API Ninjas) is supported. The goal is to make the architecture flexible enough to add additional APIs for book data retrieval.

### 2.3 Requirements (SMART)

| Requirement    | Description                                                                      |
|----------------|----------------------------------------------------------------------------------|
| **Specific**   | Integrate Google Books and Open Library Search APIs for book metadata retrieval. |
| **Measurable** | Each API integration completed until the deadline of the Project 1.              |
| **Attainable** | Using adapters for each external API.                                            |
| **Relevant**   | Improves data accuracy, reduces dependency on a single source.                   |
| **Time-bound** | Implemented by the end of the next sprint.                                       |

### 2.4 Variation Points
- External API endpoints.
- Authentication keys.
- Response formats and data structures.

### 2.5 Evolution Points
- Support for additional book APIs (e.g., ISBNdb).
- Configurable source priority via environment variables.

---

## 3. Step 2 – Establish Goals and Select Inputs for Iteration

### 3.1 Iteration Goal
Add new APIs while maintaining compatibility with the existing architecture.

### 3.2 Drivers

| Type                  | Description                               |
|-----------------------|-------------------------------------------|
| **Functional**        | Retrieve book data from multiple sources. |
| **Quality Attribute** | Interoperability.                         |
| **Constraint**        | Minimal impact on service layer.          |

---

## 4. Step 3 – Choose Element(s) of the System to Decompose

### 4.1 Selected Element
**External ISBN Service Layer** — the layer that mediates communication between the internal book management domain and external ISBN providers.

### 4.2 Rationale
All external integrations (e.g., Google Books, Open Library Search) are encapsulated in this layer.  
Decomposing it allows adding or replacing APIs without modifying the service or controller logic.

### 4.3 Expected Outcome
- Define a single abstraction `IIsbnApiAdapter`.
- Implement one adapter per provider (e.g., `GoogleBooksAdapter`, `OpenLibrarySearchAdapter`).
- Provide a `IsbnApiFactory` for dynamic selection via configuration.

## 5. Step 4 – Choose Design Concepts That Satisfy the Requirements

### 5.1 Applied Tactics

| Attribute        | Tactic                | Description                                              |
|------------------|-----------------------|----------------------------------------------------------|
| Interoperability | Adapter Pattern       | Encapsulate provider-specific logic behind an interface. |
| Extensibility    | Factory Pattern       | Select API implementation based on configuration value.  |
| Maintainability  | Service Delegation    | Keep service logic independent from external providers.  |

### 5.2 Reference Architectures and Patterns
- **Adapter Pattern:** For integrating APIs with different interfaces.
- **Factory Pattern:** For selecting API at runtime based on `.env` configuration.

### 5.3 Architectural Design Alternatives and Rationale
- **Option 1:** Direct integration in service layer → ❌ Rejected (tight coupling).
- **Option 2:** Shared interface + adapter per API → ✅ Chosen (clean, scalable).

### 5.4 Decision Rationale
Adapters allow uniform handling of all APIs while minimizing code duplication.

---

## 6. Step 5 – Instantiate Architectural Elements, Allocate Responsibilities, and Define Interfaces

### 6.1 Main Components

| Component                  | Responsibility                                                          |
|----------------------------|-------------------------------------------------------------------------|
| `IIsbnApiAdapter`          | Defines the contract for all ISBN API integrations.                     |
| `GoogleBooksAdapter`       | Connects to Google Books API and retrieves ISBN by title.               |
| `OpenLibrarySearchAdapter` | Connects to Open Library Search API.                                    |
| `IsbnApiFactory`           | Reads configuration and instantiates the active adapter implementation. |
| `IsbnService`              | Consumes the adapter to fetch ISBN data.                                |

### 6.2 Class Diagram

![ClassDiagram.png](ClassDiagram.png)

his diagram shows:
- A single **interface** (`IIsbnApiAdapter`) defining the contract for all ISBN API integrations.
- **Two adapters** implementing it — one active (`GoogleBooksAdapter`) and one planned (`OpenLibrarySearchAdapter`).
- A **factory** (`IsbnApiFactory`) responsible for selecting and instantiating the correct adapter at runtime based on the configuration in `application.yml`.
- A **service** (`IsbnService`) that depends only on the abstraction and remains independent of provider-specific logic.
- A **mapper** (`IsbnMapper`) that converts raw ISBN data into standardized **DTOs** (`IsbnDTO`) shared across all adapters.

---

## 7. Step 6 – Evaluate and Refine the Architecture

| Concern                   | Benefit                                     | Cost                                    |
|---------------------------|---------------------------------------------|-----------------------------------------|
| Adapter Abstraction       | Easy to add or switch API providers         | Need to maintain multiple adapters      |
| Factory Configuration     | Runtime flexibility and environment control | Slight configuration complexity         |
| Service Isolation         | No refactor needed when adding new APIs     | Requires careful testing of adapters    |

**Result:**  
The system can now integrate multiple ISBN providers without altering the `IsbnService` or controller.

---

## 8. Step 7 – Iteration Closure

**Outcome:**
- Google Books integration implemented as `GoogleBooksAdapter`.
- API selection handled dynamically through `IsbnApiFactory` and `application.yml`.
- The architecture supports future additions like `OpenLibrarySearchAdapter` with no service refactoring.

---

# **Part B – Breaking Dependency on API Ninjas**

---

## 2. Step 1 – Confirm There Is Sufficient Requirements Information

### 2.1 Objective
Remove tight coupling between the application and API Ninjas.

### 2.2 Problem Statement
Currently, the system’s service layer depends directly on API Ninjas.  
Any API change requires service refactoring, violating modularity and maintainability.

### 2.3 Requirements (SMART)

| Requirement    | Description                                 |
|----------------|---------------------------------------------|
| **Specific**   | Abstract API Ninjas behind an interface.    |
| **Measurable** | Removal of direct dependencies in ≤ 1 week. |
| **Attainable** | Through adapter and factory patterns.       |
| **Relevant**   | Reduces vendor lock-in.                     |
| **Time-bound** | Completed within current sprint.            |

### 2.4 Variation Points
- Possible replacement of API Ninjas with other APIs.

### 2.5 Evolution Points
- Allow fallback or composite configuration between APIs.

---

## 3. Step 2 – Establish Goals and Select Inputs for Iteration

### 3.1 Iteration Goal
Decouple API Ninjas by encapsulating its logic behind a unified abstraction.

### 3.2 Drivers

| Type                  | Description                          |
|-----------------------|--------------------------------------|
| **Functional**        | Fetch book data through abstraction. |
| **Quality Attribute** | Modifiability and maintainability.   |
| **Constraint**        | Preserve current functionality.      |

---

## 4. Step 3 – Choose Element(s) of the System to Decompose

### 4.1 Selected Element
API Integration Class (currently tied to API Ninjas).

### 4.2 Rationale
All API calls are concentrated in this component, making it the primary coupling point.  
Decomposing it allows clean separation and future extensibility.

### 4.3 Expected Outcome
- Introduce `IExternalAPI` as abstraction.
- Implement `APINinjasAdapter` conforming to it.
- Service layer depends only on the interface.

---

## 5. Step 4 – Choose Design Concepts That Satisfy the Requirements

### 5.1 Applied Tactics

| Attribute       | Tactic               | Description                           |
|-----------------|----------------------|---------------------------------------|
| Modifiability   | Adapter Pattern      | Wrap API Ninjas logic.                |
| Maintainability | Dependency Inversion | Use interface instead of direct call. |
| Extensibility   | Factory Pattern      | Dynamically select provider.          |

### 5.2 Reference Architectures and Patterns
- **Clean Architecture** for dependency inversion.
- **Adapter + Factory Patterns** for runtime binding.

### 5.3 Architectural Design Alternatives and Rationale
- **Option 1:** Keep API Ninjas integrated directly → ❌ Rejected.
- **Option 2:** Wrap API Ninjas in adapter → ✅ Chosen.

### 5.4 Decision Rationale
Encapsulating API Ninjas enables safe replacement or coexistence with others later.

---

## 6. Step 5 – Instantiate Architectural Elements, Allocate Responsibilities, and Define Interfaces

### 6.1 Main Components

| Component            | Responsibility                 |
|----------------------|--------------------------------|
| `IBookExternalAPI`   | Unified contract.              |
| `APINinjasAdapter`   | Encapsulates API Ninjas logic. |
| `ExternalAPIFactory` | Chooses the active adapter.    |
| `ExternalAPIService` | Consumes the abstraction.      |

### 6.2 Class Diagram

![ClassDiagram.png](ClassDiagram.png)

This diagram shows:
- A single **interface** (`IExternalAPI`) defining the integration contract.
- **Three adapters** implementing it (`GoogleBooksAdapter`, `ISBNdbAdapter`, `APINinjasAdapter`).
- A **factory** responsible for selecting the appropriate adapter at runtime using `.env`.
- A **service** depending only on the abstraction.
- A simple **DTO** data model shared across all adapters.

---

## 7. Step 6 – Evaluate and Refine the Architecture

| Concern             | Benefit                    | Cost                            |
|---------------------|----------------------------|---------------------------------|
| Adapter Layer       | Easy to replace API Ninjas | Requires one-time refactor      |
| Factory Abstraction | Runtime configurability    | Slight configuration complexity |

**Result:**  
API Ninjas is now **pluggable**, and the system can function even if it’s disabled or replaced.

---

## 8. Step 7 – Iteration Closure

**Outcome:**
- Dependency on API Ninjas removed.
- System uses an abstracted interface for all APIs.
- Prepares foundation for future API additions.
