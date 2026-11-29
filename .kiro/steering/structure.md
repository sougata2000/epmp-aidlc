# Repository structure

| Path | Content |
|---|---|
| `.kiro/steering/` | Project-level instructions for Kiro (this folder) |
| `.kiro/skills/` | Reusable skills (`springboot-secure-code-writer`) |
| `00_global/` | Architecture, standards, workflow, `agents/` (BRS, SPEC, DESIGN, IMPLEMENTATION, TEST and others), `templates/` |
| `01_use_case/` | Use-case catalogue and coverage; one folder per use case with `UCnn-BRS.md` and `UCnn-SPEC.md` |
| `02_service/` | Baseline (as-is) service design, `openapi.yaml`, `schema.sql`, `BASELINE-VERSION.md` |
| `03_delta/` | One folder per change request (`CRnnn-<slug>`): delta spec, design, OpenAPI and schema |
| `04_delivery/` | `RELEASE-REGISTER.md` and one folder per release/sprint (plan, traceability, test plan, sign-off) |
| `epmp-ai/` | Implementation (Maven project) |

Baseline files in `02_service/` change only when a delta is merged into a new baseline version.
