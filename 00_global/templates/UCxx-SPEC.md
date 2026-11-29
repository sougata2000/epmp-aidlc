# UCxx-SPEC - Executable Use-Case Specification

## References

BRS `<link/version>`; architecture `<link/version>`; designs `<links>`.

## Behaviour

### Scenario SC-UCxx-001: `<name>`

```gherkin
Given <initial context>
And <authorization/data condition>
When <actor action>
Then <observable outcome>
And <audit/event/state outcome>
```

### Error and Boundary Scenarios

| Scenario ID | Condition | Expected status/error | State change | Retry allowed |
|---|---|---|---|---|
| SC-UCxx-E01 | `<condition>` | `<response>` | `None/<state>` | `Yes/No` |

## Functional Contract

| Requirement ID | Input | Validation/rule | Processing | Output/state/event |
|---|---|---|---|---|
| BR-UCxx-001 | `<input>` | `<rules>` | `<logic>` | `<result>` |

## UI/API/Data Impact

- Screens and states: `<details>`
- APIs and events: `<operations and schema refs>`
- Entities and migrations: `<details>`
- Backward compatibility: `<details>`

## Security and Audit

Threats, role/policy matrix, field-level restrictions, audit events, privacy and abuse/rate limits: `<details>`.

## NFR Verification

| NFR ID | Workload/setup | Pass criterion | Test/evidence location |
|---|---|---|---|
| NFR-UCxx-001 | `<setup>` | `<criterion>` | `<link>` |

## Test Matrix and Open Questions

| Test ID | Scenario/requirement | Test level | Data | Expected result | Automated? |
|---|---|---|---|---|---|
| TEST-UCxx-001 | `<IDs>` | `Unit/Integration/Contract/E2E` | `<data>` | `<result>` | `Yes` |

Open questions: `<owner, due date, resolution>`.

Validation: Product `<name/date>`; Architect `<name/date>`; QA `<name/date>`; Security `<name/date>`.

