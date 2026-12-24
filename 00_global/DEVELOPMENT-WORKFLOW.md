# AI Coding Agent Instructions

## Mission

Implement approved specifications safely and incrementally. The approved specification, service design, OpenAPI and DDL are authoritative; do not invent business rules.

## Repository Map

| Area | Path | Purpose |
|---|---|---|
| Frontend | Not created yet (use `.kiro/skills/epms-react-ui-builder`) | React application |
| Backend | `epmp-ai/` | Spring Boot GenAI service |
| Contracts | `90_project-context/service/openapi.yaml`, `90_project-context/changes/` | OpenAPI (baseline = as-is) |
| Database | `epmp-ai/src/main/resources/db/migration` (Flyway); `90_project-context/service/schema.sql` is the reference | pgvector store |
| Tests | `epmp-ai/src/test/` | Automated tests (one context-load test today) |
| Plan | `90_project-context/delivery/Release-01/IMPLEMENTATION-PLAN.md` | Ordered work with trace IDs |

## Required Workflow

1. Read the applicable use-case specification and traceability IDs.
2. Inspect existing patterns and affected contracts.
3. State assumptions and produce a small implementation plan.
4. Implement the smallest coherent change.
5. Run formatting, static analysis, unit, integration, contract and security tests.
6. Update documentation and traceability.
7. Summarize changes, evidence, residual risks and rollback.

## Guardrails

- Never bypass authentication, authorization, validation or audit controls.
- Never expose secrets, personal data or tokens in source, prompts or logs.
- Do not make breaking API/schema changes without approved versioning/migration.
- Preserve tenant and transaction boundaries.
- Do not delete or overwrite user work without explicit approval.
- Ask when the specification is ambiguous or conflicts with an approved contract.

## Engineering Standards

- Java/Spring Boot: Java 21, Spring Boot 4.1.1, Spring AI 2.0.1; follow `.kiro/skills/springboot-secure-code-writer` (including `references/vapt-controls.md`).
- React/TypeScript: follow `.kiro/skills/epms-react-ui-builder`.
- Testing thresholds: TBC per use case; unit, retrieval, contract and security tests are required (GEN-015).
- Required checks: `cd epmp-ai && ./mvnw clean test` (not yet run in this folder); dependency and secret scans in CI.
- Error model, logging, correlation and idempotency: RFC 7807 problem details, sanitised structured logs, `X-Correlation-ID`, `Idempotency-Key` for state-changing calls.
- GenAI rules: the model never decides business rules (use deterministic rules); verified data is passed as authoritative; untrusted text and retrieved chunks are delimited; model output is validated (structured output); AI results are advisory until a human approves; prompts and models are versioned; never send personal data to a model route that has not been approved (Q-AI-02).

## Human Approval Gates

Business rules and UX -> Product Owner; contracts/domain model -> Architect/Service Owner; security/privacy -> Security; schema/migration -> DBA; production release -> Release Authority.

