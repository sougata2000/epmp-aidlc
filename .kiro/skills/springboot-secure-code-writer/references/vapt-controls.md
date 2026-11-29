# VAPT Controls for Spring Boot Services

Sources: `05 Data/VAPT/VAPT_Test_List.txt` and `05 Data/VAPT/VAPT_Reference.txt`. Control IDs match
`epms-react-ui-builder/references/security-controls.md`: **SM** session, **AC** access control,
**IV** input validation, **DP** data protection, **CS** communication, **EL** errors and logging,
**HS** HTTP, **XL** external libraries, **API** API security, **RF-n** Reference row n.
These controls apply **in addition to** V-01..V-17 and S-01..S-07 in `SKILL.md`.

> API names below follow Spring Security 6/7 conventions. They were not compiled in this
> repository: confirm method names against the version in the BOM and run the verification
> commands at the end. Items marked **INFRA** belong to Nginx/gateway/platform, not Java code.

## 1. Control matrix for the service

| IDs | Control | How to implement | Verify |
|---|---|---|---|
| SM-1, SM-7, SM-9 | Framework session management; only framework-generated ids | Use the servlet container / Spring Session; no custom session tokens | Review: no hand-rolled ids |
| SM-2, API-2 | Logout invalidates the session | `http.logout(l -> l.invalidateHttpSession(true).deleteCookies("EPMSSESSION").clearAuthentication(true))`; also revoke refresh tokens if used | Test: old cookie returns `401` after logout |
| SM-3, SM-4 | Idle and absolute timeout | `server.servlet.session.timeout` (idle); `AbsoluteSessionTimeoutFilter` (section 3) with `epms.security.session.absolute-timeout` | Test with a controllable clock |
| SM-5, SM-18 | Session id only in the cookie header | `server.servlet.session.tracking-modes: cookie` (no URL rewriting); never log the id; `Referrer-Policy` | Test: no `;jsessionid=` in any URL |
| SM-6, SM-8 | New session id on login and re-authentication | `http.sessionManagement(s -> s.sessionFixation(f -> f.changeSessionId()))` | Test: id differs before and after login |
| SM-10, SM-11, SM-12, SM-17, RF-10, HS-16, HS-17 | Cookie flags | `server.servlet.session.cookie.secure: true`, `http-only: true`, `same-site: strict` (or `lax` with a documented need), `path: /`, no `domain` unless SSO requires it | Test: `Set-Cookie` has `Secure; HttpOnly; SameSite` |
| SM-13 | No concurrent sessions from other machines | `sessionManagement(s -> s.maximumSessions(1).maxSessionsPreventsLogin(false))` (decision D7: confirm policy) | Test: second login ends the first |
| SM-14 | Expire sessions on password or privilege change | On change: `SessionRegistry.getAllSessions(principal, false).forEach(SessionInformation::expireNow)` | Test: session ends after role change |
| SM-15, DP-3 | Server-side session data secured | Store only what is needed; encrypt long-lived session stores; restrict access to the store | Review |
| SM-16 | Session ids not shared between users | One id per login; never reuse | Review |
| AC-1..AC-3, API-1, API-4 | Authorisation per object; never trust client ids | `@PreAuthorize("@access.canRead(#id, authentication)")` on every method that loads by id; resolve owner from `authentication`, never from a request field | Negative test per endpoint: another user's id returns `404`/`403` |
| AC-5, API-3 | CSRF token on state-changing calls; anti-brute-force | Keep Spring CSRF enabled with `HttpSessionCsrfTokenRepository`; expose `GET /auth/csrf` returning the token; lock out after N failed sign-ins with backoff, stricter than the general rate limit | Test: POST without token gives `403`; lockout after N attempts |
| AC-4 | No directory browsing | No static resource handlers for user data; `spring.web.resources.add-mappings: false` for API-only services | Request a directory path |
| AC-6, AC-7, AC-8 | Central RBAC/ABAC, audit, log denials | Permission codes in one enum/config; log every `AccessDeniedException` as a security event (section 4) | Test: denial writes a security log |
| IV-1, IV-6 | Reject invalid input; validate every parameter, header, cookie, JSON/XML body, upload | Bean Validation on DTOs, path and query params, `@RequestHeader`; `spring.jackson.deserialization.fail-on-unknown-properties: true` so unknown fields are rejected (never `@JsonIgnoreProperties(ignoreUnknown = true)`) | Fuzz tests per endpoint |
| IV-5 | Allow-list characters | `@Pattern(regexp = "^[A-Za-z0-9_-]{1,36}$")` for identifiers; no free-form values in paths | Boundary tests |
| IV-8 | Encoding attacks | Reject `%2e`, `%2f`, `%5c`, `%00`, double-encoded input: `StrictHttpFirewall` defaults plus a validator for free text | Test with `%252e%252e` |
| IV-2, IV-7, IV-9, API-7 | Uploads: content, extension, content type, size, magic number, malware scan, compression ratio | Section 5 | Test with spoofed and oversize files |
| IV-4, IV-10, RF-23, RF-30 | Output encoding; no SSTI/CSTI | JSON only; no server-side templates fed with user data; `HtmlUtils.htmlEscape` if HTML must be produced | XSS and SSTI payload tests |
| IV-11..19, HS-8..15, RF-1..5, 11, 12 | Security headers on every response | Section 2 (and Nginx for the shell) | `curl -I`, securityheaders, mxtoolbox |
| IV-20, HS-6, HS-7, RF-36 | CORS allow-list, never `*` with credentials | Section 2 | Test: unknown origin gets no CORS headers |
| DP-1, DP-2, DP-9 | Sensitive data inventory, retention, per-category access policy | Document sensitive fields per entity; scheduled purge job per retention rule; access policy per category | Purge job test |
| DP-4, DP-5, RF-1, RF-33 | No caching of sensitive responses | `cacheControl` header writer (`no-cache, no-store, max-age=0, must-revalidate`, `Pragma: no-cache`, `Expires: 0`) on all authenticated and API responses | Header test |
| DP-6..8, DP-13 | No docs, comments, source download | Production profile: Swagger UI and `/v3/api-docs` disabled or authenticated; actuator limited; no `spring-boot-devtools` in the production image; no source in the image | Request docs paths in prod |
| DP-10, RF-14 | Strong password and secret hashing | `Argon2PasswordEncoder` / `BCryptPasswordEncoder`; never MD5/SHA-1; keys from the secret manager | Review |
| DP-11 | Encrypted backups | Platform: encrypted storage with restricted access | INFRA |
| DP-14, XL-2, RF-18 | Third-party libraries current and trusted | Section 6 | CI gate |
| DP-15, DP-16 | Privacy-compliant third-party sharing; no sensitive data in URLs/headers | No identifiers of people in query strings; outbound calls carry only required fields; log redaction | Code review of adapters |
| CS-1..CS-7, RF-6, RF-7 | TLS everywhere, TLS 1.2+/1.3, strong AEAD ciphers, no fallback, valid certificates, key management | `server.ssl.enabled-protocols: TLSv1.3,TLSv1.2` and cipher list when terminating TLS in the service; TLS also for backend and database connections; keys in the secret manager. Usually INFRA (Nginx/gateway) | SSL Labs |
| EL-1 | Log the security event before and after the transaction | Section 4 | Test |
| EL-2 | Log fields | Timestamp, severity, security flag, user id, source IP, outcome, description, correlation id | Log schema test |
| EL-3, EL-5, EL-6, EL-8, API-11 | Protect, separate, rotate, review logs; SIEM | Separate `SECURITY`/`AUDIT` logger from application logs; file permissions and rotation; ship JSON to the SIEM | Ops review |
| EL-4, S-07 | No stack traces or sensitive data in errors | `GlobalExceptionHandler` returns Problem Details only (already in `SKILL.md`) | Test: no stack in body |
| EL-7 | Log injection | Strip CR/LF/control characters from user-derived values before logging (section 4) | Test with `\r\n` payload |
| EL-9 | Third-party logging checks | Log adapter calls with outcome and latency, not bodies | Review |
| HS-1 | Only defined HTTP methods | `StrictHttpFirewall.setAllowedHttpMethods(Set.of("GET","POST","PUT"))` (only those the API uses, decision D1); `TRACE`/`OPTIONS` blocked | `curl -X TRACE` is rejected |
| HS-2 | Content-Type with charset | `server.servlet.encoding.charset: UTF-8`, `force-response: true` | Header test |
| HS-4, HS-18, API-17 | No version disclosure | `server.server-header:` (empty); no `X-Powered-By`; Problem Details never include versions; `/api/v1/` only | Header test |
| HS-5, API-3, API-6, RF-46 | Rate limiting per MSIL policy; stricter on auth | Gateway/Nginx first; service-side Bucket4j or Resilience4j `RateLimiter` per principal and per IP; `429` + `Retry-After` (decision D8: policy values) | Load test |
| API-5, API-13, RF-37 | Only legitimate data in responses; no mass assignment | Response DTO records (never entities); request DTO allow-lists; no passwords or tokens in any response | Contract test for extra fields |
| API-8 | Escape for the target interpreter | Bind parameters; no string-built queries, commands or LDAP filters | Static analysis |
| API-9, API-15, API-16, API-17 | Document, hide, gateway, version | OpenAPI kept current (auth, errors, rate limits, CORS); internal endpoints not routed publicly; API gateway in front; `/api/v1` | Contract test |
| API-10, API-14 | No production data in non-production | Seed data are synthetic; non-prod environments get prod-grade security if real data is unavoidable | Process |
| API-12 | AES for sensitive data | AES-256-GCM, random 12-byte IV per encryption, key from secret manager (see V-13) | Unit test: IV differs |
| XL-1..XL-8 | Third-party governance | Section 6 | CI gate |
| RF-35 | JWT forgery / `none` algorithm | Resource server with `NimbusJwtDecoder.withJwkSetUri(...).jwsAlgorithm(SignatureAlgorithm.RS256)`; validate `iss`, `aud`, `exp`, `nbf` | Test: unsigned token rejected |
| RF-32, RF-42 | Request smuggling, host header injection | One parsing layer; validate `Host` against the canonical name (`ForwardedHeaderFilter` only behind a trusted proxy); never build links from `Host` | Test with a forged `Host` |
| RF-29, RF-40 | File inclusion, path traversal | No user input in file paths (V-03); storage keys are server-generated | Traversal tests |
| RF-41 | Prototype pollution | Not applicable server-side; relevant to Node BFFs only | n/a |

