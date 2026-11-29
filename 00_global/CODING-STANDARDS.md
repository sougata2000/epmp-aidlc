# Backend Foundation Framework

## Baseline

- Runtime: Java 21, Spring Boot 4.1.1, Spring AI 2.0.1.
- Architecture: domain-aligned modules using controller -> application -> domain -> adapter boundaries.
- API: REST/OpenAPI; events use versioned schemas.
- Persistence: PostgreSQL with Flyway migrations in `epmp-ai/src/main/resources/db/migration` (pgvector for embeddings; `V1` is the baseline); Redis only for approved cache/session uses.
- GenAI: model access only through `ChatClient`/`EmbeddingModel` behind ports; prompts in versioned configuration; structured output validated; evaluation sets per use case.

## Required Cross-Cutting Capabilities

| Capability | Standard | Validation |
|---|---|---|
| Authentication/authorization | OAuth2/OIDC, JWT validation, policy checks | Positive and negative tests |
| Error handling | Canonical problem-details model | Contract tests |
| Validation | Bean/domain validation | Boundary tests |
| Audit | Actor, action, resource, timestamp, outcome | Audit tests |
| Observability | Structured logs, metrics, traces, correlation ID | Dashboard/test evidence |
| Resilience | Timeouts, retry policy, circuit breaker, bulkhead | Fault-injection tests |
| Idempotency | Key and replay behavior for unsafe retries | Integration tests |

## Package Skeleton

```text
com.msil.epmp.epmp_ai/        # current POC layout: adapter, config, controller, exception, model, rag, rule, service
  api/                          # target layout per the Spring Boot skill
  application/
  domain/
  infrastructure/
  configuration/
```

## Delivery Controls

Configuration and secrets are externalized; database changes are backward-compatible; health probes are meaningful; images are minimal and non-root; SBOM, SAST, SCA, container/IaC scans and signed artefacts are required.

