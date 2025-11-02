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

A pipeline atual foi desenhada de forma a suportar **integração e entrega contínua** (CI/CD) em três ambientes distintos:
`dev`, `staging` e `prod`.

📜 Estrutura resumida:

```text
1️⃣ Checkout (com merge local automático)
2️⃣ Tests (Unit + Mutation)
3️⃣ Build & Packaging
4️⃣ Integration Tests + Quality Gate (JaCoCo ≥ 40%)
5️⃣ Deploy (Localhost / Docker)
6️⃣ E2E Tests (após produção)
7️⃣ Reportes de qualidade (JaCoCo + PIT)
```

---

## 🔍 3. Pipeline Functioning & Design Rationale

### 🧩 **Stage 1 — Checkout**

* Realiza **checkout do repositório GitHub** com autenticação via credenciais Jenkins.
* Em branches específicas:

  * `staging`: faz merge **local** de `dev → staging`.
  * `prod`: faz merge **local** de `staging → prod`.

🟡 **Nota importante:**
Este merge é **apenas local**, ou seja, **não é feito push para o repositório remoto** até que toda a pipeline termine com sucesso.

🔍 **Justificação:**

* Evita que merges incompletos ou builds falhados contaminem as branches partilhadas.
* Garante que **apenas código validado por todos os testes e Quality Gates** é promovido.
* Implementa o conceito de *gated integration*, onde só código confiável avança.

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

* Separação clara entre testes unitários e de integração.
* Execução de **testes de mutação (PIT)** apenas sobre classes `model`, reduzindo o tempo de execução.
* Publicação de relatórios de **cobertura (JaCoCo)** e **mutação (PIT)** no Jenkins.

**Justificação:**
A combinação de **JaCoCo** e **PIT** fornece uma visão completa:

1. **JaCoCo → cobertura** (quantidade de código testado).
2. **PIT → eficácia** (força real dos testes).

---

### 🧱 **Stage 3 — Build & Packaging**

```bash
mvn -B -DskipTests package
```

* Compila o projeto e gera o artefacto `.jar`.
* O ficheiro é arquivado para reutilização nas fases seguintes.

**Justificação:**
Garante **reprodutibilidade**: o mesmo artefacto testado é o que será implantado.

---

### 🔬 **Stage 4 — Integration Tests + Quality Gate (JaCoCo ≥ 40%)**

Este estágio executa os **testes de integração** e, em seguida, aplica um **Quality Gate automático** com base na cobertura global dos testes.

```bash
mvn -B test -Dtest="*IntegrationTest"
mvn -B jacoco:report
```

Após gerar o relatório JaCoCo (`jacoco.csv`), a pipeline calcula automaticamente:

```bash
MISSED=$(awk -F, 'NR>1 {sum+=$4} END {print sum}' target/site/jacoco/jacoco.csv)
COVERED=$(awk -F, 'NR>1 {sum+=$5} END {print sum}' target/site/jacoco/jacoco.csv)
COVERAGE=$(awk "BEGIN { printf \"%.2f\", ($COVERED/($COVERED+$MISSED))*100 }")
```

E compara com o limiar definido:

```bash
if (( $(echo "$COVERAGE <= 40" | bc -l) )); then
  echo "❌ Quality Gate falhou"
  exit 1
else
  echo "✅ Quality Gate passou"
fi
```

✅ **Justificação e Observações:**

* Este *Quality Gate* foi introduzido no **final do estágio de Integration Tests**.
* O valor mínimo de **40%** foi definido **intencionalmente baixo**, apenas para **fins ilustrativos** — em projetos reais, o limiar seria geralmente **≥ 70–80%**.
* O objetivo é demonstrar **como métricas automáticas de qualidade podem ser integradas diretamente** na pipeline Jenkins, bloqueando a promoção de builds com cobertura insuficiente.

---

### 🚀 **Stage 5 — Deploy**

O deploy é feito via **Docker**, adaptando-se ao ambiente:

* `staging` → deploy local em container isolado.
* `prod` → deploy remoto na VM via SSH + Docker.

```bash
docker stop lms-app || true
docker rm lms-app || true
docker build -t lms-app:latest .
docker run -d --name lms-app -p 8080:8080 lms-app:latest
```

**Justificação:**
Docker garante **ambientes consistentes**, com rollback simples e integração direta com CI/CD.

---

### 🌐 **Stage 6 — E2E Tests**