## 2. Security headers, CORS, firewall

```java
@Configuration
@EnableMethodSecurity
class WebSecurityConfig {

    @Bean
    SecurityFilterChain api(HttpSecurity http, EpmsSecurityProperties props) throws Exception {
        http
            .headers(h -> h
                .contentSecurityPolicy(csp -> csp.policyDirectives(
                    "default-src 'self'; object-src 'none'; form-action 'none'; frame-ancestors 'none'; report-to csp-endpoint"))
                .httpStrictTransportSecurity(hsts -> hsts.includeSubDomains(true).preload(true).maxAgeInSeconds(31_536_000))
                .frameOptions(f -> f.deny())
                .contentTypeOptions(Customizer.withDefaults())
                .xssProtection(x -> x.headerValue(XXssProtectionHeaderWriter.HeaderValue.ENABLED))   // RF-5, decision D3
                .referrerPolicy(r -> r.policy(ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
                .cacheControl(Customizer.withDefaults())   // no-cache, no-store, max-age=0, must-revalidate, Pragma, Expires
                .crossOriginOpenerPolicy(c -> c.policy(CrossOriginOpenerPolicyHeaderWriter.CrossOriginOpenerPolicy.SAME_ORIGIN))
                .crossOriginEmbedderPolicy(c -> c.policy(CrossOriginEmbedderPolicyHeaderWriter.CrossOriginEmbedderPolicy.REQUIRE_CORP))
                .crossOriginResourcePolicy(c -> c.policy(CrossOriginResourcePolicyHeaderWriter.CrossOriginResourcePolicy.SAME_ORIGIN))
                .addHeaderWriter(new StaticHeadersWriter("Permissions-Policy", "camera=(), microphone=(), geolocation=(), payment=()"))
                .addHeaderWriter(new StaticHeadersWriter("Reporting-Endpoints", "csp-endpoint=\"/csp-report\"")))
            .cors(c -> c.configurationSource(corsSource(props)))
            .csrf(csrf -> csrf.csrfTokenRepository(new HttpSessionCsrfTokenRepository()))
            .sessionManagement(s -> s
                .sessionFixation(f -> f.changeSessionId())            // SM-6, SM-8
                .maximumSessions(1))                                   // SM-13 (decision D7)
            .logout(l -> l.invalidateHttpSession(true).clearAuthentication(true).deleteCookies("EPMSSESSION")) // SM-2
            .authorizeHttpRequests(a -> a
                .requestMatchers("/actuator/health/**").permitAll()
                .anyRequest().authenticated());                        // deny by default (RF-13)
        return http.build();
    }

    /** CORS (IV-20, HS-6, HS-7, RF-36): exact origins from configuration, never "*" with credentials. */
    private CorsConfigurationSource corsSource(EpmsSecurityProperties props) {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(props.cors().allowedOrigins());       // explicit list; empty = same-origin only
        config.setAllowedMethods(List.of("GET", "POST", "PUT"));
        config.setAllowedHeaders(List.of("Content-Type", "X-Correlation-ID", "X-CSRF-TOKEN", "Idempotency-Key"));
        config.setAllowCredentials(!props.cors().allowedOrigins().contains("*"));
        config.setMaxAge(Duration.ofMinutes(10));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }

    /** HS-1: only the HTTP methods the API really uses; TRACE, OPTIONS and the rest are rejected. */
    @Bean
    HttpFirewall httpFirewall(EpmsSecurityProperties props) {
        StrictHttpFirewall firewall = new StrictHttpFirewall();
        firewall.setAllowedHttpMethods(props.allowedMethods());       // for example Set.of("GET", "POST", "PUT")
        return firewall;
    }
}
```

