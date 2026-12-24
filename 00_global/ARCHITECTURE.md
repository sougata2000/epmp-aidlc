# Solution Architecture

## Document Control

| Field | Value |
|---|---|
| System | EPMP GenAI (`epmp-ai`) |
| Version / status | 0.1 / Draft |
| Owner / reviewers | TBC / TBC |
| Last updated | 2026-11-14 |

## 1. Purpose and Scope

- Business problem: give EPMP users AI assistance (summaries, text improvement, drafting, checks, recommendations) grounded in verified EPMP data and project documents.
- In scope: the 13 use cases in `90_project-context/use-cases/GENAI-USE-CASES.md`; the `epmp-ai` service; its model, vector-store and EPMP-data integrations.
- Out of scope: the EPMP business services and UI themselves (consumed through contracts); model training.
- Success measures: TBC per use case (groundedness, accuracy, latency, adoption).

## 2. Context and Constraints

| Item | Description | Source | Impact |
|---|---|---|---|
| Constraint-01 | Models run locally through Ollama in the POC (Qwen3 4B, nomic-embed-text) | `epmp-ai/src/main/resources/Application.yml` | Small-model limits on long documents, tool-calling and structured output; to be decided in Q-AI-02 / GEN-013 |
| Constraint-02 | Business data is a dummy REST stand-in | `DummyProjectController` | Real EPMP APIs and master data must be integrated per use case |
| Constraint-03 | MSIL VAPT controls apply | `05 Data/VAPT/*` | See `.kiro/skills/*/references/` |

## 3. Architecture Principles

- API-first and contract-driven.
- Domain-aligned, independently deployable services where justified.
- Stateless compute; durable state in approved data services.
- Secure by design, least privilege and auditable actions.
- Backward-compatible evolution and automated quality gates.

## 4. System Context

```mermaid
flowchart TB
  U["User"] --> UI["EPMS UI"]
  UI --> GW["API Gateway / BFF"]
  GW --> MS["Domain Services"]
  MS --> DS["Data and Integration"]
```

## 5. Logical Components

| Component | Responsibility | Technology | Data owned | Interfaces | HA/scaling |
|---|---|---|---|---|---|
| epmp-ai | Text processing, ingestion, RAG, rules | Spring Boot 4.1.1, Spring AI 2.0.1 | Chunks and embeddings | REST `/api/v1/ai/**`, `/api/v1/knowledge/**` | Not defined |

## 6. Key Flows

For each critical journey document: trigger -> validation -> processing -> persistence -> event/notification -> response, including failure and retry paths.

## 7. Data Architecture

- System of record: EPMP services for business data; this service stores derived chunks and embeddings only.
- Data domains and ownership: documents and chunks by `projectId` today; per-user access metadata is planned (GEN-046).
- Classification/retention/residency: TBC; depends on Q-AI-02.
- Consistency, transactions and reconciliation: TBC (re-indexing when source documents change is undefined).

## 8. Integration Architecture

| System | Pattern | Protocol | Authentication | SLA | Failure handling |
|---|---|---|---|---|---|
| Ollama | Sync | HTTP :11434 | None | Not defined | None today (GEN-008) |
| EPMP business API | Sync | REST | None today | Not defined | None today (GEN-008); dummy stand-in |
| PostgreSQL + pgvector | Sync | JDBC | Username and password (externalised in this folder) | Not defined | None today |

## 9. Security

Current state: no authentication or authorisation; findings D-01..D-07 in `90_project-context/use-cases/GENAI-COVERAGE.md`. Target: JWT, per-user and per-project authorisation, VAPT controls, GenAI-specific guardrails (prompt injection, PII, output validation), audit without personal data. Threat model: TBC.

## 10. NFRs and Deployment

| NFR ID | Measure | Target | Design response | Verification |
|---|---|---|---|---|
| NFR-001 | Availability | TBC | TBC | TBC |

Environments, topology, capacity, DR, CI/CD and rollback: TBC (`90_project-context/delivery/Release-01/IMPLEMENTATION-PLAN.md`, Release and rollback).

## 11. Observability and Operations

Not implemented (GEN-012): correlation ID, token and latency metrics, audit of prompt and result metadata, SLOs and alerts.

## 12. Risks, Decisions and Approval

| ID | Type | Description | Owner | Decision/mitigation | Status |
|---|---|---|---|---|---|
| ADR-001 | Decision | Approved model and data route (local Ollama, Gemini or other) | TBC | Open: Q-AI-02, GEN-013 | Open |

Approval: Business Pending; Architecture Pending; Security Pending; Operations Pending.