Executa apenas em `prod`, com coleções **Postman (Newman)**.
Simula interações reais com a API, validando fluxos completos entre serviços.

---

### 📊 **Stage 7 — Report**

Publica relatórios de:

* **JaCoCo** → cobertura de código.
* **PIT Mutation Testing** → eficácia dos testes.

Ambos disponíveis visualmente na interface do Jenkins.

---

## 🧠 4. Pipeline Trigger Logic

A execução da pipeline segue a sequência:

1. **Trigger automático apenas em `dev`.**
   Sempre que há commit/merge em `dev`, a pipeline inicia automaticamente.
2. Se a pipeline de `dev` for bem-sucedida, **dispara automaticamente a pipeline de `staging`**.
3. Se a pipeline de `staging` também passar, **a pipeline de `prod` é iniciada automaticamente**.

**Justificação:**
Garante **entregas contínuas e controladas**, onde apenas código validado por todos os testes e gates é promovido.

---

## 🚧 5. Quality Gates

| Gate                 | Métrica                | Limiar                | Objetivo                              |
| -------------------- | ---------------------- | --------------------- | ------------------------------------- |
| ✅ Unit Tests         | Todos os testes passam | 100%                  | Garante estabilidade funcional        |
| ✅ Integration Tests  | Todos os testes passam | 100%                  | Verifica integração entre módulos     |
| ✅ Coverage (JaCoCo)  | **> 40%**              | Meramente ilustrativo | Demonstra validação automática mínima |
| ✅ Build success      | Sem erros              | —                     | Garante artefacto funcional           |
| ✅ Docker Deploy      | Sem falhas             | —                     | Garante ambiente consistente          |

🟡 Como já referido, o valor de **cobertura mínima (40%)** representa um **exemplo pedagógico**.
Em contextos reais, este valor seria **significativamente superior (70–80%)**, dependendo da política de qualidade da equipa.

---

## 🧩 6. Deployment Architecture

### 📦 Diagrama de Implantação da Solução

#### System-as-Is

![DiagramaDeImplantação](..\SystemAsIs\Level2\PhysicalView\PhysicalView.png)


#### Systsem-to-Be
![DiagramaDeImplantação](\Level2\PhysicalView\PhysicalView.jpg)


---

## 📈 7. Evidence of Test Quality Improvement

### 🔹 Quantitative Comparison

| Métrica                     | Projeto Base | Atual    | Diferença               |
| --------------------------- | ------------ | -------- | ----------------------- |
| Cobertura de Código         | 20.8%        | **46%**  | +25.2 p.p.              |
| Mutation Coverage (domínio) | 47%          | **64%**  | +17 p.p.                |
| Test Strength (domínio)     | 73%          | **81%**  | +8 p.p.                 |
| Classes de Domínio Testadas | 23           | **25**   | +2                      |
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

* Cobertura de mutação global: **+17 p.p. (47% → 64%)**.
* Test Strength: **+8 p.p. (73% → 81%)**.
* Classes de domínio testadas: **+2**.
* Indicador de maturidade de testes significativamente melhorado.

---

## 🧮 8. Critical Analysis on Pipeline Performance

| Fase          | Características                                                          | Limitações                  | Evolução                    |
| ------------- | ------------------------------------------------------------------------ | --------------------------- | --------------------------- |
| 🪶 Inicial    | Execução manual                                                          | Sem automação               | + Jenkins                   |
| 🧱 Intermédia | Unit tests + build                                                       | Sem promoção entre branches | + merges automáticos        |
| 🚀 Final      | CI/CD completo com Quality Gates, mutation testing e deploy automatizado | Sem perf tests ainda        | Entrega contínua controlada |

📊 **Resultado:**
O pipeline evoluiu de uma execução manual e desorganizada para uma **entrega contínua automatizada com métricas de qualidade objetivas**, integrando testes, cobertura e validações automáticas.

---

## 🧾 9. Conclusion

O sistema atinge hoje um nível de **maturidade CI/CD avançado**, caracterizado por:

* Automação total `dev → staging → prod`.
* Quality Gates (incluindo cobertura mínima automática).
* Melhorias comprovadas nos testes (Mutation Coverage: **47% → 64%**).
* Deploys automatizados e consistentes via Docker.
* Testes robustos e eficazes, refletidos num *Test Strength* de **81%**.

💡 **Em suma:**
A pipeline transformou um processo manual e instável numa **infraestrutura de integração contínua completa e confiável**, com métricas de qualidade objetivas e controladas.