`EpmsSecurityProperties` is a `@ConfigurationProperties` record (cors origins, allowed methods,
session absolute timeout, rate-limit settings) so none of these values are hard-coded.

## 3. Absolute session timeout (SM-4)

```java
/** Ends a session whose age exceeds the administratively configured maximum, regardless of activity. */
@Component
class AbsoluteSessionTimeoutFilter extends OncePerRequestFilter {
    private final Duration maxAge;
    private final Clock clock;

    AbsoluteSessionTimeoutFilter(EpmsSecurityProperties props, Clock clock) {
        this.maxAge = props.session().absoluteTimeout();
        this.clock = clock;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session != null && Duration.between(Instant.ofEpochMilli(session.getCreationTime()), clock.instant()).compareTo(maxAge) > 0) {
            session.invalidate();
            res.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        chain.doFilter(req, res);
    }
}
```

## 4. Security logging (EL-1..EL-9)

```java
/** Security/audit events go to a dedicated logger so they can be separated, protected and shipped to the SIEM. */
@Component
class SecurityAudit {
    private static final Logger AUDIT = LoggerFactory.getLogger("SECURITY_AUDIT");

    /** Call BEFORE the transaction (outcome=ATTEMPT) and AFTER it (SUCCESS / FAILURE / DENIED). */
    void record(String event, String outcome, String description) {
        AUDIT.info("event={} outcome={} user={} ip={} corr={} desc={}",
                clean(event), clean(outcome), clean(MDC.get("userId")), clean(MDC.get("clientIp")),
                clean(MDC.get("correlationId")), clean(description));
    }

    /** EL-7: user-derived values cannot forge log lines. */
    static String clean(String value) {
        if (value == null) return "-";
        return value.replaceAll("[\\p{Cntrl}\\u2028\\u2029]", " ").substring(0, Math.min(value.length(), 200));
    }
}
```

