# Implementation Plan: EPMP GenAI

Status: Draft 0.1 (2026-11-14). Every step is **Planned**; nothing below has been implemented, built or
run in this folder. Owners and dates are TBC. Human approval gates are in `REVIEW-AND-SIGNOFF.md`.

## Inputs

| Input | Reference |
|---|---|
| Use cases | `90_project-context/use-cases/GENAI-USE-CASES.md` (UC-AI-01..13); per-use-case BRS/SPEC not yet drafted |
| Coverage and defects | `90_project-context/use-cases/GENAI-COVERAGE.md` |
| Baseline service design and contract | `90_project-context/service/SERVICE-DESIGN.md`, `openapi.yaml`, `schema.sql` |
| Standards | `00_global/*`, `.kiro/skills/springboot-secure-code-writer` (incl. `references/vapt-controls.md`), `.kiro/skills/epms-react-ui-builder` |
| Security controls | `05 Data/VAPT/*` |

## Phase order and gates

| Phase | Scope | Entry condition | Exit gate |
|---|---|---|---|
| 0 Foundation | GEN-001..GEN-015 | Architecture and Security agree the hardening list | Architecture + Security sign-off; all D-01..D-07 closed; test base green |
| 1 Quick wins | UC-AI-02, 09, 10, 12 | Phase 0 done; Q-AI-01 and Q-AI-05 answered; Request Management form schema available for UC-AI-09 | Per-use-case BRS/SPEC approved; acceptance tests pass |
| 2 Retrieval-based | UC-AI-04, 06, 08, 11, 13 | Index redesign (GEN-046) agreed; master data and catalogues available (Q-AI-04) | As above |
| 3 Data-heavy | UC-AI-01, 03, 05, 07 | Task, release, stage-gate and WBS data sources agreed (Q-AI-03, Q-AI-08) | As above |

## Steps

Each step needs its trace IDs (UC-AI, BR/SPEC once drafted) and a per-layer test gate before it is Done.

### Phase 0: Foundation

| ID | Task | Addresses | Verification | Status |
|---|---|---|---|---|
| GEN-001 | Rename `Application.yml` to `application.yml`; confirm config loads from a container build | D-04 | Context test loads properties on a case-sensitive file system | Planned |
| GEN-002 | Externalise DB and model settings (`${DB_PASSWORD}` etc.); rotate the password used in the POC | D-03 | No secret in the repo; secret scan | Planned |
| GEN-003 | Replace string-built vector filter with `FilterExpressionBuilder`; validate `projectId` (`^[A-Za-z0-9_-]{1,36}$`) | D-01 | Test with a crafted `projectId` returns no foreign chunks | Planned |
| GEN-004 | Upload controls: size, count, extension and content type, magic number, malware scan, server-generated storage key, ownership check | D-02, VAPT IV-2, IV-7, IV-9 | Tests with spoofed, oversize and empty files | Planned |
| GEN-005 | RFC 7807 error handler with correct statuses (400, 401, 403, 404, 429, 5xx); sanitised logger; no stack traces | D-05 | Contract tests; no `System.err` output | Planned |
| GEN-006 | Authentication: JWT resource server (`iss`, `aud`, `exp`, `nbf`; RS256) | VAPT RF-35, SM | Unsigned and expired tokens rejected | Planned |
| GEN-007 | Authorisation: per-user and per-project checks, deny by default; ownership from the principal; access-filtered retrieval | AC-1..AC-3, API-1 | Negative test: another user's project returns 403/404 | Planned |
| GEN-008 | Resilience and wiring: externalise the business API URL; timeouts, retry, circuit breaker, bulkhead on model, DB and business calls; profile-gate `DummyProjectController` | D-06 | Fault-injection tests | Planned |
| GEN-009 | Structured output (`BeanOutputConverter`) with JSON validation and a retry-once policy | Cross-cutting | Schema tests with malformed model output | Planned |
| GEN-010 | Prompt management: one source for prompts, remove the unused `DOCUMENT_QA` duplicate, version and test against golden sets | Cross-cutting | Golden-set run | Planned |
| GEN-011 | Guardrails: delimit untrusted text and retrieved chunks, prompt-injection and PII checks, output validation | Cross-cutting | Injection test set | Planned |
| GEN-012 | Observability and audit: correlation ID, token and latency metrics, audit of prompt and result metadata without personal data | EL-1..EL-9 | Audit tests; dashboard | Planned |
| GEN-013 | Model strategy: decide the approved model and data route (Q-AI-02); benchmark tool-calling, long-document and structured-output quality | Q-AI-02 | Benchmark report | Planned |
| GEN-014 | VAPT hardening: security headers, actuator restrictions, CORS allow-list, rate limits, session settings | D-07, `vapt-controls.md` | Header and abuse tests | Planned |
| GEN-015 | Test base: unit, retrieval, contract and security tests; CI with SAST, SCA and SBOM | Cross-cutting | `./mvnw clean test` green | Planned |

