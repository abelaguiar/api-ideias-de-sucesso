# PRD-01 — Visão Geral do Projeto

## Identificação

| Campo        | Valor                       |
|--------------|-----------------------------|
| Projeto      | Ideias de Sucesso           |
| Versão       | 1.0.0                       |
| Autor        | Abel Aguiar                 |
| Data         | 2026-06-17                  |
| Status       | Aguardando validação        |

---

## 1. Objetivo

Desenvolver uma API REST para cadastro, compartilhamento e votação de ideias. A plataforma permite que usuários registrem ideias, votem nas ideias de outros usuários e acompanhem rankings tanto de ideias mais votadas quanto de usuários que mais contribuíram com a comunidade.

---

## 2. Escopo

### Inclui
- Cadastro e autenticação de usuários via JWT
- CRUD de ideias (criação, leitura, atualização e remoção)
- Sistema de votos (um voto por usuário por ideia)
- Endpoint de ranking de ideias mais votadas
- Endpoint de ranking de usuários mais contribuintes
- Documentação interativa via Swagger/OpenAPI
- Execução containerizada via Docker e Docker Compose
- Testes unitários e de integração

### Não inclui (fora de escopo v1.0)
- Interface web ou mobile
- Comentários em ideias
- Categorias ou tags para ideias
- Notificações por e-mail
- Administração de usuários (painel admin)

---

## 3. Stakeholders

| Papel            | Responsabilidade                            |
|------------------|---------------------------------------------|
| Desenvolvedor    | Implementação, testes e documentação        |
| Usuário final    | Consumidor da API via client HTTP ou UI     |

---

## 4. Stack Tecnológica

| Componente        | Tecnologia                        | Justificativa                                      |
|-------------------|-----------------------------------|----------------------------------------------------|
| Linguagem         | Java 21                           | LTS atual, suporte a Records e Virtual Threads     |
| Framework         | Spring Boot 3.x                   | Ecossistema maduro, convenção sobre configuração   |
| Segurança         | Spring Security + JWT             | Autenticação stateless, padrão de mercado          |
| Persistência      | Spring Data JPA + Hibernate       | Abstração de ORM consolidada                       |
| Banco de dados    | PostgreSQL 16                     | Robusto, open source, suporte a constraints        |
| Documentação      | SpringDoc OpenAPI 3 (Swagger UI)  | Geração automática de docs a partir das anotações  |
| Build             | Maven                             | Gerenciamento de dependências e ciclo de build     |
| Containerização   | Docker + Docker Compose           | Portabilidade e reprodutibilidade do ambiente      |
| Testes            | JUnit 5 + Mockito + Testcontainers| Testes unitários e de integração com DB real       |

---

## 5. Critérios de Aceite (nível projeto)

- [ ] API responde corretamente a todos os endpoints documentados
- [ ] Autenticação JWT protege rotas privadas
- [ ] Sistema de votos impede duplicidade (um usuário, um voto por ideia)
- [ ] Rankings retornam dados corretos e paginados
- [ ] Cobertura de testes ≥ 80% nas camadas de serviço
- [ ] Aplicação sobe com `docker compose up` sem intervenção manual
- [ ] Swagger UI acessível em `/swagger-ui.html`

---

## 6. Documentos Relacionados

- [PRD-02 — Requisitos Funcionais](PRD-02-requisitos-funcionais.md)
- [PRD-03 — Arquitetura Técnica](PRD-03-arquitetura-tecnica.md)
- [PRD-04 — Modelo de Dados](PRD-04-modelo-de-dados.md)
- [PRD-05 — Especificação de Endpoints](PRD-05-endpoints-api.md)
- [PRD-06 — Estratégia de Testes](PRD-06-estrategia-testes.md)
- [PRD-07 — Docker e Infraestrutura](PRD-07-docker-infraestrutura.md)
