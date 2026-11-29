# Requirements Traceability Matrix: EPMP GenAI

Status 2026-11-14: baseline only. Business requirements (BR-UC-AI-nn-nnn) and scenarios are **not yet
drafted**, so rows trace at use-case level. "Code" names what exists in `epmp-ai/`; "Evidence" is empty
because no test has been executed in this folder.

| Use case | Spec/scenario | Design component/decision | API/event | Table/migration | Code module | Test ID | Evidence | Status |
|---|---|---|---|---|---|---|---|---|
| UC-AI-01 | TBD | Task adapter, tool-calling (GEN-040..042) | None | None | None | TBD | None | Not started |
| UC-AI-02 | TBD | `TextImprovementService`, `PromptService` | `POST /api/v1/ai/text/process` | None | `service/TextImprovementService`, `controller/TextImprovementController`, `config.yml` | TBD | None | Partial |
| UC-AI-03 | TBD | Business-case generator (GEN-070..072) | None | None | None | TBD | None | Not started |
| UC-AI-04 | TBD | `RagService` (single turn) | `POST /api/v1/knowledge/ask` | `vector_store` | `rag/RagService`, `controller/KnowledgeController` | TBD | None | Partial |
| UC-AI-05 | TBD | Release summariser (GEN-060..062) | None | None | `rag/*` (foundation) | TBD | None | Foundation only |
| UC-AI-06 | TBD | Checker (GEN-055..057) | None | None | `rule/ProjectRuleService` (pattern) | TBD | None | Not started |
| UC-AI-07 | TBD | One-pager (GEN-063..065) | `POST /api/v1/ai/text/process` (`SUMMARY`, project facts only) | None | `service/TextImprovementService` | TBD | None | Foundation only |
| UC-AI-08 | TBD | Page insights (GEN-044..046) | None | `vector_store` (single-project filter) | None | TBD | None | Not started |
| UC-AI-09 | TBD | Form extraction (GEN-030..032) | `POST /api/v1/knowledge/documents` (indexes; does not extract fields) | `vector_store` | `rag/DocumentIngestionService` (Tika) | TBD | None | Foundation only |
| UC-AI-10 | TBD | Rationale (GEN-033..034) | None | None | None | TBD | None | Not started |
| UC-AI-11 | TBD | Similar programs (GEN-046..047) | None | `vector_store` | None | TBD | None | Foundation only |
| UC-AI-12 | TBD | Effort rule (GEN-035..036) | None | None | `rule/ProjectRuleService` (pattern) | TBD | None | Not started |
| UC-AI-13 | TBD | Artefact recommender (GEN-066..067) | None | None | None | TBD | None | Not started |

## Coverage rules

- Every approved business requirement maps to at least one test.
- Every API/schema change maps to an approved requirement and compatibility decision.
- Every NFR maps to a measurable verification method and evidence.
- Gaps must have an owner, rationale and closure date.

## Gaps

| Gap | Type | Owner | Rationale | Closure |
|---|---|---|---|---|
| No BRS/SPEC for UC-AI-01..13 | No Spec | TBC | Specifications not drafted | TBC |
| No tests beyond a context-load test | No Test | TBC | `src/test` has one test | TBC (GEN-015) |
| No NFR targets (latency, accuracy, cost) | No NFR | TBC | Not stated anywhere | TBC |
| Open questions Q-AI-01..08 | Decision | TBC | See `GENAI-USE-CASES.md` | TBC |
