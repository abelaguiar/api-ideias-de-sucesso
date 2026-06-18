# PRD-02 — Requisitos Funcionais

## Status: Aguardando validação

---

## RF01 — Cadastro de Usuário

**Descrição:** Um visitante pode criar uma conta na plataforma fornecendo seus dados básicos.

**Dados obrigatórios:**
- Nome completo
- E-mail (único na plataforma)
- Senha (mínimo 8 caracteres)

**Regras de negócio:**
- E-mail deve ser único; retornar erro 409 se já cadastrado
- Senha deve ser armazenada com hash (BCrypt)
- Validações de formato de e-mail e tamanho de campos

**Retorno de sucesso:** `201 Created` com os dados do usuário criado (sem a senha)

---

## RF02 — Autenticação (Login)

**Descrição:** Um usuário cadastrado pode autenticar-se e receber um token JWT para acessar rotas protegidas.

**Dados obrigatórios:**
- E-mail
- Senha

**Regras de negócio:**
- Credenciais incorretas retornam `401 Unauthorized`
- Token JWT com validade de 24 horas
- Token deve ser enviado no header `Authorization: Bearer <token>` nas requisições protegidas

**Retorno de sucesso:** `200 OK` com o token JWT e dados básicos do usuário

---

## RF03 — Cadastro de Ideia

**Descrição:** Um usuário autenticado pode registrar uma nova ideia.

**Dados obrigatórios:**
- Título (máx. 150 caracteres)
- Descrição (máx. 2000 caracteres)

**Regras de negócio:**
- Somente usuários autenticados podem criar ideias
- Cada ideia está associada ao usuário que a criou
- Ideia criada com contador de votos zerado

**Retorno de sucesso:** `201 Created` com os dados da ideia criada

---

## RF04 — Listagem de Ideias

**Descrição:** Qualquer usuário (autenticado ou não) pode listar as ideias cadastradas.

**Parâmetros opcionais:**
- Paginação: `page` (default 0) e `size` (default 10)
- Ordenação: `sort` — por data de criação (default) ou por votos

**Retorno de sucesso:** `200 OK` com lista paginada de ideias

---

## RF05 — Detalhe de uma Ideia

**Descrição:** Qualquer usuário pode consultar os detalhes de uma ideia específica.

**Retorno de sucesso:** `200 OK` com todos os dados da ideia
**Erro:** `404 Not Found` se a ideia não existir

---

## RF06 — Votar em uma Ideia

**Descrição:** Um usuário autenticado pode votar em uma ideia de outro usuário.

**Regras de negócio:**
- Somente usuários autenticados podem votar
- Um usuário pode votar apenas uma vez por ideia (idempotente: segunda chamada retorna erro)
- Um usuário **não pode votar na própria ideia**
- Voto não pode ser desfeito na v1.0
- O contador de votos da ideia é incrementado atomicamente

**Retorno de sucesso:** `200 OK` com total de votos atualizado
**Erros:**
- `400 Bad Request` — tentar votar na própria ideia
- `409 Conflict` — voto duplicado
- `404 Not Found` — ideia não encontrada

---

## RF07 — Ranking de Ideias Mais Votadas

**Descrição:** Endpoint público que retorna as ideias ordenadas por número de votos (decrescente).

**Parâmetros opcionais:**
- `limit` — quantidade de ideias no ranking (default 10, máx. 50)

**Retorno de sucesso:** `200 OK` com lista de ideias com posição no ranking, título, descrição, autor e total de votos

---

## RF08 — Ranking de Usuários Contribuintes

**Descrição:** Endpoint público que retorna os usuários que mais receberam votos em suas ideias.

**Critério de ranking:** soma total de votos recebidos em todas as ideias do usuário.

**Parâmetros opcionais:**
- `limit` — quantidade de usuários no ranking (default 10, máx. 50)

**Retorno de sucesso:** `200 OK` com lista de usuários com posição, nome, total de ideias cadastradas e total de votos recebidos

---

## RF09 — Remoção de Ideia

**Descrição:** Um usuário autenticado pode remover uma ideia que ele próprio criou.

**Regras de negócio:**
- Somente o dono da ideia pode removê-la
- Ao remover a ideia, todos os votos associados são removidos (cascade)

**Retorno de sucesso:** `204 No Content`
**Erros:**
- `403 Forbidden` — tentar remover ideia de outro usuário
- `404 Not Found` — ideia não encontrada

---

## Matriz de Permissões

| Endpoint                   | Anônimo | Autenticado |
|----------------------------|---------|-------------|
| POST /auth/register        | ✅      | ✅          |
| POST /auth/login           | ✅      | ✅          |
| GET /ideias                | ✅      | ✅          |
| GET /ideias/{id}           | ✅      | ✅          |
| POST /ideias               | ❌      | ✅          |
| DELETE /ideias/{id}        | ❌      | ✅ (dono)   |
| POST /ideias/{id}/votar    | ❌      | ✅          |
| GET /ideias/ranking        | ✅      | ✅          |
| GET /usuarios/ranking      | ✅      | ✅          |
