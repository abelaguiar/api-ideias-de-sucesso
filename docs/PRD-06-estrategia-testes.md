# PRD-06 — Estratégia de Testes

## Status: Aguardando validação

---

## 1. Objetivos

- Garantir que regras de negócio críticas (votação, ranking, autenticação) estão corretas
- Cobrir cenários de sucesso e de erro para todos os endpoints
- Evitar regressões futuras
- Cobertura mínima de **80%** nas camadas `service` e `controller`

---

## 2. Pirâmide de Testes

```
          ┌──────────┐
          │   E2E    │  (fora de escopo v1.0)
         ┌┴──────────┴┐
         │ Integração │  ~30% dos testes
        ┌┴────────────┴┐
        │   Unitários  │  ~70% dos testes
        └──────────────┘
```

---

## 3. Testes Unitários

**Ferramentas:** JUnit 5, Mockito

**Escopo:** Camadas `Service` isoladas com mocks dos repositórios.

### IdeiaServiceTest
| Cenário                                            | Resultado esperado              |
|----------------------------------------------------|---------------------------------|
| Criar ideia com dados válidos                      | Retorna IdeiaResponse populado  |
| Criar ideia com usuário inexistente                | Lança ResourceNotFoundException |
| Votar em ideia existente e válida                  | Incrementa totalVotos           |
| Votar na própria ideia                             | Lança SelfVoteException         |
| Votar duas vezes na mesma ideia                    | Lança DuplicateVoteException    |
| Votar em ideia inexistente                         | Lança ResourceNotFoundException |
| Remover ideia como dono                            | Executa sem erros               |
| Remover ideia de outro usuário                     | Lança AccessDeniedException     |

### AuthServiceTest
| Cenário                                            | Resultado esperado              |
|----------------------------------------------------|---------------------------------|
| Cadastrar usuário com dados válidos                | Retorna UsuarioResponse         |
| Cadastrar com e-mail duplicado                     | Lança EmailAlreadyExistsException|
| Login com credenciais válidas                      | Retorna TokenResponse com JWT   |
| Login com senha incorreta                          | Lança AuthenticationException   |
| Login com e-mail inexistente                       | Lança AuthenticationException   |

### RankingServiceTest
| Cenário                                            | Resultado esperado              |
|----------------------------------------------------|---------------------------------|
| Ranking de ideias com `limit=5`                    | Retorna lista com 5 itens       |
| Ranking com nenhuma ideia cadastrada               | Retorna lista vazia             |
| Ranking de usuários ordenado por votos recebidos   | Posição 1 tem maior soma        |

### JwtTokenProviderTest
| Cenário                                            | Resultado esperado              |
|----------------------------------------------------|---------------------------------|
| Gerar token para usuário válido                    | Token não nulo e não vazio      |
| Extrair email do token gerado                      | Email correto                   |
| Validar token expirado                             | Retorna false                   |
| Validar token com secret incorreto                 | Retorna false                   |

---

## 4. Testes de Integração

**Ferramentas:** JUnit 5, Spring Boot Test, MockMvc, Testcontainers (PostgreSQL)

**Estratégia:**
- Cada teste sobe o contexto Spring completo com banco PostgreSQL real (via Testcontainers)
- Banco é resetado entre classes de teste via `@Transactional` ou limpeza explícita
- Não são usados H2 ou mocks de repositório — banco real garante que constraints e queries estão corretas

### AuthControllerIT
| Cenário                                            | HTTP esperado   |
|----------------------------------------------------|-----------------|
| POST /register com dados válidos                   | 201             |
| POST /register com e-mail duplicado                | 409             |
| POST /register com campos inválidos                | 422             |
| POST /login com credenciais corretas               | 200 + token     |
| POST /login com senha errada                       | 401             |

### IdeiaControllerIT
| Cenário                                            | HTTP esperado   |
|----------------------------------------------------|-----------------|
| POST /ideias autenticado com dados válidos         | 201             |
| POST /ideias sem autenticação                      | 401             |
| GET /ideias (paginação default)                    | 200             |
| GET /ideias/{id} existente                         | 200             |
| GET /ideias/{id} inexistente                       | 404             |
| POST /ideias/{id}/votar (voto válido)              | 200             |
| POST /ideias/{id}/votar (própria ideia)            | 400             |
| POST /ideias/{id}/votar (duplicado)                | 409             |
| DELETE /ideias/{id} como dono                      | 204             |
| DELETE /ideias/{id} como outro usuário             | 403             |

### RankingControllerIT
| Cenário                                            | HTTP esperado   |
|----------------------------------------------------|-----------------|
| GET /ranking/ideias com dados                      | 200 + lista     |
| GET /ranking/ideias com limit customizado          | 200 + lista c/ limit itens |
| GET /ranking/usuarios com dados                    | 200 + lista     |

---

## 5. Configuração Testcontainers

```java
@SpringBootTest(webEnvironment = RANDOM_PORT)
@Testcontainers
class BaseIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
        .withDatabaseName("ideias_test")
        .withUsername("test")
        .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }
}
```

---

## 6. Configuração de Cobertura (JaCoCo)

```xml
<plugin>
    <groupId>org.jacoco</groupId>
    <artifactId>jacoco-maven-plugin</artifactId>
    <configuration>
        <rules>
            <rule>
                <element>PACKAGE</element>
                <includes>
                    <include>com/ideiasdesucesso/service/**</include>
                    <include>com/ideiasdesucesso/controller/**</include>
                </includes>
                <limits>
                    <limit>
                        <counter>LINE</counter>
                        <minimum>0.80</minimum>
                    </limit>
                </limits>
            </rule>
        </rules>
    </configuration>
</plugin>
```

---

## 7. Execução dos Testes

```bash
# Apenas unitários (rápido, sem Docker)
./mvnw test -Dgroups="unit"

# Apenas integração (requer Docker para Testcontainers)
./mvnw test -Dgroups="integration"

# Todos os testes + relatório de cobertura
./mvnw verify

# Relatório em: target/site/jacoco/index.html
```
