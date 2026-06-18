# Ideias de Sucesso

API REST para cadastro, compartilhamento e votação de ideias, com rankings de ideias mais votadas e de usuários que mais contribuíram.

Construída com **Java 21 + Spring Boot 3**, autenticação **JWT**, persistência em **PostgreSQL** via **Flyway**, documentação **Swagger/OpenAPI** e testes **unitários + integração (Testcontainers)**.

---

## Subir com Docker (recomendado)

Requer apenas Docker e Docker Compose instalados.

```bash
docker compose up -d --build
```

A aplicação sobe junto com o PostgreSQL. Após iniciar:

| Recurso        | URL                                     |
|----------------|-----------------------------------------|
| API            | http://localhost:8080/api/v1            |
| Swagger UI     | http://localhost:8080/swagger-ui.html   |
| OpenAPI JSON   | http://localhost:8080/v3/api-docs       |
| Health         | http://localhost:8080/actuator/health   |

Parar:

```bash
docker compose down        # mantém os dados
docker compose down -v     # remove também o volume do banco
```

---

## Desenvolvimento local

Requer JDK 21 e um PostgreSQL acessível (ou suba apenas o banco via `docker compose up -d db`).

```bash
./mvnw spring-boot:run
```

Variáveis de ambiente relevantes (com defaults para dev):

| Variável                     | Default                                      |
|------------------------------|----------------------------------------------|
| `SPRING_DATASOURCE_URL`      | `jdbc:postgresql://localhost:5432/ideiasdesucesso` |
| `SPRING_DATASOURCE_USERNAME` | `ideias`                                     |
| `SPRING_DATASOURCE_PASSWORD` | `ideias123`                                  |
| `JWT_SECRET`                 | secret de dev (troque em produção)           |
| `JWT_EXPIRATION`             | `86400000` (24h em ms)                       |

---

## Testes

```bash
# Apenas unitários (rápido, sem Docker)
./mvnw test

# Tudo: unitários + integração (Testcontainers, requer Docker) + cobertura
./mvnw verify
```

Relatório de cobertura (JaCoCo): `target/site/jacoco/index.html`.
A build exige **cobertura mínima de 80%** no pacote `service`.

> **Nota sobre Docker em ambientes especiais:** se o daemon do Docker exigir uma versão
> mínima de API mais nova, sobrescreva com `-Ddocker.api.version=1.43` (ou a versão adequada).

---

## Endpoints principais

| Método | Path                          | Auth | Descrição                   |
|--------|-------------------------------|------|-----------------------------|
| POST   | `/api/v1/auth/register`       | ❌   | Cadastro de usuário         |
| POST   | `/api/v1/auth/login`          | ❌   | Login (retorna JWT)         |
| POST   | `/api/v1/ideias`              | ✅   | Criar ideia                 |
| GET    | `/api/v1/ideias`              | ❌   | Listar ideias (paginado)    |
| GET    | `/api/v1/ideias/{id}`         | ❌   | Detalhe de uma ideia        |
| DELETE | `/api/v1/ideias/{id}`         | ✅   | Remover ideia (dono)        |
| POST   | `/api/v1/ideias/{id}/votar`   | ✅   | Votar em uma ideia          |
| GET    | `/api/v1/ranking/ideias`      | ❌   | Ranking de ideias votadas   |
| GET    | `/api/v1/ranking/usuarios`    | ❌   | Ranking de contribuintes    |

Para rotas autenticadas, envie o header `Authorization: Bearer <token>`.

### Exemplo de fluxo

```bash
# 1. Cadastrar
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"nome":"Maria","email":"maria@email.com","senha":"senha1234"}'

# 2. Login (copie o token retornado)
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"maria@email.com","senha":"senha1234"}' | jq -r .token)

# 3. Criar uma ideia
curl -X POST http://localhost:8080/api/v1/ideias \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"titulo":"App de carona para pets","descricao":"Plataforma para conectar tutores e cuidadores."}'

# 4. Ver ranking
curl http://localhost:8080/api/v1/ranking/ideias
```

---

## Documentação de planejamento

Os PRDs com todo o planejamento estão em [`docs/`](docs/README.md).

## Arquitetura

Arquitetura em camadas: `controller` → `service` → `repository` → PostgreSQL.
Detalhes em [`docs/PRD-03-arquitetura-tecnica.md`](docs/PRD-03-arquitetura-tecnica.md).
