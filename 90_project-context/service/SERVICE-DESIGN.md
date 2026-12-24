# Service Design: epmp-ai (baseline, as-is)

Status: Draft 0.1 (2026-11-14). Describes the service **as implemented in the POC**, derived from a
read of the source; it was not run. Target-state design per use case is added through
`90_project-context/changes/` once each `UC-AI-nn` BRS/SPEC is approved. Items not known are marked TBC.

## 1. Service definition

| Field | Value |
|---|---|
| Service ID / name | SVC-AI-001 / `epmp-ai` (artifact `epmp-text-ai`, package `com.msil.epmp.epmp_ai`) |
| Domain | GenAI assistance for EPMP |
| Aggregated use cases | Implemented in part: UC-AI-02 (text), UC-AI-04 (document Q&A foundation). Planned: UC-AI-01..13 |
| Owner / repository | TBC / `epmp-ai/` in this project |
| Stack | Java 21, Spring Boot 4.1.1, Spring AI 2.0.1 (Ollama chat and embeddings; Google GenAI starter present but not selected), PostgreSQL + pgvector, Apache Tika reader |

Responsibilities: text rewriting through configurable prompts; document ingestion into a vector store;
project-scoped question answering that combines retrieved chunks, verified project data and a
deterministic rule result.
Excluded: user authentication, task or request data ownership, document storage of record, UI.

## 2. Components

```mermaid
flowchart LR
  C["Client"] --> TC["TextImprovementController"]
  C --> KC["KnowledgeController"]
  TC --> TS["TextImprovementService"]
  TS --> PS["PromptService (config.yml)"]
  TS --> BA["BusinessDataAdapter"]
  TS --> RS["ProjectRuleService"]
  TS --> LLM["ChatClient (Ollama qwen3:4b-instruct)"]
  KC --> DI["DocumentIngestionService (Tika, TokenTextSplitter)"]
  KC --> RG["RagService"]
  DI --> VS["VectorStore (pgvector, nomic-embed-text)"]
  RG --> VS
  RG --> BA
  RG --> RS
  RG --> LLM
  BA --> DC["DummyProjectController (same service)"]
```

| Component | Responsibility | Notes |
|---|---|---|
| `TextImprovementService` | Builds the prompt (system prompt from config; user prompt with optional verified project data and rule result); calls the model; rejects empty output | Operations: SPELL_CHECK, IMPROVE, SHORTEN, EXECUTIVE, SUMMARY |
| `PromptService` / `PromptProperties` | Reads prompts from `epmp.ai.prompts.*` in `config.yml` | `DOCUMENT_QA` prompt is defined but not used |
| `DocumentIngestionService` | Reads the file with Tika, adds metadata (documentId, projectId, filename, ingestedAt), splits into chunks (500 tokens), adds chunkNumber, embeds and stores | No validation of file or project |
| `RagService` | Similarity search (topK 4, threshold 0.50, filter on `projectId`); fetches project data; applies the rule; builds the prompt; calls the model | Hard-coded system prompt; filter built by string concatenation (defect D-01) |
| `BusinessDataAdapter` / `DummyBusinessDataAdapter` | Gets `ProjectContext` (projectId, name, status, openRisks, completionPercent) over HTTP | Base URL hard-coded to `http://localhost:8080` |
| `ProjectRuleService` | `HIGH_ATTENTION` (DELAYED and 3+ risks), `MEDIUM_ATTENTION` (2+ risks), else `NORMAL` | Deterministic |
| `GlobalExceptionHandler` | Catch-all, returns 500 `{ "error": "Text improvement service failed" }` | Prints stack traces to `System.err` (defect D-05) |

## 3. Flows

**Text processing:** request (text, operation, optional projectId) -> bean validation -> load prompt
-> if projectId: fetch project data and evaluate rule -> build user prompt -> model call -> empty-output
check -> response (original, improved, operation).

**Ingestion:** multipart file + projectId -> Tika text -> metadata -> chunks -> embeddings -> pgvector
-> response (projectId, filename, chunksCreated, status `INDEXED`).

**Ask:** question + projectId -> vector search (filtered by project) -> project data and rule ->
prompt (question, verified data, rule, retrieved context, instructions) -> model -> response
(answer plus the retrieved chunk texts).

## 4. Data

| Item | Detail |
|---|---|
| Store | PostgreSQL `epmp`, table `vector_store`, created by Spring AI (`initialize-schema: true`), HNSW index, cosine distance |
| Stored per chunk | Text, embedding, metadata: documentId, projectId, filename, ingestedAt, chunkNumber (plus reader metadata) |
| Retention / classification / residency | Not defined (TBC) |
| System of record | None; documents are not stored, only chunks |

## 5. Configuration

`Application.yml` (note capital A, defect D-04): server port 8080, datasource, Ollama base URL
`http://localhost:11434`, chat model `qwen3:4b-instruct` (temperature 0.2), embedding model
`nomic-embed-text`, pgvector settings. `config.yml`: prompts. The datasource password is
`${DB_PASSWORD}` in this folder.

## 6. Security and resilience (current state)

| Topic | State |
|---|---|
| Authentication / authorisation | None |
| Input validation | `@NotBlank`/`@NotNull` on request records; no length limits; upload unvalidated |
| Error handling | Catch-all 500; stack traces to stderr |
| Resilience | None (no timeouts, retries, circuit breaker) |
| Observability | Actuator starter only; no metrics, audit or correlation ID |
| Tests | One context-load test |

The target controls are in `00_global/CODING-STANDARDS.md`, `.kiro/skills/springboot-secure-code-writer`
and `90_project-context/delivery/Release-01/IMPLEMENTATION-PLAN.md` (Phase 0).

## 7. NFRs

Not defined. To be set per use case: latency (p95), answer quality and groundedness (evaluation set),
cost per request, availability, data-handling limits.

## 8. Open decisions

Q-AI-02 (model and data route) is the main design decision; see `90_project-context/use-cases/GENAI-USE-CASES.md`.
Approval: Architect TBC; Security TBC; Service owner TBC.
