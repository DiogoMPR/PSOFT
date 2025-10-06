# Project Constraints

---

## 1. Technological Constraints
- **Element Statement**: The system must be implemented using predefined technologies.
- **Stimulus**: Development or deployment of the system.
- **Stimulus Source**: Developer, CI/CD pipeline.
- **Environment**: Development, testing, and production environments.
- **Artifact**: Source code, deployment scripts, infrastructure.
- **Response**: The system runs only with the specified technologies.
- **Response Measure**: All components are compliant with the following stack:
    - Backend: **Java**
    - CI/CD: **Jenkins**
    - Persistence: **SQL+Redis** and **MongoDB+Redis**
    - Deployment environments: **Local, DEI VM (Ubuntu 24.04), Docker, Cloud (Azure/GCP/AWS)**
    - Testing: **Unit, integration, mutation testing**

---

## 2. Process Constraints
- **Element Statement**: The system must follow specific development and deployment processes.
- **Stimulus**: Code is pushed, tested, or deployed.
- **Stimulus Source**: Developer, Jenkins.
- **Environment**: Active CI/CD pipeline.
- **Artifact**: Build, analysis, test, deployment pipeline.
- **Response**: The system adheres to process-related constraints.
- **Response Measure**:
    - CI/CD pipeline includes **build, analysis, testing, deployment**.
    - Automatic rollback on failure ≤ 30s.
    - Pipeline execution time ≤ 20 minutes.
    - Mutation testing score ≥ 80%.
    - Runtime reconfiguration without downtime.

---

## 3. Organizational Constraints
- **Element Statement**: The system must integrate with organizational infrastructure and practices.
- **Stimulus**: Development, deployment, or documentation updates.
- **Stimulus Source**: Developer, administrator.
- **Environment**: DEI infrastructure and policies.
- **Artifact**: GitHub repository, DEI VM.
- **Response**: System aligns with organizational requirements.
- **Response Measure**:
    - Source code and wiki hosted in **GitHub**.
    - Integration with **DEI infrastructure** (VM policies, authentication, resource constraints).
    - Documentation includes: **architecture views, CI/CD description, deployment/configuration guides**.

---

## 4. Regulatory and Compliance Constraints
- **Element Statement**: The system must comply with standards and external provider requirements.
- **Stimulus**: Audits, usability evaluation, or API usage.
- **Stimulus Source**: Standards body, administrator, API provider.
- **Environment**: Development, production, and auditing.
- **Artifact**: System design, usability evaluation, API calls, Jenkins logs.
- **Response**: The system remains compliant with external standards and policies.
- **Response Measure**:
    - Compliance with **ISO 25010** quality model.
    - External API usage respects **terms of service and rate limits**.
    - Jenkins access requires **secure authentication** and supports full **audit traceability**.  
