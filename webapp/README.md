# MalhaAI Webapp

Interface web moderna do **MalhaAI** construída em **Angular 21** (zoneless, Signals-first, `ChangeDetectionStrategy.OnPush`, D3 7.9 e Vitest 4), integrada diretamente à API hexagonal de `core/`.

## Stack

- **Angular 21** standalone + `provideZonelessChangeDetection()` + View Transitions + lazy routes
- **D3 7.9** para visualização interativa do grafo curricular (DAG), caminho crítico, rotas animadas e zoom/pan
- **Vitest 4** para testes unitários rápidos
- **SCSS** com tokens semânticos alinhados à identidade visual do MalhaAI (`#0a1f3d` / `#ff6b00`)

## Funcionalidades

- **Autenticação (`/login`, `/cadastro`)**: JWT em `sessionStorage`, interceptors de base URL e auto-logout em `401`, guards por papel (`ALUNO`, `PROFESSOR`, `COORDENACAO`, `DEV`).
- **Grafo Curricular (`/grafo`)**: visualização D3 por semestre, destaque de caminho crítico, orientação de percurso por IA (`INICIANTE` / `PRIORIDADE`), explicação por IA da disciplina e simulação de reprovação.
- **Meu Progresso (`/progresso`)**: histórico agrupado por semestre, barra percentual e soma de carga horária, filtro e marcação em lote.
- **Menor Caminho / Eletiva (`/eletiva`)**: trilha mais curta via Dijkstra destacada e animada sobre o grafo curricular.
- **Elegibilidade ao REA (`/rea`)**: verificação dinâmica por semestre (`NAO_OFERTADA` e `CONFLITO_HORARIO`) e modal explicativo das regras.
- **Normas Acadêmicas (`/normas`)**: consulta RAG em linguagem natural com fontes e score de similaridade, além de reindexação ONNX/pgvector para perfis autorizados.
- **Coordenação (`/coordenacao`)**: gestão de ofertas por semestre (upsert individual e em lote), cadastro de disciplinas e vínculo de pré-requisitos com feedback de detecção de ciclos.
- **Administração (`/admin`)**: cadastro e listagem filtrável de contas e perfis.

## Como executar localmente

1. Suba o backend em `../core` (padrão `http://localhost:8080`).
2. Instale as dependências e inicie o servidor de desenvolvimento:

```bash
npm install
npm start
```

A aplicação estará disponível em `http://localhost:4200` com proxy automático de `/api` para `http://localhost:8080` via `proxy.conf.json`.

## Build e testes

```bash
npm run build
npx ng test --watch=false
```
