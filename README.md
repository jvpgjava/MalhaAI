# MalhaAI

Monorepo do **MalhaAI** — planejador inteligente de grade curricular baseado em grafo dirigido acíclico (DAG), algoritmos de caminho crítico/Dijkstra, elegibilidade REA e camada de IA/RAG.

## Estrutura do Monorepo

| Pasta | Stack | Descrição |
| --- | --- | --- |
| [`core/`](core/README.md) | Java 25, Spring Boot 4.2, Spring AI 2.1 (ONNX local), PostgreSQL + `pgvector`, Arquitetura Hexagonal + ArchUnit | Backend REST, algoritmos de grafo, segurança JWT/RBAC e camada IA/RAG |
| `webapp/` | Angular 21 (Zoneless + Signals), D3 7.9, Vitest 4 | Aplicação web moderna para alunos, professores, coordenação e administração |
| `app/` | Kotlin + Jetpack Compose | Aplicativo mobile Android |

## Início Rápido

- **Backend (`core/`)**: veja [core/README.md](core/README.md) (`docker compose up -d` e `.\scripts\run-local.ps1`).
- **Frontend (`webapp/`)**: `cd webapp`, `npm install` e `npm start` (`http://localhost:4200`).
