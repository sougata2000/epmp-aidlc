# Test Plan: Release-01

Status: Draft. No test has been run in this folder. Standards: `00_global/TESTING-STANDARDS.md`.

## Scope
Phase 0 foundation (`IMPLEMENTATION-PLAN.md`, GEN-001..GEN-015) and the use cases drafted in `90_project-context/use-cases/` (UC09, UC12, UC15).

## Entry criteria
- SPEC for each use case in scope approved by the Product Owner.
- Flyway migrations apply cleanly.
- Test environment has PostgreSQL with pgvector and the approved model route (Q-AI-02).

## Exit criteria
- All Must tests pass with linked evidence. Thresholds: TBC.
- No open Critical or High defect or security finding.
- Traceability matrix has no unexplained gap.

## Test cases
| Test ID | Traces (BR / SC / GEN) | Level | Data | Expected result | Automated | Status |
|---|---|---|---|---|---|---|
| TEST-GEN-001 | GEN-001 | Integration | Container build, case-sensitive file system | Properties load from the configuration file | Yes | Planned |
| TEST-GEN-002 | Flyway baseline | Integration | Empty PostgreSQL with pgvector | `V1` applies; `vector_store` and index exist | Yes | Planned |
| TEST-GEN-003 | Flyway baseline | Integration | Database already initialised by Spring AI | `V1` applies without error (idempotent) | Yes | Planned |
| TEST-UC09-001 | `<BR/SC>` | `<level>` | `<data>` | `<result>` | `<Y/N>` | Planned |

Add rows per scenario once each SPEC is approved.

## GenAI evaluation
| Set | Use case | Measure | Threshold | Status |
|---|---|---|---|---|
| Preserved facts | UC09 | Names, IDs, dates, amounts unchanged | TBC | Planned |
| Groundedness | UC12 | Answer supported by retrieved context; refusal when insufficient | TBC | Planned |

## Environments and tools
JUnit 5, Spring Boot Test, Testcontainers (to be added), PostgreSQL with pgvector, Ollama. Environments: TBC.

## Defects and results
| Defect | Test | Severity | Status |
|---|---|---|---|
| | | | |
