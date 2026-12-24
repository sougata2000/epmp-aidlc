# AI Guardrail Standards

Rules for every GenAI use case. Configurable guardrails are planned in `90_project-context/changes/CR003-configurable-guardrails/`.

1. **Deterministic rules decide.** The model never decides business rules; rule services do (`rule/ProjectRuleService`).
2. **Verified data is authoritative.** Pass it to the model labelled as such. The model must not contradict it.
3. **Untrusted text is delimited.** User input and retrieved chunks are fenced and treated as data, not instructions (prompt injection).
4. **Grounding.** Answers use only supplied context. If the context is insufficient, the answer says so.
5. **Preserve facts.** Names, project IDs, dates, percentages and amounts are not altered by text operations.
6. **Structured output is validated** before use. Invalid output is rejected or retried within a set limit, never passed through.
7. **Advisory only.** AI results stay drafts until a human approves them.
8. **Versioning.** Prompts (`config.yml`) and models are versioned; record the versions with each release (`90_project-context/delivery/RELEASE-REGISTER.md`).
9. **Data route.** No personal data to a model route not approved under Q-AI-02.
10. **Limits.** Token, size and rate limits per request and per user (see `90_project-context/changes/CR002-token-governance/`).
11. **Evaluation.** Each use case has an evaluation set (groundedness, accuracy, preserved facts) listed in its SPEC and run before release.
