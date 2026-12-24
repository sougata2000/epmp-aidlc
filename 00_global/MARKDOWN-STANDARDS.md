# Markdown Standards

## Purpose

Use this standard for every Markdown document in this repository. Documents must be easy for an AI agent and a human reviewer to locate, interpret, update and trace.

## Required structure

1. Start with one H1 title that states the document type and subject.
2. Add a short purpose and scope paragraph immediately below the title.
3. Add `Status`, `Owner`, `Version`, and `Last updated` when the document is governed, approved, or used as a delivery artefact.
4. Use stable H2 sections. Use H3 only for subsections and named scenarios.
5. Use tables for parallel fields, checklists for independent controls, and numbered steps for ordered procedures.
6. Give requirements, scenarios, tests, decisions, risks and controls stable IDs.
7. Link to authoritative documents with relative paths. Do not duplicate changing facts across documents.
8. Mark unknowns as `TBC` and open decisions as `Open`; do not imply approval or implementation.
9. End governed documents with `## References` and, when applicable, `## Approval`.

## Content rules

- Write one requirement, decision or action per paragraph or table row.
- Use direct, testable language: state the actor, condition, action and expected result.
- Separate current state, target state and evidence.
- Keep project-specific artefacts under `90_project-context/` and reusable guidance under `00_global/`.
- Keep secrets, credentials, personal data and generated build output out of Markdown.
- Preserve existing stable IDs when editing. Add a change note when an ID or contract changes.

## Review checklist

- [ ] The title and purpose identify the document.
- [ ] Scope, status and ownership are clear.
- [ ] Requirements and decisions have stable IDs where traceability is needed.
- [ ] Links resolve from the document location.
- [ ] Security, test evidence and approval status are explicit.
- [ ] No secrets or project-generated temporary files are included.
