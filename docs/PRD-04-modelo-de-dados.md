# PRD-04 — Modelo de Dados

## Status: Aguardando validação

---

## 1. Diagrama Entidade-Relacionamento

```
┌──────────────────────┐         ┌──────────────────────┐
│       USUARIO        │         │        IDEIA          │
├──────────────────────┤         ├──────────────────────┤
│ id (UUID) PK         │◄────────│ id (UUID) PK          │
│ nome (VARCHAR 100)   │  1   N  │ titulo (VARCHAR 150)  │
│ email (VARCHAR 150)  │         │ descricao (TEXT)       │
│ senha_hash (VARCHAR) │         │ usuario_id (UUID) FK  │
│ criado_em (TIMESTAMP)│         │ total_votos (INT)     │
│ atualizado_em        │         │ criado_em (TIMESTAMP) │
└──────────────────────┘         │ atualizado_em         │
           │                     └──────────────────────┘
           │                                │
           │                                │
           │         ┌──────────────────────┐
           │         │        VOTO           │
           │         ├──────────────────────┤
           └────────►│ id (UUID) PK          │
              N   N  │ usuario_id (UUID) FK  │◄─────┘
                     │ ideia_id (UUID) FK    │
                     │ criado_em (TIMESTAMP) │
                     └──────────────────────┘
```

---

## 2. Tabela: `usuarios`

| Coluna          | Tipo           | Nulo | Padrão           | Descrição                        |
|-----------------|----------------|------|------------------|----------------------------------|
| `id`            | UUID           | NÃO  | `gen_random_uuid()` | Chave primária                |
| `nome`          | VARCHAR(100)   | NÃO  | —                | Nome completo do usuário         |
| `email`         | VARCHAR(150)   | NÃO  | —                | E-mail único (índice UNIQUE)     |
| `senha_hash`    | VARCHAR(255)   | NÃO  | —                | Senha com hash BCrypt            |
| `criado_em`     | TIMESTAMP      | NÃO  | `NOW()`          | Data de criação do registro      |
| `atualizado_em` | TIMESTAMP      | NÃO  | `NOW()`          | Última atualização do registro   |

**Constraints:**
- `PK: usuarios_pkey` → `id`
- `UQ: usuarios_email_key` → `email`

---

## 3. Tabela: `ideias`

| Coluna          | Tipo           | Nulo | Padrão           | Descrição                        |
|-----------------|----------------|------|------------------|----------------------------------|
| `id`            | UUID           | NÃO  | `gen_random_uuid()` | Chave primária                |
| `titulo`        | VARCHAR(150)   | NÃO  | —                | Título da ideia                  |
| `descricao`     | TEXT           | NÃO  | —                | Descrição detalhada da ideia     |
| `usuario_id`    | UUID           | NÃO  | —                | FK para `usuarios.id`            |
| `total_votos`   | INTEGER        | NÃO  | `0`              | Contador desnormalizado de votos |
| `criado_em`     | TIMESTAMP      | NÃO  | `NOW()`          | Data de criação do registro      |
| `atualizado_em` | TIMESTAMP      | NÃO  | `NOW()`          | Última atualização do registro   |

**Constraints:**
- `PK: ideias_pkey` → `id`
- `FK: ideias_usuario_id_fkey` → `usuarios.id` ON DELETE CASCADE

**Índices:**
- `idx_ideias_total_votos` → `total_votos DESC` (para ranking)
- `idx_ideias_usuario_id` → `usuario_id` (para queries por autor)

> **Nota de design:** `total_votos` é um campo desnormalizado mantido sincronizado com a tabela `votos`. Isso evita COUNT em queries de ranking, melhorando performance. A consistência é garantida na camada de serviço dentro de uma transação.

---

## 4. Tabela: `votos`

| Coluna          | Tipo           | Nulo | Padrão           | Descrição                        |
|-----------------|----------------|------|------------------|----------------------------------|
| `id`            | UUID           | NÃO  | `gen_random_uuid()` | Chave primária                |
| `usuario_id`    | UUID           | NÃO  | —                | FK para `usuarios.id` (votante)  |
| `ideia_id`      | UUID           | NÃO  | —                | FK para `ideias.id`              |
| `criado_em`     | TIMESTAMP      | NÃO  | `NOW()`          | Data do voto                     |

**Constraints:**
- `PK: votos_pkey` → `id`
- `FK: votos_usuario_id_fkey` → `usuarios.id` ON DELETE CASCADE
- `FK: votos_ideia_id_fkey` → `ideias.id` ON DELETE CASCADE
- `UQ: votos_usuario_ideia_key` → `(usuario_id, ideia_id)` — impede voto duplicado no banco

**Índices:**
- `idx_votos_usuario_id` → `usuario_id`
- `idx_votos_ideia_id` → `ideia_id`

---

## 5. Migrations (Flyway)

As migrations serão gerenciadas pelo **Flyway**, garantindo evolução controlada do schema.

```
src/main/resources/db/migration/
├── V1__create_usuarios.sql
├── V2__create_ideias.sql
└── V3__create_votos.sql
```

Configuração no `application.yml`:
```yaml
spring:
  flyway:
    enabled: true
    locations: classpath:db/migration
```

---

## 6. Query de Ranking — Usuários Contribuintes

```sql
SELECT
    u.id,
    u.nome,
    COUNT(DISTINCT i.id) AS total_ideias,
    COALESCE(SUM(i.total_votos), 0) AS total_votos_recebidos
FROM usuarios u
LEFT JOIN ideias i ON i.usuario_id = u.id
GROUP BY u.id, u.nome
ORDER BY total_votos_recebidos DESC
LIMIT :limit;
```
