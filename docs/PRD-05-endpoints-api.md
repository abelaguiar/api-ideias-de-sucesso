# PRD-05 — Especificação de Endpoints da API

## Status: Aguardando validação

**Base URL:** `/api/v1`

---

## AUTH

### POST `/api/v1/auth/register`
Cadastra um novo usuário.

**Autenticação:** Não requerida

**Request Body:**
```json
{
  "nome": "Maria Silva",
  "email": "maria@email.com",
  "senha": "senha1234"
}
```

**Validações:**
- `nome`: obrigatório, 2–100 caracteres
- `email`: obrigatório, formato válido, máx. 150 caracteres
- `senha`: obrigatório, mínimo 8 caracteres

**Response `201 Created`:**
```json
{
  "id": "uuid",
  "nome": "Maria Silva",
  "email": "maria@email.com",
  "criadoEm": "2026-06-17T10:00:00Z"
}
```

**Erros:** `409 Conflict` (e-mail já cadastrado), `422 Unprocessable Entity` (validação)

---

### POST `/api/v1/auth/login`
Autentica um usuário e retorna o JWT.

**Autenticação:** Não requerida

**Request Body:**
```json
{
  "email": "maria@email.com",
  "senha": "senha1234"
}
```

**Response `200 OK`:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tipo": "Bearer",
  "expiracao": "2026-06-18T10:00:00Z",
  "usuario": {
    "id": "uuid",
    "nome": "Maria Silva",
    "email": "maria@email.com"
  }
}
```

**Erros:** `401 Unauthorized` (credenciais inválidas)

---

## IDEIAS

### POST `/api/v1/ideias`
Cria uma nova ideia.

**Autenticação:** JWT requerido

**Request Body:**
```json
{
  "titulo": "App de carona para pets",
  "descricao": "Plataforma para conectar tutores que precisam levar pets ao veterinário..."
}
```

**Validações:**
- `titulo`: obrigatório, 5–150 caracteres
- `descricao`: obrigatório, 20–2000 caracteres

**Response `201 Created`:**
```json
{
  "id": "uuid",
  "titulo": "App de carona para pets",
  "descricao": "Plataforma para conectar...",
  "autor": {
    "id": "uuid",
    "nome": "Maria Silva"
  },
  "totalVotos": 0,
  "criadoEm": "2026-06-17T10:00:00Z"
}
```

---

### GET `/api/v1/ideias`
Lista ideias com paginação.

**Autenticação:** Não requerida

**Query Params:**
| Param  | Tipo    | Default | Descrição                              |
|--------|---------|---------|----------------------------------------|
| `page` | Integer | `0`     | Número da página (0-based)             |
| `size` | Integer | `10`    | Itens por página (máx. 50)             |
| `sort` | String  | `criadoEm,desc` | `criadoEm,desc` \| `totalVotos,desc` |

**Response `200 OK`:**
```json
{
  "content": [ { ...IdeiaResponse } ],
  "page": 0,
  "size": 10,
  "totalElements": 42,
  "totalPages": 5
}
```

---

### GET `/api/v1/ideias/{id}`
Retorna detalhes de uma ideia específica.

**Autenticação:** Não requerida

**Response `200 OK`:**
```json
{
  "id": "uuid",
  "titulo": "App de carona para pets",
  "descricao": "...",
  "autor": { "id": "uuid", "nome": "Maria Silva" },
  "totalVotos": 17,
  "criadoEm": "2026-06-17T10:00:00Z"
}
```

**Erros:** `404 Not Found`

---

### DELETE `/api/v1/ideias/{id}`
Remove uma ideia (somente o dono).

**Autenticação:** JWT requerido

**Response:** `204 No Content`

**Erros:** `403 Forbidden`, `404 Not Found`

---

### POST `/api/v1/ideias/{id}/votar`
Registra o voto do usuário autenticado na ideia.

**Autenticação:** JWT requerido

**Response `200 OK`:**
```json
{
  "ideiaId": "uuid",
  "totalVotos": 18,
  "mensagem": "Voto registrado com sucesso"
}
```

**Erros:**
- `400 Bad Request` — usuário tentando votar na própria ideia
- `404 Not Found` — ideia não encontrada
- `409 Conflict` — voto duplicado

---

## RANKING

### GET `/api/v1/ranking/ideias`
Retorna as ideias mais votadas.

**Autenticação:** Não requerida

**Query Params:**
| Param   | Tipo    | Default | Descrição              |
|---------|---------|---------|------------------------|
| `limit` | Integer | `10`    | Itens retornados (máx. 50) |

**Response `200 OK`:**
```json
[
  {
    "posicao": 1,
    "id": "uuid",
    "titulo": "App de carona para pets",
    "autor": { "id": "uuid", "nome": "Maria Silva" },
    "totalVotos": 42
  }
]
```

---

### GET `/api/v1/ranking/usuarios`
Retorna os usuários que mais receberam votos.

**Autenticação:** Não requerida

**Query Params:**
| Param   | Tipo    | Default | Descrição              |
|---------|---------|---------|------------------------|
| `limit` | Integer | `10`    | Itens retornados (máx. 50) |

**Response `200 OK`:**
```json
[
  {
    "posicao": 1,
    "id": "uuid",
    "nome": "Maria Silva",
    "totalIdeias": 5,
    "totalVotosRecebidos": 87
  }
]
```

---

## Envelope de Erro Padrão

Todos os erros seguem o formato:

```json
{
  "timestamp": "2026-06-17T10:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Ideia com id 'uuid' não encontrada",
  "path": "/api/v1/ideias/uuid"
}
```

---

## Resumo dos Endpoints

| Método | Path                          | Auth | Descrição                        |
|--------|-------------------------------|------|----------------------------------|
| POST   | /auth/register                | ❌   | Cadastro de usuário              |
| POST   | /auth/login                   | ❌   | Login e geração de token         |
| POST   | /ideias                       | ✅   | Criar ideia                      |
| GET    | /ideias                       | ❌   | Listar ideias paginadas          |
| GET    | /ideias/{id}                  | ❌   | Detalhe de uma ideia             |
| DELETE | /ideias/{id}                  | ✅   | Remover ideia (dono)             |
| POST   | /ideias/{id}/votar            | ✅   | Votar em uma ideia               |
| GET    | /ranking/ideias               | ❌   | Top ideias mais votadas          |
| GET    | /ranking/usuarios             | ❌   | Top usuários contribuintes       |
