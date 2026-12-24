# Security Standards

Applies to all code in `epmp-ai/`. Detailed controls: `.kiro/skills/springboot-secure-code-writer/SKILL.md` and
`references/vapt-controls.md`. Known defects (D-01..D-07): `90_project-context/use-cases/GENAI-COVERAGE.md` section 3.

| Area | Standard |
|---|---|
| Authentication/authorisation | OAuth2/OIDC with JWT validation; per-user and per-project authorisation (target; none today, GEN-006, GEN-007) |
| Input validation | Bean validation at every controller boundary; reject unknown fields and oversize input |
| Injection | Parameterised queries; no string-built vector-store filters (D-01) |
| Secrets | Environment or vault only; none in source, config files, prompts or logs |
| Errors | RFC 7807 problem details; no stack traces or internal messages to clients |
| Logging | Structured, sanitised, with `X-Correlation-ID`; no personal data or full prompts |
| Dependencies | SCA and SAST in CI; fix Critical/High findings before release; SBOM per build |
| Data egress | No personal or confidential data to a model route that is not approved (Q-AI-02) |
| Idempotency | `Idempotency-Key` on state-changing calls |

Security approval gate: `90_project-context/delivery/Release-01/REVIEW-AND-SIGNOFF.md` (Security/privacy).
