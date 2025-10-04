# Quality Attribute Scenarios (QAS)

---

## 1. CI/CD Pipeline Execution
- **Element Statement**: The system must automatically execute builds, tests, and deployments.
- **Stimulus**: A commit is pushed to the repository.
- **Stimulus Source**: Developer.
- **Environment**: Active CI/CD pipeline.
- **Artifact**: Jenkins pipeline.
- **Response**: The pipeline compiles, runs tests, and successfully deploys the system.
- **Response Measure**: Execution finished in ≤ 20 minutes; success rate ≥ 95%.

---

## 2. External API Extensibility
- **Element Statement**: The system must allow the integration of new external services without changes to the core.
- **Stimulus**: A new API for books/events is added.
- **Stimulus Source**: Developer.
- **Environment**: Development environment.
- **Artifact**: API Gateway, configuration.
- **Response**: The new API is integrated by adding a new connector.
- **Response Measure**: Integration completed in ≤ 2 weeks.

---

## 3. ID Generation
- **Element Statement**: The system must support multiple ID generation schemes.
- **Stimulus**: A new record is created (book, user, lending).
- **Stimulus Source**: Internal system process.
- **Environment**: Normal operation.
- **Artifact**: ID generation service.
- **Response**: A valid ID is generated in the configured format.
- **Response Measure**: Generation time ≤ 10ms.

---

## 4. API Failure Handling
- **Element Statement**: The system must handle temporary failures of external APIs.
- **Stimulus**: ISBNdb service fails.
- **Stimulus Source**: Unavailable external API.
- **Environment**: Production execution.
- **Artifact**: API connector.
- **Response**: Retry up to 3 times; fallback to Google Books API.
- **Response Measure**: Global system availability ≥ 99%.

---

## 5. Database Connection Failure
- **Element Statement**: The system must continue to operate in case of temporary database failures.
- **Stimulus**: SQL connection drops for a few seconds.
- **Stimulus Source**: DBMS.
- **Environment**: Production.
- **Artifact**: Persistence connector.
- **Response**: The system automatically reestablishes the connection without losing critical operations.
- **Response Measure**: Recovery ≤ 5s; data loss = 0.

---

## 6. Deployment Error Recovery
- **Element Statement**: The pipeline must recover from deployment errors.
- **Stimulus**: A deployment fails due to invalid configuration.
- **Stimulus Source**: Jenkins.
- **Environment**: Staging/production.
- **Artifact**: Deployment pipeline.
- **Response**: Automatic rollback is executed and the error is reported.
- **Response Measure**: Recovery ≤ 30s.

---

## 7. Runtime Configurability
- **Element Statement**: The system must allow runtime reconfiguration (persistence, APIs, ID generator).
- **Stimulus**: Admin switches SQL to MongoDB at runtime.
- **Stimulus Source**: Administrator.
- **Environment**: Production.
- **Artifact**: Dynamic configuration.
- **Response**: The system applies the new configuration without downtime.
- **Response Measure**: Reconfiguration ≤ 30s; zero downtime.

---

## 8. Testability
- **Element Statement**: The system must support multiple testing approaches (opaque-box, transparent-box, mutation testing).
- **Stimulus**: Developer runs automated test suite.
- **Stimulus Source**: Developer / CI/CD pipeline.
- **Environment**: Testing environment or pipeline execution.
- **Artifact**: Test framework, system under test.
- **Response**: The system executes unit, integration, and mutation tests, producing reliable reports.
- **Response Measure**: Test execution time ≤ 15 minutes; mutation score ≥ 80%.

---

## 9. Environment Deployment
- **Element Statement**: The system must be deployed across multiple environments (local, DEI server, Docker, Cloud).
- **Stimulus**: Jenkins triggers deployment to a new environment.
- **Stimulus Source**: CI/CD pipeline.
- **Environment**: New deployment target (e.g., Cloud).
- **Artifact**: Build artifacts, deployment scripts.
- **Response**: System installs and runs successfully without code changes.
- **Response Measure**: Deployment completed ≤ 15 minutes.

---

## 10. Replaceability
- **Element Statement**: The system must allow replacing components with alternatives (DB, APIs, ID generation).
- **Stimulus**: Admin switches from ISBNdb to Google Books API.
- **Stimulus Source**: Administrator.
- **Environment**: Production.
- **Artifact**: API Gateway, persistence connectors.
- **Response**: The system continues functioning with the new component.
- **Response Measure**: Switch completed ≤ 30 seconds.

---

## 11. Pipeline Execution Time
- **Element Statement**: The CI/CD pipeline must finish execution within acceptable limits.
- **Stimulus**: A developer pushes a large feature branch.
- **Stimulus Source**: Developer.
- **Environment**: Jenkins CI/CD.
- **Artifact**: Build/test pipeline.
- **Response**: Pipeline builds, tests, and deploys the system.
- **Response Measure**: Full execution ≤ 20 minutes.

---

## 12. API Response
- **Element Statement**: The system must provide timely responses when querying external APIs.
- **Stimulus**: A book lookup by ISBN is requested.
- **Stimulus Source**: User.
- **Environment**: Normal production operation.
- **Artifact**: API Gateway, external API connector.
- **Response**: The system fetches the response or uses fallback.
- **Response Measure**: Response ≤ 2s under normal conditions; fallback adds ≤ 500ms.

---

