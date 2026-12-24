# Service Catalog

| Service ID | Domain | Service | Business capability | Owner | APIs/events | Data owned | Dependencies | Criticality | SLO | Repo/deployment | Status |
|---|---|---|---|---|---|---|---|---|---|---|---|
| SVC-AI-001 | GenAI | epmp-ai | Text improvement, document Q&A (RAG), planned UC-AI-01..13 | TBC | `90_project-context/service/openapi.yaml` | `vector_store` (chunks, embeddings) | Ollama (qwen3:4b-instruct, nomic-embed-text), PostgreSQL + pgvector, EPMP business API (dummy today) | TBC | None defined | `epmp-ai/` | `POC` |

## Service Entry

### `SVC-AI-001 - epmp-ai`

- Purpose and boundaries: see `90_project-context/service/SERVICE-DESIGN.md` section 1.
- Consumers/providers: consumers TBC (no UI yet); provider of model access via Ollama; consumer of the EPMP business API (dummy stand-in today).
- Commands/queries/events: `POST /api/v1/ai/text/process`, `POST /api/v1/knowledge/documents`, `POST /api/v1/knowledge/ask`; no events.
- Data ownership and retention: owns derived chunks and embeddings only; retention TBC.
- Authentication/authorization: none today (GEN-006, GEN-007).
- Availability/performance/capacity: not defined.
- Resilience and idempotency: none today (GEN-008).
- Observability/runbook/on-call: not defined (GEN-012).
- Lifecycle/version/deprecation: `0.0.1-SNAPSHOT`, API path `/api/v1`.

