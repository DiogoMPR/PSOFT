# Critical Analysis on Pipeline Performance

## 📖 1. Overview

This report describes the **evolution and optimization of the CI/CD pipeline** and the **automated testing strategy** of the `psoft-g1` system.

The focus is on **re-engineering the integration process**, **improving test quality** (quantity and effectiveness), and **automated deployment** via **Jenkins**.

Quantitative and qualitative evidence of continuous improvement is presented, supported by the results of **JaCoCo** (code coverage) and **PIT Mutation Testing** (test effectiveness).

---

## ⚙️ 2. Jenkins Pipeline Evolution

### 🔹 Initial Version

The first version of the pipeline was rudimentary—it only ran unit tests locally, without integration with branches or deployment automation.

The builds were manual, and test results were not published or analyzed.

Consequences:

* Absence of **true continuous integration**.

* Lack of **automated quality control**.

* **Manual deployments** and inconsistent deployments across environments.

---

### 🔹 Current Version (Multibranch CI/CD: dev → staging → prod)

The current pipeline is designed to support **continuous integration and delivery** (CI/CD) across three distinct environments:

`dev`, `staging`, and `prod`.

📜 Summary Structure:

```text
1️⃣ Checkout (with automatic local merge)
2️⃣ Tests (Unit + Mutation)
3️⃣ Build & Packaging
4️⃣ Integration Tests + Quality Gate (JaCoCo ≥ 40%)
5️⃣ Deployment (Localhost / Docker)
6️⃣ E2E Tests (after production)
7️⃣ Quality Reports (JaCoCo + PIT)

```

---

## 🔍 3. Pipeline Functioning & Design Rationale

### 🧩 **Stage 1 — Checkout**

* Performs **checkout of the GitHub repository** with authentication via Jenkins credentials.

* In specific branches:

* `staging`: **local** merge of `dev → staging`. * `prod`: local merge of `staging → prod`.

🟡 **Important Note:**

This merge is **only local**, meaning **nothing is pushed to the remote repository** until the entire pipeline finishes successfully.

🔍 **Rationale:**

* Prevents incomplete merges or failed builds from contaminating shared branches.

* Ensures that **only code validated by all tests and Quality Gates** is promoted.

* Implements the concept of *ported integration*, where only reliable code advances.

---

### 🧪 **Stage 2 — Tests (Unit + Mutation)**

Executes two complementary phases:

```bash
mvn -B test -Dtest="!*IntegrationTest"
mvn -B org.pitest:pitest-maven:mutationCoverage \

-DtargetTests="pt.psoft.g1.*.model.*Test" \

-DtargetClasses="pt.psoft.g1.*.model.*"

```

**Main Features:**

* Clear separation between unit and integration tests.

* Execution of **mutation tests (PIT)** only on `model` classes, reducing execution time.

* Publication of **coverage (JaCoCo)** and **mutation (PIT)** reports in Jenkins.

**Rationale:**

The combination of **JaCoCo** and **PIT** provides a complete overview:

1. **JaCoCo → coverage** (amount of code tested).

2. **PIT → effectiveness** (real strength of the tests).

---

### 🧱 **Stage 3 — Build & Packaging**

```bash
package mvn -B -DskipTests
```

* Compiles the project and generates the `.jar` artifact.

* The file is archived for reuse in subsequent phases.

**Rationale:**
Ensures **reproducibility**: the same artifact tested is what will be deployed.

---

### 🔬 **Stage 4 — Integration Testing + Quality Gate (JaCoCo ≥ 40%)**

This stage executes the **integration tests** and then applies an **automatic Quality Gate** based on the overall test coverage.

```bash
mvn -B test -Dtest="*IntegrationTest"
mvn -B jacoco:report

```

After generating the JaCoCo report (`jacoco.csv`), the pipeline automatically calculates:

```bash
MISSED=$(awk -F, 'NR>1 {sum+=$4} END {print sum}' target/site/jacoco/jacoco.csv)
COVERED=$(awk -F, 'NR>1 {sum+=$5} END {print sum}' target/site/jacoco/jacoco.csv)
COVERAGE=$(awk "BEGIN { printf \"%.2f\", ($COVERED/($COVERED+$MISSED))*100 }")
```

