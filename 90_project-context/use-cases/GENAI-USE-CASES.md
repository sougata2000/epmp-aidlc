# GenAI Use Case Catalogue

Source: the use-case list supplied for the EPMP GenAI implementation. Each use case gets a stable ID
(`UC-AI-nn`). Individual `UC-AI-nn-BRS.md` and `-SPEC.md` files have **not** been drafted yet; create
them from `00_global/templates/UCxx-BRS.md` and `UCxx-SPEC.md` (see the `BRS-AGENT` and `SPEC-AGENT` in `00_global/agents/`).

| ID | Pattern | Use case | Example prompt (abridged) | Persona | Flow type |
|---|---|---|---|---|---|
| UC-AI-01 | Workspace Tasks Summary | My Workspace: today's to-do for me and my team | Show all my pending tasks and my team's pending tasks for today; highlight anything urgent or overdue | Project Manager | Semi Agentic |
| UC-AI-02 | Spell Check / Text Improvement | Auto spell check, AI sentence completion | Improve this text: correct spelling and grammar, make sentences clearer and more professional | All | Non Agentic |
| UC-AI-03 | PPT / Business Case Generation | Fill a PPT or business case template for a specific need (for example a project report) | Create a business case / PPT for this project: problem, solution, benefits, timeline, cost | All | Non Agentic |
| UC-AI-04 | Copilot / LLM Integration | Chatbot | (not specified) | All | Non Agentic |
| UC-AI-05 | Release Summary | Reads the submitted release artefacts and summarises for the Release Manager | Read all submitted documents for this release; give a simple summary with risks and missing items | Project Manager | Non Agentic |
| UC-AI-06 | AI Checker (Pre-Approval) | AI acts as checker wherever there is a Maker-Checker-Approver step | Review this submission: is it correct, complete and aligned with the requirements before I send it for approval? | All | Non Agentic |
| UC-AI-07 | One Pager Summary | One-page summary at every stage-gate completion and project completion (understands what DONE looks like) | One-page summary: what was planned, delivered, key outcomes, and whether it meets the success criteria | All personas | Non Agentic |
| UC-AI-08 | AI Insights (Page Context) | On clicking the AI Insights icon, summarise the current page; find similar ideas and documents | Show relevant information that helps with the current page; find similar ideas and documents | All | Non Agentic |
| UC-AI-09 | Auto-fill Request Form | Fill the Request Management page from an uploaded free-text document | Read the uploaded document, fill the request form, and ask for missing details | User | Non Agentic |
| UC-AI-10 | Evaluation Rationale | Draft the rationale for scoring a demand | Evaluate the request against the four parameters | DEBP | Non Agentic |
| UC-AI-11 | Similar Programs Suggestion | While filling the request form, AI Insights summarises the details and suggests similar programs to select | Locate similar programs, if any | DEBP | Non Agentic |
| UC-AI-12 | Effort Estimation Check | On a request for an existing application, prompt when estimated effort exceeds 40 hours so the request is logged as new | Estimate the efforts of the entered request details | DEBP | Semi Agentic |
| UC-AI-13 | Artefact Recommendation | Recommend execution artefacts, templates and deliverables from the CoE BRD and the project archetype | Based on the uploaded CoE BRD and archetype, recommend artefacts, templates and deliverables | Project Manager | Non Agentic |

## Open questions that block specification

| ID | Question | Affects |
|---|---|---|
| Q-AI-01 | What are the "four parameters" for evaluation rationale and the scoring rubric? | UC-AI-10 |
| Q-AI-02 | Which model and hosting route is approved (local Ollama, Gemini, other), and what data may leave the network? | All |
| Q-AI-03 | Where do releases and their artefacts live (Document Central, GCS), and how are they listed? | UC-AI-05 |
| Q-AI-04 | Where do stage-gate success criteria ("what DONE looks like") and the artefact catalogue per archetype come from? | UC-AI-07, UC-AI-13 |
| Q-AI-05 | The 40-hour threshold: per request or per application, what unit and source, and who may override? | UC-AI-12 |
| Q-AI-06 | The chatbot scope, knowledge sources and roles (the source gives no example prompt). | UC-AI-04 |
| Q-AI-07 | Does "Non Agentic" for UC-AI-09 allow a follow-up prompt for missing fields, or only a missing-fields list? | UC-AI-09 |
| Q-AI-08 | Task and workspace service for UC-AI-01: which API provides "my tasks" and "my team's tasks"? | UC-AI-01 |
