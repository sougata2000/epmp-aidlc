# AI Code Generation Prompt

## Purpose

Use this prompt when generating or correcting code in this repository. Replace the placeholders with the feature-specific information before submitting it to an AI coding agent.

## New feature implementation prompt

```text
You are the implementation agent for this repository.

Read and follow:
- 00_global/DEVELOPMENT-WORKFLOW.md
- 00_global/CODING-STANDARDS.md
- 00_global/SECURITY-STANDARDS.md
- 00_global/VAPT-SECURITY-CHECKLIST.md
- 00_global/TESTING-STANDARDS.md
- 00_global/CODE-REVIEW-CHECKLIST.md
- 00_global/agents/IMPLEMENTATION-AGENT.md

Feature:
<describe the feature and expected user outcome>

Authoritative inputs:
- Requirement: 90_project-context/use-cases/<path-to-BRS>.md
- Specification: 90_project-context/use-cases/<path-to-SPEC>.md
- Service design: 90_project-context/service/SERVICE-DESIGN.md
- API contract: 90_project-context/service/openapi.yaml
- Database contract: 90_project-context/service/schema.sql

Task:
1. Inspect the existing repository and identify the exact files and modules to change.
2. Do not invent requirements, endpoints, fields, permissions, or business rules.
3. Produce an implementation plan before changing code.
4. Implement the feature using the existing architecture and dependency direction.
5. Enforce authentication, authorization, input validation, secure error handling, safe logging, rate limiting, and secure headers.
6. Never place secrets, tokens, passwords, or sensitive data in source code, URLs, responses, or logs.
7. Use parameterized database access and allow-listed dynamic values.
8. Add or update unit, integration, API, negative-security, and regression tests.
9. Run the appropriate formatter, compiler, linter, security scans, and test suite.
10. Review the result against every applicable item in 00_global/VAPT-SECURITY-CHECKLIST.md.
11. Update traceability and implementation evidence.

Before editing, report:
- files to change
- assumptions
- unresolved questions
- security-sensitive decisions

After editing, report:
- files changed
- behavior implemented
- tests and commands run
- security controls verified
- remaining failures or risks
- rollback considerations
```

## Existing-code security correction prompt

```text
Review the existing implementation of <feature/module> against:
- 00_global/VAPT-SECURITY-CHECKLIST.md
- 00_global/SECURITY-STANDARDS.md
- 00_global/CODE-REVIEW-CHECKLIST.md

Find concrete defects and missing controls. For each finding, provide:
- control identifier
- affected file and method
- exploit or failure scenario
- severity
- recommended correction
- regression test

Then implement only the approved in-scope corrections, run the tests, and show evidence that the original issue is fixed.
```

## Usage rules

- Provide the exact repository path and technology stack.
- Name the authoritative requirement, specification, contract and test files.
- Ask the agent to inspect first, plan second, implement third and verify last.
- Require exact files, commands, test results and unresolved risks in the response.
- Keep project-specific artefacts under `90_project-context/` and reusable guidance under `00_global/`.
