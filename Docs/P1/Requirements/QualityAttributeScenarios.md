# Quality Attribute Scenarios (QAS)

---

## 1. CI/CD Pipeline Execution
- **Element Statement**: The system must automatically execute builds, tests, and deployments.
- **Stimulus**: A commit is pushed to the repository.
- **Stimulus Source**: Developer.
- **Environment**: Active CI/CD pipeline.
- **Artifact**: Jenkins pipeline.
- **Response**: The pipeline compiles, runs tests, and successfully deploys the system.
- **Response Measure**: Execution finished within acceptable time limits.

---

## 2. External API Extensibility
- **Element Statement**: The system must allow the integration of new external services without changes to the core.
- **Stimulus**: A new API for books/events is added.
- **Stimulus Source**: Developer.
- **Environment**: Development environment.
- **Artifact**: API Gateway, configuration.
- **Response**: The new API is integrated by adding a new connector.
- **Response Measure**: Integration completed until the deadline of the Project 1.

---

## 3. ID Generation
- **Element Statement**: The system must support multiple ID generation schemes.
- **Stimulus**: A new record is created (book, user, lending).
- **Stimulus Source**: Internal system process.
- **Environment**: Normal operation.
- **Artifact**: ID generation service.
- **Response**: A valid ID is generated in the configured format.
- **Response Measure**: Generation time within acceptable time limits.

---

## 4. Runtime Configurability
- **Element Statement**: The system must allow runtime reconfiguration (persistence, APIs, ID generator).
- **Stimulus**: Admin switches from Redis+SQL to Redis+MongoDB at runtime.
- **Stimulus Source**: Administrator.
- **Environment**: Production.
- **Artifact**: Dynamic configuration.
- **Response**: The system applies the new configuration without downtime.
- **Response Measure**: Reconfiguration within acceptable time limits.

---

## 5. Testability
- **Element Statement**: The system must support multiple testing approaches (opaque-box, transparent-box, mutation testing).
- **Stimulus**: Developer runs automated test suite.
- **Stimulus Source**: Developer / CI/CD pipeline.
- **Environment**: Testing environment or pipeline execution.
- **Artifact**: Test framework, system under test.
- **Response**: The system executes unit, integration, and mutation tests, producing reliable reports.
- **Response Measure**: Test execution within acceptable time limits.

---

## 6. Environment Deployment
- **Element Statement**: The system must be deployed across multiple environments (local, DEI server, Docker, Cloud).
- **Stimulus**: Jenkins triggers deployment to a new environment.
- **Stimulus Source**: CI/CD pipeline.
- **Environment**: New deployment target (e.g., Cloud).
- **Artifact**: Build artifacts, deployment scripts.
- **Response**: System installs and runs successfully without code changes.
- **Response Measure**: Deployment completed within acceptable time limits.

---

## 7. Pipeline Execution Time
- **Element Statement**: The CI/CD pipeline must finish execution within acceptable limits.
- **Stimulus**: A developer pushes a large feature branch.
- **Stimulus Source**: Developer.
- **Environment**: Jenkins CI/CD.
- **Artifact**: Build/test pipeline.
- **Response**: Pipeline builds, tests, and deploys the system.
- **Response Measure**: Full execution within acceptable time limits.

---

## 8. ID Generation Performance
- **Element Statement**: ID generation must perform efficiently at scale.
- **Stimulus**: Thousands of records are created simultaneously.
- **Stimulus Source**: System.
- **Environment**: Peak load.
- **Artifact**: ID generation service.
- **Response**: IDs are generated correctly in the requested format.
- **Response Measure**: Generation time within acceptable limits.

---

## 9. Configuration Recognition
- **Element Statement**: Admins and developers must easily recognize valid configuration options.
- **Stimulus**: An admin checks runtime configuration (DB, API, ID generator).
- **Stimulus Source**: Administrator.
- **Environment**: Production.
- **Artifact**: Configuration dashboard / files.
- **Response**: Options are readable, clear, and consistent.
- **Response Measure**: Recognition time within acceptable time limits

---

## 10. Runtime Change
- **Element Statement**: The system must support live changes in configuration.
- **Stimulus**: Admin switches persistence model at runtime.
- **Stimulus Source**: Administrator.
- **Environment**: Production.
- **Artifact**: Runtime configuration engine.
- **Response**: New configuration is applied immediately.
- **Response Measure**: Change applied within acceptable time limits.

---

## 11. Persistence Interoperability
- **Element Statement**: The system must support multiple persistence models (SQL+Redis, MongoDB+Redis).
- **Stimulus**: Admin switches to from SQL+Redis to MongoDB+Redis or vice versa.
- **Stimulus Source**: Administrator.
- **Environment**: Production.
- **Artifact**: Persistence connectors.
- **Response**: The system continues to function without errors.
- **Response Measure**: Switch completed within acceptable time limits.

---

## 12. External API Interoperability
- **Element Statement**: The system must interoperate with multiple external APIs of similar type.
- **Stimulus**: A new external API is integrated.
- **Stimulus Source**: Developer.
- **Environment**: Development/production.
- **Artifact**: API Gateway.
- **Response**: The system consumes the new API without redesign.
- **Response Measure**: Integration completed until the deadline of the Project 1.  

---

## Quality Attribute Scenario Synthesis

| Quality Attribute                | Scenario                                                                                                    | Importance   | Risk |
|----------------------------------|-------------------------------------------------------------------------------------------------------------|--------------|------|
| **Performance, Reliability**     | CI/CD pipeline executes build, tests, and deployment successfully within acceptable time limits.            | H            | M    |
| **Functionality, Modifiability** | New external API (books/events) integrated without changes to the core system.                              | H            | M    |
| **Functionality, Performance**   | System generates valid IDs in configured formats (e.g., Random base65, Timestamp+Hex).                      | H            | L    |
| **Modifiability, Availability**  | System allows runtime reconfiguration (persistence, APIs, ID generator) without downtime.                   | H            | M    |
| **Testability**                  | Automated test suite (unit, integration, mutation) executes and produces reliable reports.                  | H            | M    |
| **Portability**                  | System deploys successfully across environments (local, DEI server, Docker, Cloud) without code changes.    | H            | M    |
| **Performance**                  | CI/CD pipeline full execution (build, test, deploy) completes within acceptable time limits.                | H            | M    |
| **Performance**                  | ID generation service handles thousands of simultaneous requests with generation time within limits.        | M            | M    |
| **Usability**                    | Admins recognize valid runtime configuration options quickly and clearly.                                   | H            | L    |
| **Usability, Modifiability**     | Admin applies runtime configuration changes (e.g., persistence switch) with zero downtime.                  | H            | M    |
| **Compatibility, Reliability**   | System supports SQL+Redis and MongoDB+Redis interoperability without functional errors.                     | H            | M    |
| **Compatibility, Modifiability** | System integrates new external APIs without architectural redesign within project deadline.                 | H            | M    |
