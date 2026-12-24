# Baseline Version

| Field | Value |
|---|---|
| Service | `epmp-ai` (`SVC-AI-001`) |
| Baseline version | `0.1` (as-is POC, documented 2026-11-14) |
| Application version | `0.0.1-SNAPSHOT` |
| API version | `/api/v1` |
| Service design | `SERVICE-DESIGN.md` 0.1 Draft |
| Contract | `openapi.yaml` (as-is) |
| Database | `schema.sql` (reference) and Flyway `V1__baseline_vector_store.sql` |
| Approval | Pending (Architect, DBA/API owner) |

## Rules
- Baseline files describe the deployed service. Change them only when a delta from `90_project-context/changes/` is merged and released.
- Each merged delta raises the baseline version here and records the CR ID.

## Applied deltas
| Baseline version | CR | Date | Migration |
|---|---|---|---|
| 0.1 | none | | `V1__baseline_vector_store.sql` |
