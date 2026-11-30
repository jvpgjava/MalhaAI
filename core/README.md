# MalhaAI Core

Backend do **MalhaAI** — planejador inteligente de grade curricular baseado em grafo dirigido acíclico (DAG), reescrito em **Java 25**, **Spring Boot 4.2.0**, **Spring AI 2.1.0** e **Arquitetura Hexagonal (Ports & Adapters)** validada automaticamente via **ArchUnit**.

## Stack

- **Java 25 LTS** (records, sealed classes, pattern matching, Virtual Threads)
- **Spring Boot 4.2.0** (WebMVC, Security, Data JPA, Flyway, Validation, Actuator)
- **PostgreSQL 17 + pgvector** (similaridade por cosseno com índice HNSW em `vector(768)`)
- **Spring AI 2.1.0 Transformers** (embeddings ONNX locais `multilingual-e5-base`, 768 dimensões)
- **OpenAI-compatible Chat Client** via `RestClient` (`CRJ_API_BASE_URL`, `CRJ_API_KEY`, `CRJ_CHAT_MODEL`)
- **JWT (JJWT 0.13.0) + BCrypt + RBAC + Rate Limiting**
- **OpenAPI 3 / Swagger UI (SpringDoc 3.2.1)**
- **JUnit 5 + Mockito + ArchUnit 1.5.1**

## Arquitetura Hexagonal

```text
br.edu.malhaai
├── domain                     # 100% Java puro (Value Objects, DAG, políticas REA, Kahn, DP, Dijkstra)
├── application
│   ├── port/in                # Contratos de entrada (*UseCase)
│   ├── port/out               # Contratos de saída (*Port)
│   └── usecase                # Orquestração pura de casos de uso (sem Spring/JPA/Jackson)
└── infrastructure
    ├── config                 # Wiring hexagonal (UseCaseConfig, MalhaAiProperties, OpenApiConfig)
    └── adapter
        ├── in/web             # Controllers finos, DTOs, GlobalExceptionHandler (ProblemDetail), JWT/RBAC
        └── out                # JPA/Flyway, BCrypt/JWT, LLM OpenAI-compatible, ONNX local, pgvector, websearch
```

Todas as fronteiras arquiteturais são verificadas no build por `HexagonalArchitectureTest`.

## Configuração e Execução Local

1. Copie `.env.example` para `.env` e preencha suas credenciais (nunca commite `.env`):

```powershell
Copy-Item .env.example .env
```

2. Suba o PostgreSQL com `pgvector`:

```powershell
docker compose up -d
```

3. Rode a aplicação (carrega `.env` automaticamente):

```powershell
.\scripts\run-local.ps1
```

4. Execute build completo e toda a suíte de testes:

```powershell
mvn clean verify
```

## Principais Endpoints

| Método | Rota | Papel | Descrição |
| --- | --- | --- | --- |
| `POST` | `/api/auth/cadastro` | Público | Cadastro de `ALUNO` retornando JWT |
| `POST` | `/api/auth/login` | Público | Autenticação retornando JWT |
| `GET` | `/api/disciplinas` | Autenticado | Lista disciplinas da matriz |
| `POST` | `/api/disciplinas` | `COORDENACAO`, `DEV` | Cadastra disciplina |
| `POST` | `/api/pre-requisitos` | `COORDENACAO`, `DEV` | Cadastra pré-requisito validando ausência de ciclo |
| `GET` | `/api/oferta?semestre=2026.1` | Autenticado | Lista ofertas do semestre |
| `GET` | `/api/oferta/semestres` | Autenticado | Lista semestres disponíveis |
| `POST` | `/api/oferta` | `COORDENACAO`, `DEV` | Cria/atualiza oferta semestral (upsert) |
| `GET` | `/api/grafo` | Autenticado | Retorna nós e arestas do DAG (com filtro opcional de semestre) |
| `GET` | `/api/grafo/caminho-critico` | Autenticado | Calcula semestre mínimo e caminho crítico |
| `GET` | `/api/grafo/caminho?destino={id}` | Autenticado | Menor caminho via Dijkstra multi-fonte |
| `POST` | `/api/grafo/orientacao` | Autenticado | Roadmap orientado por grafo + RAG + LLM com fallback determinístico |
| `GET` / `PUT` | `/api/aluno/progresso` | Autenticado | Consulta/atualiza disciplinas concluídas do aluno logado |
| `GET` | `/api/aluno/rea` | Autenticado | Verifica elegibilidade REA do aluno logado |
| `GET` | `/api/aluno/{usuarioId}/rea` | `COORDENACAO`, `DEV` | Consulta REA de um aluno específico |
| `GET` | `/api/explicacao/{disciplinaId}` | Autenticado | Explica impacto da disciplina no caminho crítico via LLM |
| `POST` | `/api/perguntas` | Autenticado | Consulta normas institucionais via RAG (`pgvector` + ONNX + LLM) |
| `POST` | `/api/documentos/indexar` | `PROFESSOR`, `COORDENACAO`, `DEV` | Gera embeddings ONNX locais para chunks pendentes |
| `GET` / `POST` | `/api/admin/usuarios` | `DEV` | Lista e cria usuários de qualquer papel |
| `GET` | `/swagger-ui.html` | `DEV` | Documentação OpenAPI interativa |
