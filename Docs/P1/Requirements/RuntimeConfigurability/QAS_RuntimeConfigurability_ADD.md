# QAS 10 – Runtime Configurability

**Attribute-Driven Design (ADD) Full Documentation**

---

## 1. Overview

This document presents the **application of the Attribute-Driven Design (ADD) method** for the **Runtime Configurability** quality attribute scenario (QAS 7).

The goal is to ensure that the system supports **reconfiguration of key components (persistence, Id generation, external APIs)** between executions — without requiring code changes or recompilation — by reading configuration definitions upon startup.

---

## 2. Step 1 – Confirm There Is Sufficient Requirements Informataaion

Before initiating the design, requirements and constraints must be verified to ensure alignment with operational goals.

### 2.1 Objective
Guarantee that the system can **adapt to new configurations** (e.g., switching database providers, Id generators, or external ISBN APIs) **after a restart**, based on configuration files or environment variables.

### 2.2 Problem Statement
The current architecture relies on **statically defined configurations**, meaning that any change in the persistence mechanism, ID generator, or external service requires a **code modification or redeployment**.  
This limits flexibility across different environments and hinders maintainability.

### 2.3 Requirements (SMART)

| Requirement    | Description                                                               |
|----------------|---------------------------------------------------------------------------|
| **Specific**   | Support configuration changes for DBMS, Id Generator, and ISBN providers. |
| **Measurable** | Configuration applied automatically at startup; no code modifications.    |
| **Attainable** | Achievable through deferred binding and configuration abstraction.        |
| **Relevant**   | Improves maintainability and environment adaptability.                    |
| **Time-bound** | Must be functional before production deployment.                          |

### 2.4 Variation Points
- **Persistence Layer**: Redis + MySQL | Redis + MongoDB
- **Id Generation Strategy**: Base65 | Timestamp + Hexadecimal
- **ISBN Retrieval**: Google Books API | ISBNdb

### 2.5 Evolution Points
- Add new persistence adapters or API providers through configuration.
- Extend ID generation strategies via plug-in registration.

---

## 3. Step 2 – Establish Goals and Select Inputs for Iteration

This ADD iteration focuses on the **configuration flexibility** and **startup-time adaptation** of core system components.

### 3.1 Iteration Goal
Design the system to **load and bind configurable components at startup** without altering source code, ensuring maintainability and portability.

### 3.2 Drivers

| Type                   | Description                                                            |
|------------------------|------------------------------------------------------------------------|
| **Functional**         | Components must be configurable through external sources.              |
| **Quality Attribute**  | Support late binding at startup (no recompilation).                    |
| **Constraint**         | Configuration loaded before runtime; system restarts to apply changes. |
| **Business**           | Enables reuse of the same codebase across clients and environments.    |

---

## 4. Step 3 – Choose Element(s) of the System to Decompose

### 4.1 Selected Element
The **Configuration Module**, responsible for defining and binding component implementations during startup.

### 4.2 Rationale
Currently, system dependencies (e.g., persistence, Id service, API clients) are hardcoded within the application context.  
To enhance portability and maintainability, these dependencies must be **injected based on configuration values**, enabling **different behaviors** across deployments **without altering code**.

### 4.3 Expected Outcome
- The same executable supports different configurations.
- Configuration files (e.g., YAML, JSON, or `.env`) define which implementations to load.
- Developers and operators can update configurations safely between executions.

---

## 5. Step 4 – Choose Design Concepts That Satisfy the Requirements

### 5.1 Applied Tactics

| Quality Attribute   | Tactic                       | Description                                                                     | Implementation Example                                          |
|---------------------|------------------------------|---------------------------------------------------------------------------------|-----------------------------------------------------------------|
| **Modifiability**   | **Defer Binding**            | Resolve implementations at startup via configuration.                           | Dependency injection container (runtime binding)                |
| **Modifiability**   | **Abstract Common Service**  | Expose uniform interfaces for variable components.                              | `IPersistenceAdapter`, `IIdGenerationStrategy`, `IIsbnProvider` |
| **Portability**     | **External Configuration**   | Use environment files or centralized config repository.                         | `appsettings.json`, `.env`, `config.yaml`                       |
| **Testability**     | **Component Injection**      | Enable test setups with different configurations.                               | Mock strategies loaded via config overrides                     |
| **Flexibility**     | **Polymorphism**             | Swap concrete implementations dynamically at startup.                           | Strategy / Factory pattern                                      |

