# Technical Memo : QAS 5 – Testability

**Attribute-Driven Design (ADD) Full Documentation**

---

## 1. Overview

This document presents the **application of the Attribute-Driven Design (ADD) method** for the **Testability** quality attribute scenario (QAS 8).

The goal is to design an architecture that supports **automated, layered testing** across unit, integration, mutation, and functional levels, ensuring **high coverage**, fast feedback, and traceable test evidence for evaluation and quality assurance.

## 2. Step 1 – Confirm There Is Sufficient Requirements Information

### 2.1 Objective
Ensure the system architecture supports **comprehensive and automated testing** through modular design, deterministic behavior, and appropriate test boundaries at class, domain, and system levels.

### 2.2 Problem Statement
Current tests are limited to manual or low-level validation, offering *limited automation and coverage*. This restricts continuous integration and weakens evidence-based quality assurance. Improving testability requires clear separations between layers, well-defined interfaces, and isolation of dependencies.

### 2.3 Requirements (SMART)

| Requirement    | Description                                                                                         |
|----------------|-----------------------------------------------------------------------------------------------------|
| **Specific**   | Support multiple test approaches: opaque-box, transparent-box, and mutation tests.                  |
| **Measurable** | ≥ 80% code coverage; mutation score ≥ 80%; total test execution time within acceptable time limits. |
| **Attainable** | Achievable via layered testing and modular architecture.                                            |
| **Relevant**   | Supports CI/CD and provides evidence for quality assurance.                                         |
| **Time-bound** | Must be integrated before the final testing milestone.                                              |

### 2.4 Variation Points
- **Test scope:** class, domain, controller+service+repository/gateways, system
- **Testing type:** functional opaque-box, transparent-box, integration, mutation
- **Testing environment:** local, CI/CD pipeline

### 2.5 Evolution Points
- Integrate automated performance and stress testing
- Integrate static analysis and code coverage dashboards

---

## 3. Step 2 – Establish Goals and Select Inputs for Iteration

### 3.1 Iteration Goal
Design for **high testability** by ensuring all layers can be tested independently and in combination, with clear dependency isolation and repeatable test environments that yield reliable and fast results.

### 3.2 Drivers

| Type                  | Description                                                                |
|-----------------------|----------------------------------------------------------------------------|
| **Functional**        | Tests must validate functionality at all architectural levels.             |
| **Quality Attribute** | Automated testability, reproducibility, and independence from environment. |
| **Constraint**        | Tests must execute in CI/CD pipelines within 15 minutes.                   |
| **Business**          | Tests provide primary evidence for evaluation and reliability assurance.   |

## 4. Step 3 – Choose Element(s) of the System to Decompose

### 4.1 Selected Element
The **Testing Framework Integration Layer**, which connects domain logic, services, repositories, and controllers to the automated testing pipeline.

### 4.2 Rationale
A structured separation of concerns (domain, infrastructure, presentation) allows isolated unit testing and controlled integration testing. This enables testing each component’s correctness and behavior in isolation or combination while maintaining reproducibility.

### 4.3 Expected Outcome
- Modular structure enabling layered testing
- Automated test execution across CI/CD
- Reliable evidence of functional and non-functional correctness

## 5. Step 4 – Choose Design Concepts That Satisfy the Requirements

### 5.1 Applied Tactics

| Quality Attribute  | Tactic                 | Description                                             | Implementation Example                                |
|--------------------|------------------------|---------------------------------------------------------|-------------------------------------------------------|
| **Testability**    | Separation of Concerns | Isolate components to allow independent testing         | Controllers, Services, Repositories, Domain separated |
| **Testability**    | Dependency Injection   | Allow substitution of mocks/fakes during testing        | Inject mock repositories in services                  |
| **Testability**    | Determinism            | Avoid nondeterministic behavior for repeatable tests    | Use seeded random generators or mock clocks           |
| **Testability**    | Layered Testing        | Define tests at different scopes and layers             | Unit → Integration → System                           |
| **Testability**    | Automated Execution    | Integrate testing with CI/CD pipeline                   | Jenkins with automated reports                        |
| **Testability**    | Mutation Testing       | Assess test quality by introducing small code mutations | PIT                                                   |

### 5.2 Reference Architectures and Patterns
- **Hexagonal / Clean Architecture** – ensures test boundaries between domain and infrastructure.
- **Inversion of Control (IoC)** – simplifies substitution of test doubles.
- **Builder / Factory patterns** – facilitate object creation in test setups.
- **Repository pattern** – provides abstraction for persistence layer testing.
- **Mocking frameworks** – e.g., Mockito, Moq, NSubstitute for dependency substitution.

### 5.3 Testing Levels and SUT Definitions

| Test Level                     | SUT (System Under Test)                               | Description                                                                      |
|--------------------------------|-------------------------------------------------------|----------------------------------------------------------------------------------|
| **Unit Test**                  | Individual modules                                    | Validates isolated module behavior (functional opaque-box / mutation tests).     |
| **Domain Test**                | Domain layer (aggregates, entities)                   | Transparent-box testing to verify domain logic correctness.                      |
| **Service Test (Integration)** | Controller + Service + {Domain, Repository, Gateways} | Integration testing of application services and data flows.                      |
| **System Test**                | Entire application                                    | Opaque-box testing verifying end-to-end behavior.                                |
| **Mutation Test**              | Classes                                               | Validates test effectiveness by assessing if intentional mutations are detected. |

---

## 6. Step 5 – Instantiate Architectural Elements, Allocate Responsibilities, and Define Interfaces

### 6.1 Communication Between Interfaces and Implementation
Interfaces define contracts between components (e.g., repository interfaces, service interfaces).  
Implementations use **Dependency Injection (DI)** to bind actual or mocked instances, allowing interchangeable use during testing:
- `IRepository` ↔ `RepositoryImpl` or `MockRepository`
- `IService` ↔ `ServiceImpl` or `FakeService`
- `IGateway` ↔ `ExternalApiGatewayImpl` or `StubGateway`

This structure ensures that tests can:
- Substitute dependencies without refactoring production code.
- Isolate behaviors for each test level.
- Execute in-memory tests without real infrastructure dependencies.

---

## 7. Step 6 – Define Allocation of Responsibilities and Design Decisions

### 7.1 Key Design Decisions
- Testing integrated in CI/CD pipeline (Jenkins).
- Repository and service interfaces are abstracted for mock injection.
- Mutation testing used as a quality metric.
- Layered architecture ensures test scope separation.

---

## 8. Step 7 – Iteration Closure and Refinement

This iteration of ADD successfully strengthened the system’s **testability** by defining structured testing strategies across multiple levels—unit, integration, and mutation testing.  
The architecture now supports both **opaque-box** and **transparent-box** testing approaches, ensuring comprehensive validation of domain logic, controller-service interactions, and system-level behavior.

Future iterations may enhance test automation pipelines with **parallel test execution**, **coverage-based prioritization**, and **continuous mutation testing** to further improve reliability, efficiency, and maintainability of the testing process.