### Phase 1: Quick wins

| ID | Use case | Task | Status |
|---|---|---|---|
| GEN-020 | UC-AI-02 | Add `SENTENCE_COMPLETION`; return suggestions or a diff instead of only a rewrite | Planned |
| GEN-021 | UC-AI-02 | Text assistant UI component (debounced, inline) using `epms-react-ui-builder` | Planned |
| GEN-022 | UC-AI-02 | Programmatic check that IDs, dates and amounts are preserved; `@Size` limits; rate limit | Planned |
| GEN-030 | UC-AI-09 | Extract fields from an uploaded document into the request-form schema (structured output) | Planned |
| GEN-031 | UC-AI-09 | Missing-field detection and prompting; confidence per field; no indexing without consent | Planned |
| GEN-032 | UC-AI-09 | Auto-fill UI with a review step before save | Planned |
| GEN-033 | UC-AI-10 | Evaluation parameters and rubric as configuration (blocked by Q-AI-01) | Planned |
| GEN-034 | UC-AI-10 | Draft rationale and suggested score per parameter with evidence; human sets the final score | Planned |
| GEN-035 | UC-AI-12 | Configurable deterministic effort-threshold rule (default 40 hours, Q-AI-05) | Planned |
| GEN-036 | UC-AI-12 | Optional model estimate from similar requests; prompt to log a new request; user decides | Planned |

### Phase 2: Retrieval-based

| ID | Use case | Task | Status |
|---|---|---|---|
| GEN-044 | UC-AI-08 | Page-context contract (page, entity IDs, visible data) and per-page context providers | Planned |
| GEN-045 | UC-AI-08 | Summarise the current page; UI icon and panel | Planned |
| GEN-046 | UC-AI-08, 11 | Index redesign: metadata (type, module, access), cross-project search filtered by what the user may see | Planned |
| GEN-047 | UC-AI-11 | Index programs and requests; ranked, selectable similar-programs API and UI | Planned |
| GEN-050 | UC-AI-04 | Conversation memory and threads | Planned |
| GEN-051 | UC-AI-04 | Streaming (SSE) and citations (file, page) | Planned |
| GEN-052 | UC-AI-04 | Chat widget | Planned |
| GEN-053 | UC-AI-04 | Role-aware retrieval and guardrails; scope definition (Q-AI-06) | Planned |
| GEN-055 | UC-AI-06 | Deterministic completeness rules from mandatory fields | Planned |
| GEN-056 | UC-AI-06 | Alignment check against BRD/spec by retrieval; findings schema (severity, field, evidence) | Planned |
| GEN-057 | UC-AI-06 | Maker-checker integration and UI; advisory only; audit | Planned |
| GEN-066 | UC-AI-13 | Archetype and artefact catalogue integration (Q-AI-04) | Planned |
| GEN-067 | UC-AI-13 | Recommendation API and UI: catalogue IDs with reasons only | Planned |

### Phase 3: Data-heavy

| ID | Use case | Task | Status |
|---|---|---|---|
| GEN-040 | UC-AI-01 | Task and workspace adapter (Q-AI-08) | Planned |
| GEN-041 | UC-AI-01 | Tool-calling summary; deterministic overdue and urgent rules; structured output | Planned |
| GEN-042 | UC-AI-01 | My Workspace UI | Planned |
| GEN-060 | UC-AI-05 | Release entity and artefact listing (Q-AI-03) | Planned |
| GEN-061 | UC-AI-05 | Map-reduce summarisation across many documents | Planned |
| GEN-062 | UC-AI-05 | Expected-artefact checklist per archetype; risks and missing items | Planned |
| GEN-063 | UC-AI-07 | Stage-gate trigger and success-criteria source | Planned |
| GEN-064 | UC-AI-07 | One-pager generation from planned-versus-delivered data | Planned |
| GEN-065 | UC-AI-07 | Render to PDF or DOCX; versioned storage | Planned |
| GEN-070 | UC-AI-03 | Business-case section schema and generation | Planned |
| GEN-071 | UC-AI-03 | PPTX rendering from templates | Planned |
| GEN-072 | UC-AI-03 | Download endpoint and review step | Planned |

## Release and rollback

Not defined. Each phase needs a rollout plan (feature flag per use case, default off), a rollback
procedure, a model and prompt version record, and a runbook before the Release gate.
