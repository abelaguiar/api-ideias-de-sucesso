# PRD-07 — Docker e Infraestrutura

## Status: Aguardando validação

---

## 1. Visão Geral

A aplicação é totalmente containerizada. Com apenas `docker compose up`, o ambiente completo (banco de dados + aplicação) sobe sem nenhuma dependência local além do Docker.

---

## 2. Dockerfile

Estratégia: **multi-stage build** para imagem final mínima.

```dockerfile
# Estágio 1: Build
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN ./mvnw package -DskipTests

# Estágio 2: Runtime
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

**Resultado:** imagem final com apenas o JRE (sem Maven, sem código-fonte), ~200MB.

---

## 3. docker-compose.yml

```yaml
version: '3.9'

services:
  db:
    image: postgres:16-alpine
    container_name: ideias-db
    environment:
      POSTGRES_DB: ideiasdesucesso
      POSTGRES_USER: ${DB_USER:-ideias}
      POSTGRES_PASSWORD: ${DB_PASSWORD:-ideias123}
    volumes:
      - postgres_data:/var/lib/postgresql/data
    ports:
      - "5432:5432"
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U ${DB_USER:-ideias}"]
      interval: 10s
      timeout: 5s
      retries: 5

  app:
    build: .
    container_name: ideias-app
    depends_on:
      db:
        condition: service_healthy
    environment:
      SPRING_PROFILES_ACTIVE: docker
      SPRING_DATASOURCE_URL: jdbc:postgresql://db:5432/ideiasdesucesso
      SPRING_DATASOURCE_USERNAME: ${DB_USER:-ideias}
      SPRING_DATASOURCE_PASSWORD: ${DB_PASSWORD:-ideias123}
      JWT_SECRET: ${JWT_SECRET:-mude-este-secret-em-producao}
    ports:
      - "8080:8080"
    restart: on-failure

volumes:
  postgres_data:
```

---

## 4. Variáveis de Ambiente

| Variável                    | Obrigatória | Default (dev)                   | Descrição                        |
|-----------------------------|-------------|----------------------------------|----------------------------------|
| `DB_USER`                   | Não         | `ideias`                         | Usuário do PostgreSQL            |
| `DB_PASSWORD`               | Não         | `ideias123`                      | Senha do PostgreSQL              |
| `JWT_SECRET`                | **Sim** (prod) | `mude-este-secret-em-producao` | Secret para assinatura JWT       |
| `SPRING_PROFILES_ACTIVE`    | Não         | (nenhum)                         | Ativa perfil docker em container |

---

## 5. Comandos de Operação

```bash
# Subir tudo em background
docker compose up -d

# Ver logs da aplicação
docker compose logs -f app

# Parar tudo
docker compose down

# Parar e remover volumes (limpa banco)
docker compose down -v

# Rebuild forçado da imagem
docker compose up -d --build

# Acessar banco via psql
docker compose exec db psql -U ideias -d ideiasdesucesso
```

---

## 6. URLs Após Subir

| Serviço          | URL                                     |
|------------------|-----------------------------------------|
| API              | `http://localhost:8080/api/v1`          |
| Swagger UI       | `http://localhost:8080/swagger-ui.html` |
| OpenAPI JSON     | `http://localhost:8080/v3/api-docs`     |
| PostgreSQL       | `localhost:5432` (usuário: ideias)      |

---

## 7. Health Check da Aplicação

Spring Boot Actuator exposto em `/actuator/health` (somente leitura, sem auth):

```json
{
  "status": "UP",
  "components": {
    "db": { "status": "UP" },
    "diskSpace": { "status": "UP" }
  }
}
```

Configuração no `application.yml`:
```yaml
management:
  endpoints:
    web:
      exposure:
        include: health
  endpoint:
    health:
      show-details: when-authorized
```

---

## 8. Diagrama de Containers

```
┌─────────────────────────────────────────────────┐
│                  Docker Network                  │
│                                                 │
│  ┌─────────────────┐    ┌─────────────────────┐ │
│  │   ideias-app    │    │     ideias-db        │ │
│  │ (Spring Boot)   │───►│   (PostgreSQL 16)    │ │
│  │   port: 8080    │    │   port: 5432         │ │
│  └────────┬────────┘    └─────────────────────┘ │
│           │                                      │
└───────────┼──────────────────────────────────────┘
            │ (exposto ao host)
     localhost:8080
```