### 5.2 Reference Architectures and Patterns
- **Domain-Driven Design (DDD)** – maintain business logic independent of infrastructure (DB / APIs).
- **Clean Architecture / Hexagonal Architecture** – separate domain logic from external implementations through ports and adapters.
- **Dependency Injection (DI)** – resolve concrete implementations from interfaces at startup (deferred binding).
- **Abstract Factory / Factory Method** – create families of adapters (persistence, Id generator, ISBN provider) based on configuration.
- **Adapter Pattern** – provide uniform interfaces for different DBMS or external APIs (e.g., `IPersistenceAdapter`, `IIsbnProvider`).
- **Plugin / Service Provider Interface (SPI)** – allow new adapters or strategies to be registered as modules via configuration.
- **Externalized Configuration** – use configuration files (YAML/JSON/.env) or a configuration repository (e.g., Consul/Etcd) to define which components are bound at startup.
- **Validation & Startup Health Check** – verify configuration consistency and component readiness before the system is marked operational.

### 5.3 Architectural Design Alternatives and Rationale

| Alternative                                            | Description                                                                              | Advantages                                                                                                  | Disadvantages                                                                                         | Decision                |
|--------------------------------------------------------|------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------|-------------------------|
| **A1 – Hard-coded / Compile-time binding (current)**   | Concrete implementations are referenced directly in code.                                | Simple; no configuration parsing required.                                                                  | Requires code changes and redeployment for any switch; low flexibility.                               | ❌ Rejected              |
| **A2 – Startup-time Deferred Binding (Config-driven)** | Use DI + AbstractFactory + configuration files to select implementations during startup. | Enables switching DB/Id/ISBN providers by editing configuration and restarting; maintains single code base. | Adds minor startup complexity; requires configuration validation.                                     | ✅ **Chosen**            |
| **A3 – Runtime Hot-Swap (Dynamic Rebinding)**          | Detect and apply configuration changes while running, without restart.                   | Maximum flexibility, zero downtime.                                                                         | High complexity; concurrency and state consistency issues; not required by professor.                 | 🔜 Future consideration |
| **A4 – External Config Service + Controlled Restart**  | Store configuration centrally (e.g., Consul/Etcd) and orchestrate rolling restarts.      | Centralized control, auditability, coordinated reconfiguration; preserves startup-binding semantics.        | Requires extra infrastructure (config store, orchestrator); rollout time depends on restart sequence. | 🟡 Viable future option |

### 5.3.1 Configuration Format Alternatives

The system must support **configuration-driven binding** to determine which implementations of persistence adapters, Id generation strategies, and external ISBN providers are loaded when the system starts.  
To achieve this, several configuration file formats were evaluated for their suitability in managing **deferred binding** and **reconfigurability** across different environments.

#### Comparison of Configuration Formats

| Format     | Description                                                                                             | Advantages                                                                                                                                                                                                                 | Disadvantages                                                                                                                                                                                | Typical Use                                                                          |
|------------|---------------------------------------------------------------------------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------|
| **YAML**   | Human-readable hierarchical configuration format often used by frameworks like Spring Boot or Docker.   | - Highly readable and intuitive.<br>- Supports **nested and structured data** (ideal for defining complex settings like strategy classes or multiple persistence options).<br>- Widely supported in **Java ecosystems**.   | - Sensitive to indentation errors.<br>- Slightly slower to parse than flat formats like `.env`.                                                                                              | **Primary application-level configuration** for structured and hierarchical data.    |
| **JSON**   | Lightweight and structured data-interchange format.                                                     | - **Standardized and widely interoperable**.<br>- Easy to serialize/deserialize.<br>- Suitable for machine-to-machine communication.                                                                                       | - Lacks support for comments.<br>- Less readable for human editing.<br>- Not ideal for deeply nested configuration structures.                                                               | Data exchange between systems or APIs.                                               |
| **`.env`** | Simple key-value configuration file commonly used to define environment variables.                      | - Easy to create and modify.<br>- **Natively supported** in deployment environments (e.g., Docker, Jenkins, Unix shells).<br>- Excellent for **environment-specific variables**.                                           | - Limited to **flat structures** (no nesting).<br>- Not suitable for complex mappings like multiple strategy definitions.<br>- Requires combination with other formats for full flexibility. | Complementary configuration for **environment-specific values** (ports, URLs, etc).  |

