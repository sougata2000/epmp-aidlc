# Code Review Checklist

> **Source:** `250201_DE_DPMO_DGV_421_CHK_Define_Code Review Checklist.xlsx`
> **Classification:** Internal
> **Reference:** 31e-CL/PM/HDCV/FSOFT 1/1

---

## Guidelines

| Guideline | Responsibility |
|---|---|
| Owner of this document in the project | PM |
| Who will use this document? | Developer, Reviewer |
| At what stage of SDLC should this be used? | Before releasing code |
| Who will verify and when? | PM at the time of code release |
| Where is this document saved in VSS? | `14_Coding and Unit Testing` |
| When to refer to this document? | Post-production issues / defects |

**Process rules:**
- Review must be planned — **PM**
- Review must be done by the Subject Matter Expert
- Defect should be logged
- Defect should be closed

---

## How to Use

Fill in the header fields below for each review session, then work through each section marking **Yes / No / N/A** for every item. Add remarks where relevant.

| Field | Value |
|---|---|
| Project ID | |
| Reviewer(s) | |
| Review Date | |
| Effort Spent on Review (man-hours) | |

---

## Checklist

### 1. General

| # | Question | Yes | No | N/A | Remark | Priority |
|---|---|:---:|:---:|:---:|---|---|
| G-01 | Does the code follow the Coding Standards? | ☐ | ☐ | ☐ | | |
| G-02 | Is the code self-documenting? Is it possible to understand the code from reading it? | ☐ | ☐ | ☐ | | |

---

### 2. Commenting

| # | Question | Yes | No | N/A | Remark | Priority |
|---|---|:---:|:---:|:---:|---|---|
| C-01 | Are comments up to date? | ☐ | ☐ | ☐ | | |
| C-02 | Are comments clear and correct? | ☐ | ☐ | ☐ | | |

---

### 3. Source Code

| # | Question | Yes | No | N/A | Remark | Priority |
|---|---|:---:|:---:|:---:|---|---|
| SC-01 | Does each operation have a name that describes what the operation does? | ☐ | ☐ | ☐ | | |
| SC-02 | Do the parameters have descriptive names? | ☐ | ☐ | ☐ | | |
| SC-03 | Is nesting of loops minimised? | ☐ | ☐ | ☐ | | |
| SC-04 | Are the variables well named? | ☐ | ☐ | ☐ | | |
| SC-05 | Each time code is updated, is a description of the change available in the comments? | ☐ | ☐ | ☐ | | |
| SC-06 | Does the function name have meaning? | ☐ | ☐ | ☐ | | |
| SC-07 | Is exception handling used in the code? | ☐ | ☐ | ☐ | | |
| SC-08 | Are hard-coded values avoided in the code? | ☐ | ☐ | ☐ | | |
| SC-09 | Specific block / logic of code checked *(mention in Remark)* | ☐ | ☐ | ☐ | | |

---

### 4. Performance

| # | Question | Yes | No | N/A | Remark | Priority |
|---|---|:---:|:---:|:---:|---|---|
| P-01 | Is `Page.IsPostBack` used to avoid executing code needlessly? | ☐ | ☐ | ☐ | | |
| P-02 | Is a `Finally` block used to dispose memory? | ☐ | ☐ | ☐ | | |
| P-03 | Is code released with `Set Debug=False` in the `web.config` file? | ☐ | ☐ | ☐ | | |
| P-04 | Are variables initialised with a default value? | ☐ | ☐ | ☐ | | |
| P-05 | Are session variables disposed when no longer usable? | ☐ | ☐ | ☐ | | |
| P-06 | Is `StringBuilder` used to concatenate string values? | ☐ | ☐ | ☐ | | |
| P-07 | Are connection objects closed properly? | ☐ | ☐ | ☐ | | |

---

### 5. Security

| # | Question | Yes | No | N/A | Remark | Priority |
|---|---|:---:|:---:|:---:|---|---|
| S-01 | Are both client-side and server-side validations performed in the code? | ☐ | ☐ | ☐ | | |
| S-02 | Is data validated for type, length, format, and range? | ☐ | ☐ | ☐ | | |
| S-03 | Is CAPTCHA used on the required pages? | ☐ | ☐ | ☐ | | |
| S-04 | Are parameterised queries used in the code to avoid SQL injection? | ☐ | ☐ | ☐ | | |
| S-05 | Is a page-level authentication mechanism followed in the code? | ☐ | ☐ | ☐ | | |
| S-06 | Is an encryption mechanism used in the code for passwords / query strings? | ☐ | ☐ | ☐ | | |
| S-07 | Is a custom error page implemented? | ☐ | ☐ | ☐ | | |

---

## Review Outcome

**Comments:**

> *(Free text — add any general observations, patterns noticed, or overall code quality notes)*

**Suggestions:**

> *(Free text — improvements, refactoring recommendations, or follow-up actions)*

**Verdict:**

- [ ] **Pass** — Code meets all applicable standards; no blocking issues
- [ ] **Review Again** — Issues found; rework required before merge
- [ ] **Other** — *(explain in Comments)*

---

*Document Classification: Internal*
