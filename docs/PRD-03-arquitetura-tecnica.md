# PRD-03 — Arquitetura Técnica

## Status: Aguardando validação

---

## 1. Visão Geral da Arquitetura

A aplicação segue o padrão **Layered Architecture** (Arquitetura em Camadas) com separação clara de responsabilidades:

```
┌─────────────────────────────────────────┐
│              Cliente HTTP               │
└──────────────────┬──────────────────────┘
                   │
┌──────────────────▼──────────────────────┐
│         Controller Layer                │
│   (REST endpoints, validação de input)  │
└──────────────────┬──────────────────────┘
                   │
┌──────────────────▼──────────────────────┐
│          Service Layer                  │
│   (regras de negócio, orquestração)     │
└──────────────────┬──────────────────────┘
                   │
┌──────────────────▼──────────────────────┐
│         Repository Layer                │
│   (Spring Data JPA, queries)            │
└──────────────────┬──────────────────────┘
                   │
┌──────────────────▼──────────────────────┐
│            PostgreSQL                   │
└─────────────────────────────────────────┘
```

---

## 2. Estrutura de Pacotes

```
ideias-de-sucesso/
├── src/
│   ├── main/
│   │   ├── java/com/ideiasdesucesso/
│   │   │   ├── IdeiasApplication.java
│   │   │   ├── config/
│   │   │   │   ├── SecurityConfig.java
│   │   │   │   ├── OpenApiConfig.java
│   │   │   │   └── JwtConfig.java
│   │   │   ├── controller/
│   │   │   │   ├── AuthController.java
│   │   │   │   ├── IdeiaController.java
│   │   │   │   └── RankingController.java
│   │   │   ├── service/
│   │   │   │   ├── AuthService.java
│   │   │   │   ├── IdeiaService.java
│   │   │   │   ├── VotoService.java
│   │   │   │   └── RankingService.java
│   │   │   ├── repository/
│   │   │   │   ├── UsuarioRepository.java
│   │   │   │   ├── IdeiaRepository.java
│   │   │   │   └── VotoRepository.java
│   │   │   ├── model/
│   │   │   │   ├── Usuario.java
│   │   │   │   ├── Ideia.java
│   │   │   │   └── Voto.java
│   │   │   ├── dto/
│   │   │   │   ├── request/
│   │   │   │   │   ├── CadastroUsuarioRequest.java
│   │   │   │   │   ├── LoginRequest.java
│   │   │   │   │   └── CriarIdeiaRequest.java
│   │   │   │   └── response/
│   │   │   │       ├── UsuarioResponse.java
│   │   │   │       ├── TokenResponse.java
│   │   │   │       ├── IdeiaResponse.java
│   │   │   │       ├── RankingIdeiaResponse.java
│   │   │   │       └── RankingUsuarioResponse.java
│   │   │   ├── security/
│   │   │   │   ├── JwtTokenProvider.java
│   │   │   │   ├── JwtAuthenticationFilter.java
│   │   │   │   └── UserDetailsServiceImpl.java
│   │   │   └── exception/
│   │   │       ├── GlobalExceptionHandler.java
│   │   │       ├── ResourceNotFoundException.java
│   │   │       ├── DuplicateVoteException.java
│   │   │       ├── SelfVoteException.java
│   │   │       └── EmailAlreadyExistsException.java
│   │   └── resources/
│   │       ├── application.yml
│   │       └── application-docker.yml
│   └── test/
│       └── java/com/ideiasdesucesso/
│           ├── unit/
│           │   ├── service/
│           │   └── security/
│           └── integration/
│               ├── controller/
│               └── repository/
├── docs/
├── Dockerfile
├── docker-compose.yml
└── pom.xml
```

---

## 3. Segurança

### Autenticação JWT
- Algoritmo: `HS256` (HMAC-SHA256)
- Payload do token: `sub` (userId), `email`, `iat`, `exp`
- Expiração: 24 horas (configurável via propriedade)
- Secret: variável de ambiente `JWT_SECRET`

### Spring Security
- Rotas públicas: `POST /auth/**`, `GET /ideias/**`, `GET /*/ranking`, `GET /swagger-ui/**`, `GET /v3/api-docs/**`
- Rotas protegidas: todas as demais
- CSRF desabilitado (API stateless)
- CORS configurável via properties

---

## 4. Tratamento de Erros

Todos os erros retornam um envelope padrão:

```json
{
  "timestamp": "2026-06-17T10:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Descrição do erro",
  "path": "/ideias/123/votar"
}
```

| Exceção                     | HTTP Status |
|-----------------------------|-------------|
| ResourceNotFoundException   | 404         |
| DuplicateVoteException      | 409         |
| SelfVoteException           | 400         |
| EmailAlreadyExistsException | 409         |
| MethodArgumentNotValid      | 422         |
| AuthenticationException     | 401         |
| AccessDeniedException       | 403         |

---

## 5. Configuração da Aplicação

```yaml
# application.yml (valores default — sobrescritos via env vars ou application-docker.yml)
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/ideiasdesucesso
    username: postgres
    password: postgres
  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false

jwt:
  secret: ${JWT_SECRET:changeme-local-dev-secret}
  expiration: 86400000  # 24h em ms

springdoc:
  swagger-ui:
    path: /swagger-ui.html
```

---

## 6. Versionamento da API

- Base path: `/api/v1`
- Todos os endpoints seguem o prefixo `/api/v1/...`

---

## 7. Decisões Técnicas Relevantes

| Decisão                              | Alternativas consideradas        | Justificativa                                     |
|--------------------------------------|----------------------------------|---------------------------------------------------|
| JWT stateless                        | Session + Redis                  | Simplicidade, sem estado no servidor              |
| BCrypt para senhas                   | Argon2                           | Suporte nativo Spring Security, custo configurável|
| Testcontainers para integração       | H2 in-memory                     | Testes contra banco real, evita divergências      |
| PostgreSQL                           | MySQL, H2                        | Suporte a constraints fortes, melhor para ranking |
| Spring Data JPA (sem Querydsl)       | JOOQ, MyBatis                    | Suficiente para queries do domínio atual          |