---

#### Recommended Approach

The **YAML format** is chosen as the **primary configuration mechanism** for the application.  
It provides a **clean, structured, and readable** way to define hierarchical configurations, such as ID generation strategies, persistence mechanisms, or feature toggles.

YAML’s flexibility and native Spring Boot support make it ideal for managing complex configurations.

### 5.4 Decision Rationale

The team selected **A2 – Startup-time Deferred Binding (Config-driven)** because:

- **Compliance with requirements** – configuration changes are applied only after system restart, as clarified by the professor.
- **Balanced flexibility and simplicity** – allows switching databases, Id generation methods, or ISBN retrieval systems by editing a configuration file and restarting, without modifying code.
- **Architectural alignment** – preserves Clean Architecture and DDD principles by keeping the domain isolated from infrastructural concerns.
- **Predictability and testability** – configurations are validated at startup (health checks) before exposing the system, avoiding runtime failures.
- **Future extensibility** – the chosen approach can evolve into **A4** (centralized configuration management) or **A3** (true runtime rebinding) as operational maturity increases.

**Operational Recommendations**
- Implement a **StartupBinder** component responsible for:
    1. Loading configuration from file or environment variables.
    2. Validating mappings.
    3. Instantiating adapters using DI/AbstractFactory.
    4. Running health checks before marking the service as “ready.”
- Define clear **restart procedures** for database-related changes to ensure consistency and controlled downtime.
- Include **startup smoke tests** to confirm that the new configuration has been successfully applied.

---

## 6. Step 5 – Instantiate Architectural Elements, Allocate Responsibilities, and Define Interfaces

### 6.1 Main Components

| Component                       | Responsibility                                       | Interface / Methods                |
|---------------------------------|------------------------------------------------------|------------------------------------|
| **ConfigManager**               | Loads configuration from files/environment.          | `loadConfig()`, `get(key)`         |
| **StartupBinder**               | Instantiates components based on configuration keys. | `bindComponent(interface, impl)`   |
| **IPersistenceAdapter**         | Abstraction of persistence layer (SQL / NoSQL).      | `connect()`, `query()`             |
| **IIdGenerationStrategy**       | Abstraction of Id generation strategies.             | `generate()`                       |
| **IIsbnProvider**               | Abstraction of external ISBN retrieval providers.    | `getIsbnByTitle()`                 |


### 6.2 Interaction Flow

![InterationDiagram.png](InterationDiagram.png)

---

## 7. Step 6 – Evaluate and Refine the Architecture

### 7.1 Trade-Off Analysis

| Concern                                   | Benefit                                               | Cost                                                      |
|-------------------------------------------|-------------------------------------------------------|-----------------------------------------------------------|
| **Deferred Binding**                      | Enables flexible reconfiguration without code changes | Slightly longer startup time due to configuration parsing |
| **Externalized Configuration**            | Centralized and environment-agnostic settings         | Risk of misconfiguration if schema not validated          |
| **Abstraction via Interfaces**            | Allows interchangeable implementations (DB, Id, API)  | Adds abstraction overhead and increased complexity        |
| **Separation of Configuration and Logic** | Improves maintainability and testing                  | Requires careful dependency management                    |
| **Hybrid Configuration (.yml)**           | Combines readability and deployment portability       | More complex configuration synchronization process        |
| **Startup Validation**                    | Ensures system integrity before activation            | Slight delay before system becomes operational            |

### 7.2 Outcome

- The adopted tactics effectively achieve **modifiability**, **portability**, and **maintainability** goals.
- The **startup-time deferred binding** ensures flexibility while maintaining predictability and low runtime complexity.
- Configuration-driven component selection maintains a **single code base** adaptable to different client or deployment contexts.
- The minor trade-off in startup performance is acceptable considering the gain in **long-term maintainability and adaptability**.
- The design remains extensible for future evolution toward centralized configuration services or dynamic reconfiguration mechanisms.

## 8. Step 7 – Iteration Closure and Refinement

This iteration of ADD successfully introduced configurable component binding at startup, enabling persistence adapters, Id generation strategies, and external providers to be selected through configuration files.  
The design reinforces domain independence and aligns with Clean Architecture principles.

Future iterations may explore dynamic reconfiguration without system restarts, centralized configuration management, or distributed binding services to enhance flexibility and scalability.