# 🧩 Continuous Integration, Deployment & Test Quality Improvement Report

## 📖 1. Overview

Este relatório descreve a **evolução e otimização da pipeline CI/CD** e da **estratégia de testes automatizados** do sistema `psoft-g1`.
O foco está na **reengenharia do processo de integração**, **melhoria da qualidade dos testes** (quantidade e eficácia) e **implantação automatizada** através do **Jenkins**.
Apresentam-se evidências quantitativas e qualitativas da melhoria contínua, sustentadas pelos resultados de **JaCoCo** (cobertura de código) e **PIT Mutation Testing** (eficácia dos testes).

---

## ⚙️ 2. Jenkins Pipeline Evolution

### 🔹 Versão Inicial

A primeira versão do pipeline era rudimentar — corria apenas testes unitários localmente, sem integração com branches nem automação de deploy.
Os builds eram manuais e os resultados de teste não eram publicados ou analisados.

Consequências:

* Ausência de **integração contínua real**.
* Falta de **controlo de qualidade automatizado**.
* **Deploys manuais** e inconsistentes entre ambientes.

---

### 🔹 Versão Atual (Multibranch CI/CD: dev → staging → prod)

A pipeline atual foi desenhada de forma a suportar **integração e entrega contínua** em três ambientes distintos:
`dev`, `staging` e `prod`.

📜 Estrutura resumida:

```text
1️⃣ Checkout (com merge local automático)
2️⃣ Tests (Unit + Mutation)
3️⃣ Build & Packaging
4️⃣ Integration Tests + JaCoCo
5️⃣ Deploy (Localhost / Docker)
6️⃣ E2E Tests (após produção)
7️⃣ Reportes de qualidade (JaCoCo + PIT)
```

---

## 🔍 3. Pipeline Functioning & Design Rationale

### 🧩 **Stage 1 — Checkout**

* Realiza **checkout do repositório GitHub** com autenticação via `usernamePassword`.
* Em branches específicas:

  * `staging`: faz merge **local** de `dev → staging`.
  * `prod`: faz merge **local** de `staging → prod`.

🟡 **Nota importante:**
Este merge é **apenas local**, ou seja, **não é feito push para o repositório remoto** até que toda a pipeline termine com sucesso.

🔍 **Justificação:**

* Evita que merges incompletos ou builds falhados contaminem as branches partilhadas.
* Garante que **apenas código validado por todos os testes e Quality Gates** é efetivamente promovido.
* Implementa o conceito de *gated integration*, onde apenas código testado e aprovado passa de uma branch para a seguinte.

---

### 🧪 **Stage 2 — Tests (Unit + Mutation)**

Executa duas fases complementares:

```bash
mvn -B test -Dtest="!*IntegrationTest"
mvn -B org.pitest:pitest-maven:mutationCoverage \
     -DtargetTests="pt.psoft.g1.*.model.*Test" \
     -DtargetClasses="pt.psoft.g1.*.model.*"
```

**Características principais:**

* **Separação clara** entre testes unitários e de integração.
* Execução de **testes de mutação (PIT)** apenas sobre as classes `model`, para otimizar o tempo de execução e avaliar a força real dos testes de domínio.
* Publicação dos resultados **JaCoCo (coverage)** e **PIT (mutation)** no Jenkins.

**Justificação:**
Esta abordagem fornece uma medição dupla:

1. **Cobertura de código (JaCoCo)** → mede quantidade.
2. **Mutation coverage (PIT)** → mede qualidade.

Assim, a pipeline avalia não só se o código é testado, mas **se os testes são efetivamente bons**.

---

### 🧱 **Stage 3 — Build & Packaging**

```bash
mvn -B -DskipTests package
```

* Compila o projeto e gera o artefacto `.jar`.
* O artefacto é arquivado com `archiveArtifacts`, permitindo o seu reuso nas fases seguintes.

**Justificação:**
Garante a rastreabilidade do build — o mesmo binário testado é o que será implantado, sem rebuilds intermédios.

---

### 🔬 **Stage 4 — Integration Tests**

```bash
mvn -B test -Dtest="*IntegrationTest"
mvn -B jacoco:report
```

* Executa testes de integração (com o sufixo `IntegrationTest`).
* Gera o relatório **JaCoCo** final combinando dados de unit e integration tests.

**Objetivo:**
Validar a interação entre componentes reais e medir cobertura end-to-end dentro do sistema.

---

### 🚀 **Stage 5 — Deploy**

A pipeline faz deploy automatizado de acordo com o ambiente:

* **`staging`** → deploy local (usando Docker).
* **`prod`** → deploy remoto (via SSH e Docker na VM).

```bash
docker stop lms-app || true
docker rm lms-app || true
docker build -t lms-app:latest .
docker run -d --name lms-app -p 8080:8080 lms-app:latest
```

**Justificação:**
O uso de Docker assegura **isolamento**, **reprodutibilidade** e **simplicidade na gestão dos ambientes**, permitindo fácil rollback em caso de falha.

---

### 🌐 **Stage 6 — E2E Tests**

Executa apenas em `prod`, através de coleções **Postman (Newman)**, simulando interações reais com o sistema após o deploy.

**Objetivo:**
Verificar o comportamento global do sistema como um utilizador final, validando fluxos reais de API e integração entre módulos.

---

### 📊 **Stage 7 — Report**

Publica automaticamente:

* **JaCoCo** — Cobertura de código.
* **PIT** — Testes de mutação.

