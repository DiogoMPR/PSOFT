# QAS 12 – External API Interoperability

**Attribute-Driven Design (ADD) Full Documentation**

---

## 1. Overview

This document applies the **Attribute-Driven Design (ADD)** method to the **External API Interoperability** quality attribute scenario (QAS 17).  
Two distinct architectural problems are analyzed and addressed:

- **Part A:** Adding support for **Google Books** and **ISBNdb** APIs to increase interoperability.
- **Part B:** **Breaking dependency** on the **API Ninjas** integration to reduce coupling and improve modifiability.

Each subproblem is treated as a separate ADD iteration.

---

# **Part A – Adding Google Books and ISBNdb API Support**

---

## 2. Step 1 – Confirm There Is Sufficient Requirements Information

### 2.1 Objective
Allow the system to interoperate with new external APIs (Google Books, ISBNdb) without architectural redesign.

### 2.2 Problem Statement
Currently, only one API (API Ninjas) is supported. The goal is to make the architecture flexible enough to add additional APIs for book data retrieval.

### 2.3 Requirements (SMART)

| Requirement    | Description                                                           |
|----------------|-----------------------------------------------------------------------|
| **Specific**   | Integrate Google Books and ISBNdb APIs for book metadata retrieval.   |
| **Measurable** | Each API integration completed until the deadline of the Project 1.   |
| **Attainable** | Using adapters for each external API.                                 |
| **Relevant**   | Improves data accuracy, reduces dependency on a single source.        |
| **Time-bound** | Implemented by the end of the next sprint.                            |

### 2.4 Variation Points
- External API endpoints.
- Authentication keys.
- Response formats and data structures.

### 2.5 Evolution Points
- Support for additional book APIs (e.g., OpenLibrary).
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
External API Access Layer — the component responsible for communicating with external services.

### 4.2 Rationale
All external integrations occur here; isolating it allows adding APIs without changing domain or service logic.

### 4.3 Expected Outcome
- New adapters for Google Books and ISBNdb.
- Factory to select API implementation.
- Clean, extensible interface supporting multiple providers.

## 5. Step 4 – Choose Design Concepts That Satisfy the Requirements

### 5.1 Applied Tactics

| Attribute        | Tactic                | Description                             |
|------------------|-----------------------|-----------------------------------------|
| Interoperability | Adapter Pattern       | Encapsulate differences between APIs.   |
| Extensibility    | Factory Pattern       | Instantiate adapters dynamically.       |
| Maintainability  | Interface Abstraction | Define common interface `IExternalAPI`. |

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

| Component            | Responsibility                                |
|----------------------|-----------------------------------------------|
| `IExternalAPI`       | Common interface for all API integrations.    |
| `GoogleBooksAdapter` | Retrieves data from Google Books.             |
| `ISBNdbAdapter`      | Retrieves data from ISBNdb.                   |
| `ExternalAPIFactory` | Selects and instantiates the correct adapter. |
| `ExternalAPIService` | Consumes the interface and normalizes data.   |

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

| Concern             | Benefit              | Cost                               |
|---------------------|----------------------|------------------------------------|
| Adapter Abstraction | Easy to add new APIs | Need to maintain multiple adapters |
| Factory Selection   | Runtime flexibility  | Slight overhead in configuration   |

**Result:** System can consume new APIs with no service changes.

---

## 8. Step 7 – Iteration Closure

**Outcome:**
- Google Books and ISBNdb integrations added as independent adapters.
- API selection handled via `.env`.
- Interoperability achieved with minimal changes.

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
