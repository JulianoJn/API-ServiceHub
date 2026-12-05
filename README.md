# ServiceHub API

API RESTful desenvolvida em **Spring Boot** para a disciplina de **Desenvolvimento de API Back-End** (Engenharia de Software — 6º Período, UniEVANGÉLICA). A plataforma conecta clientes a prestadores de serviços com autenticação JWT, controle de acesso por papéis (`CLIENT`, `PROVIDER`, `ADMIN`), máquina de estados para ordens de serviço e avaliações.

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
