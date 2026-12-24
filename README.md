# EPMP AI-Assisted Development

Shared guidance for consistent, standards-driven AI-assisted code generation and review for the Enterprise Project Management Platform (EPMP).

The project follows the EPMS AI-DLC flow (`EPMS_AI_DLC_Template_Pack`): specification-driven delivery
with stable IDs, human approval gates and traceability. AI may draft artefacts; the named human
approver stays accountable (`90_project-context/delivery/Release-01/REVIEW-AND-SIGNOFF.md`).

## Layout
| Path | Purpose | Status |
|---|---|---|
| `00_global/` | Reusable standards, security controls, agent instructions, templates and tool-specific guidance | Governing guidance |
| `00_global/agents/` | Role-specific AI agents for requirements, design, implementation, testing and review | Reusable |
| `00_global/templates/` | Standard artefact templates | Reusable |
| `00_global/.kiro/` | Kiro steering and secure-code-writer skill | Tool integration |
| `90_project-context/` | EPMP-specific inputs, use cases, service design, changes and delivery records | Project material |
| `90_project-context/use-cases/` | Use-case catalogue and specifications | Project material |
| `90_project-context/service/` | Baseline service design and contracts | Project material |
| `90_project-context/changes/` | Change-request deltas | Project material |
| `90_project-context/delivery/` | Release plans, tests, traceability and approvals | Project material |
| `00_global/agents/` | `BRS`, `SPEC`, `DESIGN`, `IMPLEMENTATION`, `TEST` agents, plus `CONTRACT`, `DELTA`, `TRACEABILITY`, `REVIEW-COORDINATOR` | `TEST-AGENT` new; others moved from `.kiro/agents/` |
| `00_global/templates/` | `UCxx-BRS.md`, `UCxx-SPEC.md`, `UCxx-DELTA-SPEC.md` | Templates |
All Markdown documents should use one title, a short purpose/scope paragraph, stable headings, explicit status/owner where applicable, and a final references or approval section. Keep generated or project-specific documents under `90_project-context/`; keep reusable rules and templates under `00_global/`.
| `epmp-ai/` | Spring Boot 4.1.1, Java 21, Spring AI 2.0.1, Ollama (Qwen3 4B, nomic-embed-text), pgvector, Flyway | Working POC, not production-ready |
| `epmp-ai-web/` | React planning workspace with server-side rendering and an HTTP proxy to the Java service | Working POC |
## Recommended sequence

| Stage | Artefacts | Gate |
|---|---|---|
| Foundation (Phase 0) | Harden `epmp-ai`: items GEN-001..GEN-014 in `90_project-context/delivery/Release-01/IMPLEMENTATION-PLAN.md` | Architecture and Security |
| Per use case | `UC-AI-nn` BRS, then SPEC (use `BRS-AGENT`, `SPEC-AGENT`) | Business, then Product/Architect/QA/Security |
| Design and contract | Update `90_project-context/service/*` or add `90_project-context/changes/CRnnn-<slug>/` | Architect, DBA/API owner |
| Build and verify | Code, Flyway migration, tests (`TEST-PLAN.md`), evidence; update the traceability matrix | Definition of Done |

## Getting started

```bash
cd epmp-logging
./mvnw -pl epmp-logging-gcs -am install
cd ../epmp-ai
export DB_PASSWORD='<local postgres password>'   # the committed source no longer carries it
./mvnw clean test
./mvnw spring-boot:run                             # needs Postgres (epmp db, pgvector) and Ollama on :11434
```

The schema is created by Flyway at start-up. Prerequisites: PostgreSQL with the `vector` extension, and Ollama with `qwen3:4b-instruct` and
`nomic-embed-text` pulled.

The Java service inherits from the sibling `epmp-parent/pom.xml` and uses the shared logging libraries from `epmp-logging`.
Build its Docker image from `epmp-ai` with both sibling directories as named build contexts.

```bash
docker buildx build --load \
  --build-context epmp-parent=../epmp-parent \
  --build-context epmp-logging=../epmp-logging \
  -t epmp-text-ai .
```

## Project plan builder

With the Java service running, start the React SSR workspace in a second terminal from the workspace root, which contains both `epmp-ai` and `epmp-ai-web`. It requires Node.js 22.12 or later.

```bash
cd epmp-ai-web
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
The WBS and risk endpoints are documented in [OpenAPI](90_project-context/service/openapi.yaml). Planning uses the POC's existing
unauthenticated service. Run it in a trusted environment with test data.

## Known issues carried over from the POC

See `90_project-context/use-cases/GENAI-COVERAGE.md` section 3 (defects D-01..D-07). The two most important:
the vector-store filter is built by string concatenation, and the configuration file is named
`Application.yml` (capital A), which Spring Boot will not load on a case-sensitive file system.
The database password in the copied `Application.yml` was replaced with `${DB_PASSWORD}`; the
original POC folder still contains the real value, so rotate it if it is used anywhere shared.

## Definition of Ready / Done

Ready: outcome, actors, scope, acceptance criteria, dependencies, data classification, NFRs and
approvers agreed; blocking open questions closed. Done: acceptance criteria and NFRs pass with linked
evidence; security, observability and rollback validated; traceability has no unexplained gaps; human
approvals recorded.
