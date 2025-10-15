# 📋 Cheat Sheet - MySQL Docker + Spring Boot

## 🐳 Comandos Docker MySQL

### Criar container (se não existir)
```powershell
docker run -d --name mysql-psoft -e MYSQL_ROOT_PASSWORD=rootpassword -e MYSQL_DATABASE=psoft_g1 -p 3306:3306 mysql:8.0
```

### Ver containers a correr
```powershell
docker ps
```

### Ver todos os containers (incluindo parados)
```powershell
docker ps -a
```

### Iniciar container
```powershell
docker start mysql-psoft
```

### Parar container
```powershell
docker stop mysql-psoft
```

### Reiniciar container
```powershell
docker restart mysql-psoft
```

### Remover container (⚠️ perde dados!)
```powershell
docker rm -f mysql-psoft
```

### Ver logs do MySQL
```powershell
docker logs -f mysql-psoft
```

---

## 💾 MySQL Console

### Abrir MySQL console
```powershell
docker exec -it mysql-psoft mysql -u root -prootpassword psoft_g1
```

### Comandos SQL úteis (dentro do MySQL)
```sql
-- Ver base de dados atual
SELECT DATABASE();

-- Ver todas as bases de dados
SHOW DATABASES;

-- Mudar de base de dados
USE psoft_g1;

-- Ver todas as tabelas
SHOW TABLES;

-- Ver estrutura de uma tabela
DESCRIBE T_USER;
DESCRIBE T_AUTHOR;

-- Ver dados de uma tabela
SELECT * FROM T_USER;
SELECT * FROM T_AUTHOR;

-- Ver users com roles
SELECT u.username, u.name, u.enabled, r.role 
FROM T_USER u 
LEFT JOIN USER_ROLE r ON u.id = r.user_id;

-- Apagar todos os dados (cuidado!)
DELETE FROM USER_ROLE;
DELETE FROM T_USER;

-- Sair do MySQL
EXIT;
```

---

## ☕ Spring Boot App

### Compilar projeto
```bash
mvn clean compile
```

### Correr aplicação
```bash
mvn spring-boot:run
```

### Compilar + Correr
```bash
mvn clean spring-boot:run
```

### Parar aplicação
```
Ctrl + C
```

---

## 🔧 Configuração - Alternar entre H2 e MySQL

### Para usar H2 (desenvolvimento rápido)
````properties
# ===== OPÇÃO 1: H2 =====
spring.datasource.url=${DB_JPA_URL:jdbc:h2:file:./data/psoft-g1;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE}
spring.datasource.username=${DB_JPA_USERNAME:sa}
spring.datasource.password=${DB_JPA_PASSWORD:}
spring.datasource.driver-class-name=org.h2.Driver
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect
spring.h2.console.enabled=true

# ===== OPÇÃO 2: MySQL (COMENTAR) =====
#spring.datasource.url=...
#spring.datasource.username=root
#...
````

### Para usar MySQL
````properties
# ===== OPÇÃO 1: H2 (COMENTAR) =====
#spring.datasource.url=...

# ===== OPÇÃO 2: MySQL =====
spring.datasource.url=${DB_JPA_URL:jdbc:mysql://localhost:3306/psoft_g1?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC}
spring.datasource.username=${DB_JPA_USERNAME:root}
spring.datasource.password=${DB_JPA_PASSWORD:rootpassword}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
spring.h2.console.enabled=false
````

### Criar tabelas automaticamente (primeira vez)
````properties
# Descomenta esta linha:
spring.jpa.hibernate.ddl-auto=create
````

### Depois muda para update (não perder dados)
````properties
spring.jpa.hibernate.ddl-auto=update
````

---

## 🧪 Criar Utilizador de Teste

### Via SQL direto (MySQL console)
```sql
-- Password BCrypt para "password"
INSERT INTO T_USER (username, password, name, enabled, created_at) 
VALUES (
  'test@teste.com',
  '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
  'Test User',
  true,
  NOW()
);

INSERT INTO USER_ROLE (user_id, role) 
VALUES (
  (SELECT id FROM T_USER WHERE username = 'test@teste.com'),
  'READER'
);
```

### Via Postman (endpoint de registo)
```http
POST http://localhost:8080/api/public/register
Content-Type: application/json

{
  "username": "reader@teste.com",
  "password": "Read123!",
  "name": "Leitor Teste",
  "role": "READER"
}
```

---

## 🔐 Testar Login (Postman)

### Login
```http
POST http://localhost:8080/api/public/login
Content-Type: application/json

{
  "username": "test@teste.com",
  "password": "password"
}
```

### Usar token em requests
```http
GET http://localhost:8080/api/authors
Authorization: Bearer eyJhbGc...SEU_TOKEN_AQUI
```

---

## 🚀 Fluxo Completo (do zero)

```powershell
# 1. Criar/Iniciar MySQL
docker start mysql-psoft
# (ou criar se não existir: docker run -d --name mysql-psoft...)

# 2. Verificar se está a correr
docker ps

# 3. Primeira vez: Ativar criação de tabelas
# Edita application-jpa.properties:
# spring.jpa.hibernate.ddl-auto=create

# 4. Correr aplicação
mvn clean spring-boot:run

# 5. Criar utilizador de teste (MySQL console)
docker exec -it mysql-psoft mysql -u root -prootpassword psoft_g1
# ... executar INSERT de user

# 6. Testar login no Postman
# POST http://localhost:8080/api/public/login

# 7. Depois mudar ddl-auto para update
# spring.jpa.hibernate.ddl-auto=update
```

---

## ⚠️ Troubleshooting

### Container não inicia
```powershell
# Ver logs de erro
docker logs mysql-psoft

# Remover e recriar
docker rm -f mysql-psoft
docker run -d --name mysql-psoft -e MYSQL_ROOT_PASSWORD=rootpassword -e MYSQL_DATABASE=psoft_g1 -p 3306:3306 mysql:8.0
```

### Porta 3306 ocupada
```powershell
# Ver o que está a usar a porta
netstat -ano | findstr :3306

# Parar MySQL local (se instalado)
net stop MySQL80

# Ou usar outra porta no Docker
docker run -d --name mysql-psoft -e MYSQL_ROOT_PASSWORD=rootpassword -e MYSQL_DATABASE=psoft_g1 -p 3307:3306 mysql:8.0
# (depois ajustar URL: jdbc:mysql://localhost:3307/psoft_g1)
```

### Tabelas não criadas
```properties
# Força criação com:
spring.jpa.hibernate.ddl-auto=create
spring.jpa.show-sql=true
```

### Erro 401 no login
```sql
-- Verificar user existe e está enabled
SELECT username, enabled FROM T_USER WHERE username = 'test@teste.com';

-- Forçar enabled
UPDATE T_USER SET enabled = true WHERE username = 'test@teste.com';
```

---

## 📌 URLs Úteis

- **H2 Console**: http://localhost:8080/h2-console (quando usar H2)
- **Swagger UI**: http://localhost:8080/swagger-ui/index.html
- **API Docs**: http://localhost:8080/api-docs

