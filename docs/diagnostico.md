# Diagnóstico Inicial — Refatoração Ciclo 3 (ServiceHub API)

Comparação entre o estado anterior da API (Aulas 1–7) e o contrato do Mapa de Construção.

## O que já atendia
- Estrutura em camadas (Controller, Service, Repository) com Spring Boot e PostgreSQL.
- Migrações versionadas com Flyway (`V1` a `V5`) e validação de schema com `ddl-auto=validate`.
- Autenticação JWT com Spring Security (`STATELESS`), hash BCrypt e Swagger UI em `/docs`.
- Dockerfile multi-stage e Docker Compose expondo a API na porta `8090`.

## O que faltava
- Unificação das tabelas do domínio final (`users`, `services`, `service_requests`, `reviews`) via migração `V6`.
- Endpoints padronizados sob `/api/v1` para autenticação, catálogo de serviços, ordens de serviço com máquina de estados e avaliações.
- Padronização de erros com `ProblemDetail` (`urn:servicehub:problem:*`) e rastreabilidade via header `X-Request-Id`.
- Paginação no formato `via_dto` e liberação de `/actuator/health` para o healthcheck do Docker.
- Pipeline de CI no GitHub Actions e testes cobrindo as regras `RN01`–`RN13` e `401` sem token.

## O que contrariava o contrato
- Rotas antigas de `clients`, `providers` e `contracts` separadas fora do modelo unificado de `users`.
- `POST /api/v1/services` liberado no `permitAll()` junto com `GET`, impedindo o retorno `401` sem token.
- `/actuator/health` bloqueado por autenticação, impedindo o healthcheck público.