# ServiceHub API

API RESTful desenvolvida em **Spring Boot** para a disciplina de **Desenvolvimento de API Back-End**. A plataforma conecta clientes a prestadores de serviços com autenticação JWT, controle de acesso por papéis (`CLIENT`, `PROVIDER`, `ADMIN`), máquina de estados para ordens de serviço e avaliações.

## Stack e Arquitetura

- **Java 25** + **Spring Boot 4.1.1**
- **PostgreSQL 15** + **Flyway** (migrações versionadas `V1` a `V6`)
- **Spring Security** + **JWT (`jjwt 0.12.6`)** + **BCrypt**
- **Bean Validation** + **ProblemDetail (RFC 9457)** (`application/problem+json`)
- **Springdoc OpenAPI / Swagger UI** (`/docs` e `/api-docs`)
- **Docker** (multi-stage build) e **Docker Compose**

```text
Cliente (Bancada / Front-end)
   │  HTTP + JSON (Bearer JWT) → localhost:8090
   ▼
Container API (Spring Boot :8080)
   ├── Controller (rotas /api/v1, DTOs, @Valid)
   ├── Service (regras de negócio RN01–RN13, máquina de estados)
   └── Repository (Spring Data JPA)
   │  JDBC → postgres:5432
   ▼
Container PostgreSQL (volume persistente + Flyway)
```

## Como rodar o projeto

### Pré-requisitos
- Docker e Docker Compose instalados

### Subindo a aplicação (API + Banco)
Na raiz do repositório, execute:

```bash
docker compose up -d --build
```

A API sobe automaticamente com as migrações Flyway aplicadas e fica acessível em:
- **API:** `http://localhost:8090`
- **Status / Info:** `http://localhost:8090/api/v1/info`
- **Healthcheck (Actuator):** `http://localhost:8090/actuator/health`
- **Documentação Swagger UI:** `http://localhost:8090/docs`
- **Especificação OpenAPI:** `http://localhost:8090/api-docs`

> **Sobre as portas no Docker:** internamente o Spring Boot escuta na porta `8080`, e o `docker-compose.yml` mapeia `8090:8080` para o host, atendendo à porta padrão esperada pela Bancada de Testes (`http://localhost:5173`).

Para encerrar mantendo os dados salvos no volume:

```bash
docker compose down
```

## Como executar os testes

```bash
./mvnw verify
```

*(No Windows PowerShell: `.\mvnw.cmd verify`)*

## Variáveis de ambiente

Consulte o arquivo `.env.example` na raiz do projeto. As principais variáveis suportadas são:

| Variável | Descrição | Padrão no Compose |
| :--- | :--- | :--- |
| `SPRING_DATASOURCE_URL` | URL JDBC do PostgreSQL | `jdbc:postgresql://postgres:5432/servicehub` |
| `SPRING_DATASOURCE_USERNAME` | Usuário do banco | `servicehub` |
| `SPRING_DATASOURCE_PASSWORD` | Senha do banco | `secret` |
| `JWT_SECRET` | Segredo HS256 (mín. 32 bytes) | Definido via ambiente |
| `JWT_EXPIRATION` | Expiração do token em ms (24h) | `86400000` |
| `CORS_ALLOWED_ORIGINS` | Origens permitidas no CORS | `http://localhost:5173,http://localhost:3000` |

## Decisões Técnicas (Problema → Decisão → Consequência)

1. **Congelamento do preço na ordem de serviço (`total_price`)**
    - **Problema:** Se um prestador reajustasse o valor de um serviço após a contratação, o histórico financeiro das ordens antigas seria alterado indevidamente.
    - **Decisão:** Copiar o `price` do serviço para a coluna `total_price` em `service_requests` no momento da criação da ordem (`RN07`).
    - **Consequência:** Pequena redundância controlada no banco, mas garantia de integridade histórica e auditoria em todas as ordens.

2. **Exclusão lógica (`is_active`) com `ON DELETE RESTRICT`**
    - **Problema:** Excluir fisicamente um usuário ou serviço quebraria o histórico de ordens concluídas e avaliações de outros participantes.
    - **Decisão:** Substituir `DELETE` físico por desativação lógica (`is_active = false`), reforçada no banco por `ON DELETE RESTRICT` nas chaves estrangeiras e bloqueio de exclusão quando há ordens ativas (`RN10`).
    - **Consequência:** O banco impede registros órfãos mesmo fora da aplicação, e serviços inativos deixam de aparecer no catálogo público (retornando `404` ao público, mas visíveis ao dono e ao `ADMIN`).

3. **Padronização de erros com `ProblemDetail` (RFC 9457) e `X-Request-Id`**
    - **Problema:** Respostas de erro inconsistentes dificultam a integração com o front-end e expõem detalhes internos da aplicação.
    - **Decisão:** Centralizar o tratamento em `@RestControllerAdvice` (`GlobalExceptionHandler`) retornando `application/problem+json` com URNs `urn:servicehub:problem:*`, desabilitar stack traces (`server.error.include-stacktrace=never`) e adicionar um filtro `RequestIdFilter` para rastreabilidade via `X-Request-Id`.
    - **Consequência:** Toda falha de validação (`400`), autenticação (`401`), permissão (`403`) ou conflito de regra (`409`) segue um contrato único e previsível.

## Uso de IA no Desenvolvimento

O desenvolvimento do Ciclo 3 utilizou assistência de IA (Gemini) como **orientador técnico e revisor**, seguindo o fluxo sugerido no Mapa de Construção (*Especificar → Gerar → Revisar → Provar*). A IA apoiou na comparação do código legado com o contrato do Mapa, refatoração incremental por blocos, diagnóstico de erros de compilação/Docker/Spring Security e estruturação da documentação. Todas as alterações foram revisadas, testadas localmente, validadas contra a Bancada de Testes (15/15 aprovados) e versionadas com commits incrementais.