- A servlet filter sets `MDC` `correlationId` (from `X-Correlation-ID` or a new UUID), `clientIp`
  (trusted proxy header only) and `userId` (principal id, not name or e-mail).
- `AccessDeniedException` and authentication failures call `record(..., "DENIED", ...)` (AC-8).
- Logback writes the `SECURITY_AUDIT` logger to its own appender (JSON, restricted file mode,
  size/time rotation), separate from application logs (EL-5, EL-6).
- Log the *intent* before the transaction and the *outcome* after (EL-1). Never log request
  bodies, passwords, tokens, session ids or personal data.

## 5. Uploads (IV-2, IV-7, IV-9, API-7; RF-29)

Apply all of these server-side; client checks are only a convenience.

1. Size and count: `spring.servlet.multipart.max-file-size`, `max-request-size`, plus a file-count check in the controller.
2. Extension allow-list from configuration; reject double extensions.
3. Detect the real type from content (Apache Tika `detect(InputStream)`); it must match both the
   extension and the declared `Content-Type`; verify the magic number.
4. Malware scan (ClamAV `clamd` INSTREAM or the platform scanner) before the file is stored or used;
   quarantine on a positive result.
5. Compression: for ZIP-based formats (`.docx`, `.xlsx`) and any archive, cap the expanded size and the
   compression ratio while streaming; abort over the limit (zip bomb).
