# UCxx - Delta Specification

## Baseline and Objective

- Parent/foundational use case and version: `<UC/version>`
- Baseline service design/API/DDL versions: `<versions>`
- Business reason for delta: `<reason>`

## Change Inventory

| Delta ID | Requirement | Type | Affected component | Compatibility | Acceptance criterion |
|---|---|---|---|---|---|
| DELTA-UCxx-001 | `<change>` | `Add/Modify/Deprecate` | `<area>` | `<impact>` | `<criterion>` |

## Impact Analysis

UI, domain rules, service interfaces, events, data, integrations, security, NFRs, tests, analytics and operations: `<details>`.

## Backward Compatibility and Rollout

- Existing behavior preserved: `<how>`
- Versioning/feature flag/consumer migration: `<approach>`
- Data backfill/reconciliation: `<approach>`
- Rollout and rollback trigger: `<details>`

## Delta Scenarios and Tests

```gherkin
Given <baseline state>
When <new or changed action>
Then <delta outcome>
And <unchanged behavior remains valid>
```

Approval: Product `<name/date>`; Service Owner `<name/date>`; Architect `<name/date>`; QA/Security `<name/date>`.