And compares it with the defined threshold:

```bash
if (( $(echo "$COVERAGE <= 40" | bc -l) )); then

echo "❌ Quality Gate failed"

exit 1
else

echo "✅ Quality Gate passed"
fi

```

✅ **Justification and Observations:**

* This *Quality Gate* was inserted at the **end of the Integration Testing stage**.

* The minimum value of **40%** was intentionally set low, for **illustrative purposes only** — in real projects, the limit would generally be **≥ 70–80%**.

* The goal is to demonstrate **how automatic quality metrics can be directly integrated** into the Jenkins pipeline, blocking the promotion of builds with insufficient coverage.

---

### 🚀 **Stage 5 — Deployment**

The deployment is done via **Docker**, adapting to the environment:

* `staging` → local deployment in an isolated container.

* `prod` → remote deployment to VM via SSH + Docker.

```bash
docker stop lms-app || true
docker rm lms-app || true
docker build -t lms-app:latest .
docker run -d --name lms-app -p 8080:8080 lms-app:latest
```

**Justification:** Docker ensures **consistent environments**, with simple rollback and direct integration with CI/CD.

---

### 🌐 **Stage 6 — E2E Testing**

Runs only in `prod`, with **Postman (Newman)** collections.

Simulates real interactions with the API, validating complete flows between services.

---

### 📊 **Stage 7 — Reporting**

Publishes reports on:

* **JaCoCo** → code coverage.

* **PIT Mutation Testing** → test effectiveness.

Both are visually available in the Jenkins interface.

---

## 🧠 4. Pipeline Trigger Logic

The pipeline execution follows this sequence:

1. **Automatic trigger only in `dev`.**

Whenever there is a commit/merge in `dev`, the pipeline starts automatically.

2. If the `dev` pipeline is successful, it **automatically triggers the `staging` pipeline**.

3. If the `staging` pipeline also passes, **the `prod` pipeline is automatically started**.

**Rationale:**

It ensures **continuous and controlled deliveries**, where only code validated by all tests and gates is promoted.

---

## 🚧 5. Quality Gates

| Gate                | Metric         | Threshold           | Objective                                 |
|---------------------|----------------|---------------------|-------------------------------------------|
| ✅ Unit Tests        | All tests pass | 100%                | Ensures functional stability              |
| ✅ Integration Tests | All tests pass | 100%                | Verifies integration between modules      |
| ✅ Coverage (JaCoCo) | **> 40%**      | Merely illustrative | Demonstrates minimum automatic validation |
| ✅ Build success     | No errors      | —                   | Ensures functional artifact               |
| ✅ Docker Deploy     | No failures    | —                   | Ensures a consistent environment          |

🟡 As already mentioned, the **minimum coverage (40%)** value represents a **pedagogical example**.

In real-world contexts, this value would be **significantly higher (70–80%)**, depending on the team's quality policy.

---

## 🧩 6. Deployment Architecture

### 📦 Solution Deployment Diagram

#### System-As-Is

![DeploymentDiagram.jpg](..%2FSystemAsIs%2FLevel2%2FDeploymentView%2FDeploymentDiagram.jpg)

#### Systsem-To-Be

![PhysicalView.jpg](Level2%2FPhysicalView%2FPhysicalView.jpg)

---

## 🧮 7. Critical Analysis on Pipeline Performance

| Phase           | Characteristics                                                              | Limitations                   | Evolution                      |
|-----------------|------------------------------------------------------------------------------|-------------------------------|--------------------------------|
| 🪶 Initial      | Manual execution                                                             | No automation                 | + Jenkins                      |
| 🧱 Intermediate | Unit tests + build                                                           | No promotion between branches | + automatic merges             |
| 🚀 Final        | Complete CI/CD with Quality Gates, mutation testing and automated deployment | No performance tests yet      | Controlled continuous delivery |

📊 **Result:**
The pipeline evolved from a manual and disorganized execution to **continuous automated delivery with objective quality metrics**, integrating automatic tests, coverage and validations.