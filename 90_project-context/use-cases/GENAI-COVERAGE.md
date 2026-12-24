# GenAI Coverage Analysis (as of 2026-11-14)

Basis: review of the `epmp-ai` source (21 Java classes, `Application.yml`, `config.yml`, `pom.xml`,
sample document). Nothing was built or run. The 32-page RAG guide PDF was not read.
Coverage: **Partial** = backend core exists; **Foundation** = reusable pieces only; **None**.
Effort sizes (S/M/L) are estimates.

## 1. Coverage by use case

| ID | Use case | Coverage | What exists in `epmp-ai/` | What needs to be done | Plan items | Effort |
|---|---|---|---|---|---|---|
| UC-AI-01 | Workspace Tasks Summary | None | Adapter and rule patterns | Task/workspace integration; user and team from the session; tool-calling; deterministic overdue/urgent rules; structured output | GEN-040..042 | M |
| UC-AI-02 | Spell check / text improvement | Partial (backend) | `POST /api/v1/ai/text/process` with SPELL_CHECK, IMPROVE, SHORTEN, EXECUTIVE, SUMMARY; prompts in `config.yml` | SENTENCE_COMPLETION; suggestions or diff; check IDs/dates/amounts survive; size limits; UI component; rate limit; audit | GEN-020..022 | S |
| UC-AI-03 | PPT / business case generation | None | Prompt wording only | Section schema; structured output; PPTX rendering (Apache POI); download; review step; likely a larger model | GEN-070..072 | L |
| UC-AI-04 | Copilot / chatbot | Partial | Project-scoped single-turn RAG (`/api/v1/knowledge/ask`) | Memory and threads; streaming; citations (file, page); scope beyond one `projectId`; role-aware retrieval; guardrails; chat widget | GEN-050..053 | M |
| UC-AI-05 | Release summary | Foundation | Ingestion, retrieval, SUMMARY prompt | Release entity and artefact listing; map-reduce summarisation; expected-artefact checklist; structured risks | GEN-060..062 | M-L |
| UC-AI-06 | AI checker (pre-approval) | None | Rule service pattern | Completeness rules; alignment with BRD/spec via retrieval; findings with severity and evidence; advisory only; audit | GEN-055..057 | M |
| UC-AI-07 | One-pager summary | Foundation | SUMMARY uses status, risks, percent only | Stage-gate events and success criteria; planned-vs-delivered data; template; PDF/DOCX; trigger and versioned storage | GEN-063..065 | M |
| UC-AI-08 | AI Insights (page context) | None | Vector store | Icon and page-context payload; per-page context providers; cross-project similarity filtered by access; index metadata | GEN-044..046 | M |
| UC-AI-09 | Auto-fill request form | Foundation | Tika text extraction | Structured extraction to the form schema; confidence and missing-fields list; no indexing without consent; review step; needs the Request Management form | GEN-030..032 | M |
| UC-AI-10 | Evaluation rationale | None | Config-driven prompts | Parameter and rubric definition (Q-AI-01); rationale and suggested score per parameter with evidence; human sets final score | GEN-033..034 | S-M |
| UC-AI-11 | Similar programs suggestion | Foundation | pgvector, embeddings, HNSW cosine index | Index programs and requests; cross-project search (today forced to one `projectId`); ranked, selectable list; needs program master data | GEN-046..047 | M |
| UC-AI-12 | Effort estimation check | None | Rule service pattern | Configurable deterministic 40-hour rule; optional model estimate from similar requests; user decides | GEN-035..036 | S-M |
| UC-AI-13 | Artefact recommendation | None | Ingestion of a BRD works | Archetype and artefact catalogue; recommend only from the catalogue (IDs, reasons); Document Central link | GEN-066..067 | M |

Result: 0 of 13 complete; 2 partial (UC-AI-02, UC-AI-04); 4 with foundations (UC-AI-05, 07, 09, 11); 7 with nothing yet.

## 2. Cross-cutting gaps

| Area | Gap | Action | Plan items |
|---|---|---|---|
| Identity and authorisation | No authentication; any caller can use any `projectId` | JWT identity, per-user and per-project authorisation, access-filtered retrieval | GEN-006, GEN-007 |
| Structured output | All responses are free text | `BeanOutputConverter` plus JSON validation | GEN-009 |
| Prompt management | Prompts only in YAML; `DOCUMENT_QA` prompt is unused; `RagService` has its own hard-coded system prompt | Version prompts, remove the duplicate, test against golden sets | GEN-010 |
| Guardrails | Untrusted text and retrieved chunks are not fenced; output unchecked | Delimit, injection and PII checks, output validation | GEN-011 |
| Model strategy | 4B local model; Ollama and Google GenAI starters both on the classpath | Decide the approved model and data route (Q-AI-02); benchmark tool-calling and long documents | GEN-013 |
| Evaluation and observability | None | Evaluation sets, token and latency metrics, audit without personal data | GEN-012, GEN-014 |
| Resilience | No timeouts, retries or circuit breakers | Reuse the Resilience4j pattern from the integration adapter | GEN-008 |
| Front end | No UI | Shared AI panel, text assistant, chat widget (`epms-react-ui-builder`) | GEN-021, GEN-052 |
| Tests | One context-load test | Unit, retrieval, contract and security tests | GEN-015 |

## 3. Defects in the current code

| ID | Severity | Finding | Fix | Plan item |
|---|---|---|---|---|
| D-01 | High | `RagService` builds the vector filter by string concatenation (`"projectId == '" + projectId + "'"`); a crafted `projectId` can change the filter | `FilterExpressionBuilder`; validate `projectId` | GEN-003 |
| D-02 | High | Upload has no size, type, count or malware checks and no ownership check | Upload controls (VAPT IV-2, IV-7, IV-9) | GEN-004 |
| D-03 | Medium | Database credentials were committed in `Application.yml` (replaced by `${DB_PASSWORD}` in this folder; the original POC folder is unchanged) | Environment variables or secret manager; rotate the password | GEN-002 |
| D-04 | Medium | File is named `Application.yml`; Spring Boot loads `application.yml`, so on a case-sensitive file system the configuration (and the `config.yml` import) would not load. Not tested in a container | Rename | GEN-001 |
| D-05 | Medium | `GlobalExceptionHandler` prints stack traces to `System.err`, returns one generic 500 for everything (validation errors included), and the text says "Text improvement service failed" for RAG calls too | RFC 7807 responses, correct statuses, sanitised logger | GEN-005 |
| D-06 | Medium | `RestClient` base URL was hard-coded to `localhost:8080` (now `epmp.business-api.base-url`, default unchanged); the dummy project controller ships in the same service | Externalise the URL, add timeouts, profile-gate the dummy controller | GEN-008 |
| D-07 | Low | Actuator enabled with no exposure restrictions configured | Restrict endpoints per the VAPT controls | GEN-014 |
