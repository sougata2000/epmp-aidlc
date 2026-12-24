# Testing Standards

| Level | Scope | Tooling | Required for |
|---|---|---|---|
| Unit | Services, rules, prompt assembly | JUnit 5, Mockito | Every change |
| Integration | Controllers, persistence, Flyway migrations (against PostgreSQL + pgvector) | Spring Boot Test, Testcontainers (to be added) | Every endpoint and migration |
| Contract | Responses match `90_project-context/service/openapi.yaml` or the delta OpenAPI | OpenAPI validation in tests | Every API change |
| Retrieval/GenAI evaluation | Groundedness, preserved facts, refusal on insufficient context | Evaluation set per use case | Every GenAI use case |
| Security | Authn/authz negative tests, injection, prompt-injection cases | JUnit, SAST, SCA | Every release |

- Test IDs follow `TEST-UCnn-nnn` and link to scenario and BR IDs in the SPEC and `TRACEABILITY-MATRIX.md`.
- Coverage thresholds: TBC per use case (GEN-015).
- Command: `cd epmp-ai && ./mvnw clean test`. Current state: one context-load test only.
- Every release has a test plan: `90_project-context/delivery/Release-nn/TEST-PLAN.md`. Plans are written by `00_global/agents/TEST-AGENT.md`.
