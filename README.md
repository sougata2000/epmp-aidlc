# EPMP GenAI: AI-DLC Project

AI-assisted capabilities for the Enterprise Project Management Platform (EPMP): text improvement,
document Q&A (RAG), and the 13 GenAI use cases in `01_use_case/GENAI-USE-CASES.md`.

The project follows the EPMS AI-DLC flow (`EPMS_AI_DLC_Template_Pack`): specification-driven delivery
with stable IDs, human approval gates and traceability. AI may draft artefacts; the named human
approver stays accountable (`04_delivery/Release-01/REVIEW-AND-SIGNOFF.md`).

## Layout
| Path | Purpose | Status |
|---|---|---|
| `.kiro/steering/` | Project-level instructions for Kiro: `product.md`, `tech.md`, `structure.md`, `development-rules.md` | Draft |
| `.kiro/skills/` | `springboot-secure-code-writer` (with VAPT controls) | Copied |
| `00_global/` | Architecture, coding, security, AI-guardrail and testing standards, development workflow, code-review checklist | Tailored to this project (as-is facts; unknowns marked TBC) |
| `00_global/agents/` | `BRS`, `SPEC`, `DESIGN`, `IMPLEMENTATION`, `TEST` agents, plus `CONTRACT`, `DELTA`, `TRACEABILITY`, `REVIEW-COORDINATOR` | `TEST-AGENT` new; others moved from `.kiro/agents/` |
| `00_global/templates/` | `UCxx-BRS.md`, `UCxx-SPEC.md`, `UCxx-DELTA-SPEC.md` | Templates |
| `01_use_case/` | `GENAI-USE-CASES.md`, `GENAI-COVERAGE.md`; one folder per use case (`UC09`, `UC12`, `UC15`) with BRS and SPEC | BRS/SPEC are unfilled templates |
| `02_service/` | `SERVICE-DESIGN.md`, `openapi.yaml`, `schema.sql`, `BASELINE-VERSION.md` for the **current** service (baseline) | Baseline, Draft |
| `03_delta/` | One folder per change request (`CR001`..`CR003`): delta spec, design, OpenAPI, schema | Skeletons |
| `04_delivery/` | `RELEASE-REGISTER.md`; `Release-01/` with implementation plan, traceability matrix, test plan, sign-off | Draft; all gates Pending |
| `epmp-ai/` | Spring Boot 4.1.1, Java 21, Spring AI 2.0.1, Ollama (Qwen3 4B, nomic-embed-text), pgvector, Flyway | Working POC, not production-ready |
## Recommended sequence

| Stage | Artefacts | Gate |
|---|---|---|
| Foundation (Phase 0) | Harden `epmp-ai`: items GEN-001..GEN-014 in `04_delivery/Release-01/IMPLEMENTATION-PLAN.md` | Architecture and Security |
| Per use case | `UC-AI-nn` BRS, then SPEC (use `BRS-AGENT`, `SPEC-AGENT`) | Business, then Product/Architect/QA/Security |
| Design and contract | Update `02_service/*` or add `03_delta/CRnnn-<slug>/` | Architect, DBA/API owner |
| Build and verify | Code, Flyway migration, tests (`TEST-PLAN.md`), evidence; update the traceability matrix | Definition of Done |

## Getting started

```bash
cd epmp-ai
export DB_PASSWORD='<local postgres password>'   # the committed source no longer carries it
./mvnw clean test
./mvnw spring-boot:run                             # needs Postgres (epmp db, pgvector) and Ollama on :11434
```

The schema is created by Flyway at start-up. Prerequisites: PostgreSQL with the `vector` extension, and Ollama with `qwen3:4b-instruct` and
`nomic-embed-text` pulled.

The Java service inherits from `../../epmp-parent/pom.xml` relative to the `epmp-ai` directory.
To build its Docker image, run this command from `epmp-ai` with the parent directory as a named build context.

```bash
docker buildx build --load --build-context epmp-parent=../../epmp-parent -t epmp-text-ai .
```

## Project plan builder

With the Java service running, start the React SSR workspace in a second terminal. It requires Node.js 22.12 or later.

```bash
cd epmp-ai/web
npm ci
npm run build
npm start
```

Open [the planning workspace](http://127.0.0.1:5173). Enter a project name, description, and start and end dates.
The local Ollama model produces schema-constrained drafts. The WBS streams into its table first, with suggested
dates calculated within the project and phase windows.
The risk register uses the saved WBS and streams into the adjacent table.
The URL updates when each draft is saved, so reloading it server-renders the saved results.

The UI listens on `127.0.0.1:5173` by default. Set `EPMP_API_URL` if the Java API is running at a different address.
The WBS and risk endpoints are documented in [OpenAPI](02_service/openapi.yaml). Planning uses the POC's existing
unauthenticated service. Run it in a trusted environment with test data.

## Known issues carried over from the POC

See `01_use_case/GENAI-COVERAGE.md` section 3 (defects D-01..D-07). The two most important:
the vector-store filter is built by string concatenation, and the configuration file is named
`Application.yml` (capital A), which Spring Boot will not load on a case-sensitive file system.
The database password in the copied `Application.yml` was replaced with `${DB_PASSWORD}`; the
original POC folder still contains the real value, so rotate it if it is used anywhere shared.

## Definition of Ready / Done

Ready: outcome, actors, scope, acceptance criteria, dependencies, data classification, NFRs and
approvers agreed; blocking open questions closed. Done: acceptance criteria and NFRs pass with linked
evidence; security, observability and rollback validated; traceability has no unexplained gaps; human
approvals recorded.
