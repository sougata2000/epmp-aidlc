# Frontend Architecture

## Scope and Decisions

| Topic | Standard / decision | Rationale |
|---|---|---|
| Framework | `React + TypeScript <version>` | `<rationale>` |
| Rendering/deployment | `<SPA/SSR; Nginx/GKE>` | `<rationale>` |
| State/data fetching | `<standard>` | `<rationale>` |
| Design system | `<standard>` | `<rationale>` |

## Structure

`app shell -> routes -> feature modules -> shared UI -> API client`, with domain logic outside presentational components.

## Contracts and Security

- Generate or validate clients against approved OpenAPI.
- Use secure cookies/OIDC pattern; do not store sensitive tokens in local storage.
- Enforce route and action visibility for usability; backend remains authoritative for authorization.
- Apply CSP, output encoding, input validation and dependency scanning.

## User Experience Standards

Accessibility target `<WCAG level>`, responsive breakpoints, loading/empty/error states, localization, telemetry and browser support: `<details>`.

## Testing and Performance

| Layer | Scope | Tool | Exit target |
|---|---|---|---|
| Unit/component | Logic and UI states | `<tool>` | `<target>` |
| Contract | API compatibility | `<tool>` | `100% critical endpoints` |
| E2E | Critical journeys | `Playwright` | `<target>` |
| Performance | Core Web Vitals/bundle | `<tool>` | `<budget>` |

## Deployment

Build, runtime configuration, caching, CDN/Nginx, health checks, observability, rollout and rollback: `<details>`.