## 13. ID Generation Performance
- **Element Statement**: ID generation must perform efficiently at scale.
- **Stimulus**: Thousands of records are created simultaneously.
- **Stimulus Source**: System.
- **Environment**: Peak load.
- **Artifact**: ID generation service.
- **Response**: IDs are generated correctly in the requested format.
- **Response Measure**: Generation time ≤ 10ms per ID; throughput ≥ 1000 IDs/s.

---

## 14. Configuration Recognition
- **Element Statement**: Admins and developers must easily recognize valid configuration options.
- **Stimulus**: An admin checks runtime configuration (DB, API, ID generator).
- **Stimulus Source**: Administrator.
- **Environment**: Production.
- **Artifact**: Configuration dashboard / files.
- **Response**: Options are readable, clear, and consistent.
- **Response Measure**: Recognition time ≤ 1 minute.

---

## 15. Runtime Change
- **Element Statement**: The system must support live changes in configuration without downtime.
- **Stimulus**: Admin switches persistence model at runtime.
- **Stimulus Source**: Administrator.
- **Environment**: Production.
- **Artifact**: Runtime configuration engine.
- **Response**: New configuration is applied immediately.
- **Response Measure**: Change applied ≤ 30s, downtime = 0.  

---

## 16. Secure Access
- **Element Statement**: Only authorized users must access or modify CI/CD pipeline operations.
- **Stimulus**: User attempts to access Jenkins pipeline.
- **Stimulus Source**: Authorized or unauthorized user.
- **Environment**: Normal operation.
- **Artifact**: Jenkins authentication system.
- **Response**: Authorized users are granted access, unauthorized are denied.
- **Response Measure**: 100% of unauthorized access attempts blocked.

---

## 17. Persistence Interoperability
- **Element Statement**: The system must support multiple persistence models (SQL+Redis, MongoDB+Redis).
- **Stimulus**: Admin switches to MongoDB+Redis.
- **Stimulus Source**: Administrator.
- **Environment**: Production.
- **Artifact**: Persistence connectors.
- **Response**: The system continues to function without errors.
- **Response Measure**: Switch completed ≤ 30 seconds; zero downtime.

---

## 18. External API Interoperability
- **Element Statement**: The system must interoperate with multiple external APIs of similar type.
- **Stimulus**: A new external API is integrated.
- **Stimulus Source**: Developer.
- **Environment**: Development/production.
- **Artifact**: API Gateway.
- **Response**: The system consumes the new API without redesign.
- **Response Measure**: Integration completed in ≤ 2 weeks.  

---

## Quality Attribute Scenario Synthesis

| Quality Attribute            | Scenario                                                                                   | Associated Use Case               | Importance | Risk |
|------------------------------|--------------------------------------------------------------------------------------------|-----------------------------------|------------|------|
| Performance, Reliability     | CI/CD pipeline executes build, tests, and deployment successfully in ≤ 20 minutes.         | Continuous Delivery               | H          | M    |
| Functionality, Modifiability | New external API (books/events) integrated without changes to core.                        | Extend System with API            | H          | M    |
| Functionality, Performance   | System generates IDs in multiple formats (Random base65, Timestamp+Hex).                   | Create Records                    | M          | L    |
| Reliability                  | System handles external API failure (ISBNdb) with retries/fallback.                        | Retrieve Book/Event Data          | H          | H    |
| Reliability                  | System recovers from temporary DB connection failures without data loss.                   | CRUD Operations                   | H          | H    |
| Reliability, Availability    | Deployment failure triggers rollback and recovery ≤ 30s.                                   | Deployment                        | H          | H    |
| Modifiability, Availability  | System allows runtime reconfiguration (DB, APIs, ID generator) without downtime.           | Runtime Configuration             | H          | M    |
| Testability                  | Opaque-box, transparent-box, and mutation testing produce reliable validation evidence.    | System Validation                 | H          | M    |
| Portability                  | System deployed to Local, DEI servers, Docker, or Cloud in ≤ 15 minutes.                   | Environment Deployment            | H          | M    |
| Portability, Replaceability  | Components (DB, APIs, ID generators) are swapped with alternatives at runtime.             | Component Replacement             | H          | M    |
| Performance                  | CI/CD pipeline full execution (build, test, deploy) completes in ≤ 20 minutes.             | Continuous Delivery               | H          | M    |
| Performance, Reliability     | Book lookup via API returns result or fallback within 2s (extra ≤ 500ms).                  | Retrieve Book by ISBN             | H          | M    |
| Performance                  | ID generator supports thousands of requests with ≤ 10ms per ID, throughput ≥ 1000 IDs/s.   | Bulk Record Creation              | M          | M    |
| Usability                    | Admins recognize configuration options (DB, APIs, ID formats) in ≤ 1 minute.               | Configuration Management          | M          | L    |
| Usability, Modifiability     | Admin applies runtime changes; applied in ≤ 30s with zero downtime.                        | Runtime Change                    | H          | M    |
| Security                     | Only authorized users can access or modify CI/CD pipeline.                                 | Secure Pipeline Access            | H          | H    |
| Compatibility                | System supports SQL+Redis and MongoDB+Redis interchangeably.                               | Persistence Interoperability      | H          | M    |
| Compatibility, Modifiability | New external API integrated without architectural redesign (≤ 2 weeks).                    | External API Interoperability     | H          | M    |