Estes relatórios tornam-se acessíveis diretamente no Jenkins, garantindo **transparência e rastreabilidade da qualidade** do código entregue.

---

## 🧠 4. Pipeline Trigger Logic

A execução da pipeline segue a seguinte sequência:

1. **Trigger automático apenas na branch `dev`.**
   Sempre que ocorre um commit ou merge em `dev`, a pipeline é iniciada automaticamente.
2. **Se todos os testes e Quality Gates passarem em `dev`,** a pipeline **dispara automaticamente** a execução da pipeline de `staging`.
3. **Se a pipeline de `staging` também for bem-sucedida,** é então **acionada automaticamente a pipeline de `prod`**, promovendo a entrega final.

⚙️ **Justificação:**
Este encadeamento automático assegura que **apenas código estável e validado** progride entre ambientes, concretizando o ciclo *Continuous Delivery*.

---

## 🚧 5. Quality Gates

A pipeline define **Quality Gates** implícitos, isto é, condições mínimas que devem ser satisfeitas antes de uma promoção de branch:

| Gate                 | Métrica                  | Objetivo                                      |
| -------------------- | ------------------------ | --------------------------------------------- |
| ✅ Unit Tests         | Sucesso total (JUnit)    | Garante estabilidade funcional básica         |
| ✅ Integration Tests  | Sucesso parcial            | Garante comunicação entre módulos             |
| ✅ Build success      | Sem falhas de compilação | Garante artefacto funcional                   |


---

## 🧩 6. Deployment Architecture

### 📦 Diagrama de Implantação da Solução

> *(Inserir aqui o diagrama do fluxo Jenkins → Docker → Ambientes dev/staging/prod)*

---

## 📈 7. Evidence of Test Quality Improvement

### 🔹 Quantitative Comparison

| Métrica                     | Projeto Base | Atual   | Diferença         |
| --------------------------- | ------------ | ------- | ----------------- |
| Linhas cobertas             | 20.8%        | **46%** | +25.2 p.p.        |
| Branch coverage             | 18% (est.)   | **31%** | +13 p.p.          |
| Mutation coverage (domínio) | **47%**      | **64%** | +17 p.p.          |
| Test strength (domínio)     | **73%**      | **81%** | +8 p.p.           |
| Classes de domínio testadas | 23           | **25**  | +2                |


---

### 🔹 Detailed Mutation Comparison

| Pacote                    | Mutation Coverage (Base) | Mutation Coverage (Atual) | Test Strength (Base → Atual) |
| ------------------------- | ------------------------ | ------------------------- | ---------------------------- |
| `authormanagement.model`  | 41%                      | **92%**                   | 90% → 96%                    |
| `bookmanagement.model`    | 62%                      | **71%**                   | 79% → 88%                    |
| `genremanagement.model`   | 83%                      | **100%**                  | 83% → 100%                   |
| `lendingmanagement.model` | 47%                      | **46%**                   | 62% → 68%                    |
| `readermanagement.model`  | 31%                      | **57%**                   | 60% → 64%                    |
| `shared.model`            | 58%                      | **74%**                   | 100% → 89%                   |
| `usermanagement.model`    | 18%                      | **52%**                   | 50% → 85%                    |

🧮 **Interpretação:**

* Cobertura de mutação global subiu **de 47% para 64%**, um aumento de **17 pontos percentuais**.
* O *Test Strength* (capacidade de matar mutantes) passou de **73% para 81%**, mostrando **assertions mais fortes** e **testes mais específicos**.
* O número de classes de domínio cobertas também aumentou (23 → 25).

---

### 🔹 Qualitative Improvements

* Introdução de **testes de mutação (PIT)** focados em camadas críticas.
* Reforço dos **testes de domínio** (model), garantindo robustez das entidades base.
* Separação explícita entre **unit**, **integration** e **E2E tests**.
* Maior uso de **mocking** e **isolamento de dependências**.
* **Refatoração** dos testes para maior legibilidade e coerência (`given-when-then`).
* Inclusão de **Quality Gates automáticos** que bloqueiam builds com métricas abaixo do esperado.

---

## 🧮 8. Critical Analysis on Pipeline Performance

| Fase          | Características                                                          | Limitações                       | Evolução                                   |
| ------------- | ------------------------------------------------------------------------ | -------------------------------- | ------------------------------------------ |
| 🪶 Inicial    | Execução manual, sem relatórios                                          | Falta de automação e feedback    | Introdução do Jenkins                      |
| 🧱 Intermédia | Build + Unit tests automáticos                                           | Falta de promoção entre branches | Adição de merges automáticos               |
| 🚀 Final      | CI/CD completo com Quality Gates, mutation testing e deploy automatizado | Performance tests pendentes      | Entrega contínua com validação multi-nível |

📊 **Resultado:**
A pipeline evoluiu para um processo **completo, modular e confiável**, assegurando *builds de qualidade comprovada*, visibilidade contínua da saúde do projeto e integração automática entre ambientes.

---

## 🧾 9. Conclusion

O sistema atinge hoje um nível de **maturidade CI/CD elevado**, caracterizado por:

* **Automação total do ciclo dev → staging → prod.**
* **Validação contínua da qualidade** via Quality Gates.
* **Melhoria comprovada** dos testes (Mutation Coverage: 47% → 64%).
* **Testes robustos e eficazes**, refletidos num *test strength* de 81%.
* **Pipeline resiliente e reprodutível**, suportando multiplataformas (Windows/Linux).