6. Store under a server-generated key (UUID), outside the web root; never use the client file name for
   a path; serve downloads through an authorised endpoint with `Content-Disposition: attachment` and `nosniff`.
7. Record the upload in the audit log with the checksum, size and outcome.

## 6. Third-party libraries (XL-1..XL-8, DP-14, RF-18, RF-20)

- **Disclose:** generate an SBOM on every build (`cyclonedx-maven-plugin`); keep it with the release.
- **Scan:** dependency scanning (Snyk / OWASP Dependency-Check) fails the build on high/critical
  findings; SAST and DAST also cover third-party code paths you call.
- **Update:** Boot BOM managed versions; review new dependencies; no unmaintained libraries.
- **Licences:** licence report reviewed before release.
- **Zero trust and resilience:** every external call authenticated, bounded by timeouts, circuit
  breaker and bulkhead (see `integration-adapter-generator`); the service degrades gracefully when a
  third party fails.
- **Replacement plan:** keep external systems behind ports so a risky library or vendor can be
  replaced; track owners and alerts.
- **Files from third parties** (libraries, attachments) are virus-scanned before use.

## 7. `application.yml` additions

```yaml
server:
  server-header:                           # empty: do not send "Server" (HS-4, HS-18)
  servlet:
    encoding: { charset: UTF-8, force: true, force-response: true }   # HS-2
    session:
      timeout: 15m                         # idle timeout (SM-3); keep equal to the UI idleTimeoutMs
      tracking-modes: cookie               # no URL rewriting (SM-5)
      cookie:
        name: EPMSSESSION
        secure: true                       # SM-11
        http-only: true                    # SM-12
        same-site: strict                  # SM-17 (lax only with a documented need)
        path: /
  error: { include-message: never, include-stacktrace: never, include-binding-errors: never }   # EL-4
spring:
  web.resources.add-mappings: false        # AC-4 (API-only services)
  mvc.throw-exception-if-no-handler-found: true
epms:
  security:
    session: { absolute-timeout: 8h }      # SM-4 (UI: auth.absoluteTimeoutMs)
    allowed-methods: [GET, POST, PUT]      # HS-1, decision D1
    cors: { allowed-origins: [] }          # empty: same-origin only (IV-20)
    rate-limit: { requests-per-second: 10, auth-requests-per-minute: 5 }   # placeholders for the MSIL policy (D8)
```

## 8. Verification

```bash
mvn clean test
mvn org.cyclonedx:cyclonedx-maven-plugin:makeAggregateBom      # SBOM (XL-1)
mvn org.owasp:dependency-check-maven:check                      # or the Snyk CLI (XL-2)
curl -sI https://<host>/api/v1/health | grep -iE "strict-transport|x-frame|x-content-type|content-security|referrer|cache-control|server:|x-powered-by"
curl -si -X TRACE https://<host>/api/v1/ | head -1               # must be rejected
```

Add integration tests for: cookie flags, session id change on login, logout invalidation, absolute
timeout, one concurrent session, CSRF rejection, `403`/`404` for another user's object id, header
presence, CORS rejection of an unknown origin, `429` with `Retry-After`, upload spoofing, log
injection payload, and absence of stack traces in error bodies. Report what ran and what did not;
penetration testing remains a separate VAPT activity.
