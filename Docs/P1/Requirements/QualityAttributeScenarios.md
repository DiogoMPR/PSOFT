# Quality Attribute Scenarios (QAS)

---

## 1. External API Extensibility
- **Element Statement**: The system must allow the integration of new external services without changes to the core.
- **Stimulus**: A new API for books/events is added.
- **Stimulus Source**: Developer.
- **Environment**: Development environment.
- **Artifact**: API Gateway, configuration.
- **Response**: The new API is integrated by adding a new connector.
- **Response Measure**: Integration completed until the deadline of the Project 1.

---

## 2. ID Generation
- **Element Statement**: The system must support multiple ID generation schemes.
- **Stimulus**: A new record is created (book, user, lending).
- **Stimulus Source**: Internal system process.
- **Environment**: Normal operation.
- **Artifact**: ID generation service.
- **Response**: A valid ID is generated in the configured format.
- **Response Measure**: Generation time within acceptable time limits.

---

## 3. Runtime Configurability
- **Element Statement**: The system must allow runtime reconfiguration (persistence, APIs, ID generator).
- **Stimulus**: Admin switches from Redis+SQL to Redis+MongoDB at runtime.
- **Stimulus Source**: Administrator.
- **Environment**: Production.
- **Artifact**: Dynamic configuration.
- **Response**: The system applies the new configuration without downtime.
- **Response Measure**: Reconfiguration within acceptable time limits.

---

## 4. ID Generation Performance
- **Element Statement**: ID generation must perform efficiently at scale.
- **Stimulus**: Thousands of records are created simultaneously.
- **Stimulus Source**: System.
- **Environment**: Peak load.
- **Artifact**: ID generation service.
- **Response**: IDs are generated correctly in the requested format.
- **Response Measure**: Generation time within acceptable limits.

---

## 5. Configuration Recognition
- **Element Statement**: Admins and developers must easily recognize valid configuration options.
- **Stimulus**: An admin checks runtime configuration (DB, API, ID generator).
- **Stimulus Source**: Administrator.
- **Environment**: Production.
- **Artifact**: Configuration dashboard / files.
- **Response**: Options are readable, clear, and consistent.
- **Response Measure**: Recognition time within acceptable time limits

---

## 6. Runtime Change
- **Element Statement**: The system must support live changes in configuration.
- **Stimulus**: Admin switches persistence model at runtime.
- **Stimulus Source**: Administrator.
- **Environment**: Production.
- **Artifact**: Runtime configuration engine.
- **Response**: New configuration is applied immediately.
- **Response Measure**: Change applied within acceptable time limits.

---

## 7. Persistence Interoperability
- **Element Statement**: The system must support multiple persistence models (SQL+Redis, MongoDB+Redis).
- **Stimulus**: Admin switches to from SQL+Redis to MongoDB+Redis or vice versa.
- **Stimulus Source**: Administrator.
- **Environment**: Production.
- **Artifact**: Persistence connectors.
- **Response**: The system continues to function without errors.
- **Response Measure**: Switch completed within acceptable time limits.

---

## 8. External API Interoperability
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
| **Functionality, Modifiability** | New external API (books/events) integrated without changes to the core system.                              | H            | M    |
| **Functionality, Performance**   | System generates valid IDs in configured formats (e.g., Random base65, Timestamp+Hex).                      | H            | L    |
| **Modifiability, Availability**  | System allows runtime reconfiguration (persistence, APIs, ID generator) without downtime.                   | H            | M    |
| **Performance**                  | ID generation service handles thousands of simultaneous requests with generation time within limits.        | M            | M    |
| **Usability**                    | Admins recognize valid runtime configuration options quickly and clearly.                                   | H            | L    |
| **Usability, Modifiability**     | Admin applies runtime configuration changes (e.g., persistence switch) with zero downtime.                  | H            | M    |
| **Compatibility, Reliability**   | System supports SQL+Redis and MongoDB+Redis interoperability without functional errors.                     | H            | M    |
| **Compatibility, Modifiability** | System integrates new external APIs without architectural redesign within project deadline.                 | H            | M    |
