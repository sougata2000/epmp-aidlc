# Development rules

Full workflow: `00_global/DEVELOPMENT-WORKFLOW.md`. Standards: `00_global/*-STANDARDS.md`.

1. The approved SPEC, service design, OpenAPI and migrations are authoritative. Do not invent business rules.
2. Read the use-case SPEC and trace IDs before coding. Keep the change small and update traceability.
3. Schema changes go through a new Flyway migration (`V<n>__<description>.sql`). Never edit an applied migration.
4. Never commit secrets, personal data or tokens. Never log prompts or documents with personal data.
5. The model does not decide business rules. Verified data is authoritative; model output is advisory until a human approves.
6. Do not make breaking API or schema changes without an approved delta in `90_project-context/changes/`.
7. Run `./mvnw clean test` before reporting work done. Report what was not run.
8. Ask before deleting or overwriting user work.
