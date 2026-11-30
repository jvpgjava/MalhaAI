<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/malhaai-logo-dark.png" />
    <source media="(prefers-color-scheme: light)" srcset="webapp/public/MalhaAI-logo.png" />
    <img alt="MalhaAI — Planejador de Grade Curricular" src="webapp/public/MalhaAI-logo.png" width="380" />
  </picture>
</p>

<p align="center">
  <strong>Planejamento acadêmico inteligente baseado em grafos e IA para ajudar estudantes a concluir a graduação com clareza e sem atrasos inesperados.</strong>
</p>

<p align="center">
  <a href="https://malhaai-dev.jgnx.com.br" target="_blank" rel="noopener noreferrer">
    <img alt="Acessar MalhaAI (Dev)" src="https://img.shields.io/badge/Acessar_Ambiente_Dev-malhaai--dev.jgnx.com.br-ff6b00?style=for-the-badge&logo=googlechrome&logoColor=white" />
  </a>
</p>

<p align="center">
  <img alt="Java 25" src="https://img.shields.io/badge/Java-25-0a1f3d?style=flat-square&logo=openjdk&logoColor=white" />
  <img alt="Spring Boot 4.2" src="https://img.shields.io/badge/Spring_Boot-4.2-6db33f?style=flat-square&logo=springboot&logoColor=white" />
  <img alt="Angular 21" src="https://img.shields.io/badge/Angular-21-dd0031?style=flat-square&logo=angular&logoColor=white" />
  <img alt="PostgreSQL + pgvector" src="https://img.shields.io/badge/PostgreSQL-pgvector-336791?style=flat-square&logo=postgresql&logoColor=white" />
  <img alt="Kotlin + Jetpack Compose" src="https://img.shields.io/badge/Android-Jetpack_Compose-ff6b00?style=flat-square&logo=kotlin&logoColor=white" />
</p>

---

## Sobre o Projeto

Montar a grade de cada semestre na graduação costuma ser confuso: pré-requisitos encadeados, disciplinas que só abrem em determinados períodos, choques de horário, regras de Regime de Estudos Alternativos (REA) e regulamentos extensos espalhados em PDFs. Uma única escolha mal planejada — ou uma reprovação em uma matéria-chave — pode atrasar a formatura em um ou mais semestres.

O **MalhaAI** nasceu para resolver esse problema de forma visual e acessível. Ele transforma a matriz curricular em um **mapa interativo** que mostra exatamente onde o estudante está, quais disciplinas destravam o restante do curso, qual é o caminho mais curto até uma eletiva de interesse e quais regras institucionais se aplicam à sua situação real.

### Como o MalhaAI ajuda no dia a dia

- **Visualização clara da grade**: enxergue toda a matriz curricular por semestre, pré-requisitos e disciplinas já concluídas em um grafo interativo.
- **Identificação do caminho crítico**: destaque automático das disciplinas que mais impactam o tempo mínimo até a formatura.
- **Simulação de reprovação**: teste o impacto de uma eventual reprovação antes que ela aconteça e veja quais matérias ficariam bloqueadas.
- **Orientação inteligente de percurso**: receba um plano passo a passo adaptado ao seu momento (iniciante ou com foco em uma disciplina prioritária) considerando a oferta do semestre.
- **Menor caminho até eletivas**: descubra a sequência mínima de pré-requisitos para alcançar qualquer disciplina desejada.
- **Elegibilidade automática ao REA**: consulte quais disciplinas podem ser solicitadas em Regime de Estudos Alternativos por falta de oferta ou conflito de horário.
- **Dúvidas sobre normas com IA**: faça perguntas em linguagem natural sobre regulamentos acadêmicos e receba respostas fundamentadas com os trechos oficiais citados.
- **Apoio à coordenação e docentes**: gerencie ofertas semestrais, vagas, novas disciplinas, pré-requisitos (com bloqueio automático contra ciclos) e indexação de documentos normativos.

---

## Arquitetura e Detalhes Técnicos

O **MalhaAI** é organizado como um **monorepo** separando backend, aplicação web e aplicativo mobile:

| Módulo | Stack | Responsabilidade |
| --- | --- | --- |
| [`core/`](core/README.md) | Java 25, Spring Boot 4.2, Spring AI 2.1, PostgreSQL + `pgvector`, Flyway, ArchUnit | API REST, algoritmos determinísticos de grafo, segurança JWT/RBAC e camada de IA/RAG |
| [`webapp/`](webapp/README.md) | Angular 21 (Zoneless + Signals), D3 7.9, SCSS, Vitest 4 | Interface web responsiva para alunos, professores, coordenação e administração |
| `app/` | Kotlin + Jetpack Compose | Aplicativo mobile Android *(em planejamento)* |

### Algoritmos e Engenharia

- **Arquitetura Hexagonal (Ports & Adapters)** no `core/`, com isolamento das camadas de domínio e aplicação verificado automaticamente por **ArchUnit**.
- **Grafo Dirigido Acíclico (DAG)**:
  - **Ordenação Topológica de Kahn** para validação estrutural e prevenção de ciclos ao cadastrar pré-requisitos.
  - **Programação Dinâmica** para cálculo do caminho crítico e do número mínimo de semestres restantes.
  - **Dijkstra** para cálculo do menor caminho até uma disciplina alvo considerando ofertas e progresso.
- **IA & RAG com Embeddings Locais**:
  - Geração de explicações e orientações estruturadas via cliente **OpenAI-compatible** com fallback offline determinístico e guardrails anti-alucinação.
  - Busca semântica sobre normas institucionais usando **ONNX local** (`multilingual-e5-base`, 768 dimensões) persistido no **PostgreSQL + `pgvector`**.

### Perfis de Acesso (RBAC)

| Perfil | Permissões principais |
| --- | --- |
| `ALUNO` | Grafo, orientação IA, progresso pessoal, menor caminho, elegibilidade REA e consulta a normas |
| `PROFESSOR` | Grafo, explicações, consulta a normas e reindexação de documentos normativos |
| `COORDENACAO` | Permissões de docente + gestão de ofertas semestrais, disciplinas, pré-requisitos e REA de alunos |
| `DEV` | Acesso completo + gerenciamento de contas e documentação OpenAPI/Swagger |

---

## Início Rápido (Desenvolvimento Local)

### 1. Backend (`core/`)

Consulte [core/README.md](core/README.md) para variáveis de ambiente completas.

```powershell
cd core
docker compose up -d
.\scripts\run-local.ps1
```

API disponível em `http://localhost:8080` (health check em `/actuator/health`).

### 2. Webapp (`webapp/`)

Consulte [webapp/README.md](webapp/README.md) para detalhes de build e testes.

```powershell
cd webapp
npm install
npm start
```

Interface disponível em `http://localhost:4200` com proxy automático para `/api`.
