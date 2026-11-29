---
name: springboot-secure-code-writer
description: >
  Guides generation of production-ready, secure Spring Boot 4 / Java 21 code following
  hexagonal architecture, code-review-checklist standards and vulnerability-prevention
  patterns derived from real Snyk issue data. Produces controllers, services, domain
  models, adapters, configuration, tests and error handling with secure-by-default
  practices. Use when writing or reviewing any Spring Boot backend code — new services,
  endpoints, integrations, persistence, security configuration, or test scaffolding.
---

# Spring Boot Secure Code Writer Skill

## Purpose

This skill governs the generation and review of Spring Boot 4 / Java 21 backend code.
It enforces coding standards from `00_global/CODE-REVIEW-CHECKLIST.md`, architectural
conventions from `00_global/CODING-STANDARDS.md` and `00_global/ARCHITECTURE.md`,
and vulnerability-prevention rules distilled from real Snyk issue data in
`05 Data/snyk_issues_issues_detail_10_23.xlsx`. The goal is code that passes code
review on the first attempt and is free from the most common vulnerability classes
seen in the EPMS dependency stack.

---

## Technology Stack

| Component | Version / Library |
|---|---|
| Java | 21 (records, sealed types, pattern matching, virtual threads) |
| Spring Boot | 4.x (parent BOM managed) |
| Spring Security | 7.x (when auth is required) |
| Spring Data JPA | 4.x (when persistence is required) |
| HTTP Client | `RestClient` (Spring 6.1+, synchronous) |
| Resilience | Resilience4j 2.x (`resilience4j-spring-boot4` starter) |
| Validation | Jakarta Bean Validation (`spring-boot-starter-validation`) |
| OpenAPI | springdoc-openapi 3.x (`springdoc-openapi-starter-webmvc-ui`) |
| Build | Maven (`spring-boot-starter-parent` BOM) |
| Test | JUnit 5, Mockito, Spring Boot Test, AssertJ |
| Logging | SLF4J + Logback (structured) |
| Metrics | Micrometer + Prometheus registry |
| Error format | RFC 7807 Problem Details (`application/problem+json`) |

---

## Architecture Rules

### 1. Hexagonal Layer Structure

```
com.<org>.<service>/
  api/                        # Driving adapters (inbound)
    controller/               # REST controllers — thin, delegate to services
    dto/                      # Request/Response DTOs with Bean Validation
    error/                    # @RestControllerAdvice + Problem Details (RFC 7807)
  application/                # Application core (no infrastructure deps)
    port/in/                  # Input port interfaces (use-case contracts)
    port/out/                 # Output port interfaces (driven ports)
    service/                  # Application services (use-case orchestration)
  domain/                    # Pure domain model (no Spring, no JPA, no Jackson)
    model/                   # Java records, enums, value objects
    exception/                # Domain exceptions
  infrastructure/             # Driven adapters (outbound)
    <system>/                 # One package per external system or data source
      *Adapter.java           # Implements port, calls external API / DB
      *Response.java          # External JSON DTO (adapter-private)
    persistence/              # JPA repositories + entities (when persistence exists)
  configuration/             # Spring @Configuration classes
```

### 2. Dependency Direction

Domain ← Application ← API / Infrastructure. Dependencies point inward. The domain
and application layers must never import `org.springframework.*` (except
`@ConfigurationProperties` records in `configuration/`), Jackson, JPA, or any
infrastructure library.

### 3. Constructor Injection — Always

Never use field injection (`@Autowired` on fields). Always use constructor injection.
If a class has a single constructor, the `@Autowired` annotation is optional in
Spring 4 and should be omitted for cleaner code.

```java
// Correct — constructor injection, no @Autowired needed
public class EmployeeIntegrationService {
    private final EmployeePort port;

    public EmployeeIntegrationService(EmployeePort port) {
        this.port = port;
    }
}
```

### 4. Immutable Configuration

Use Java `record` types with `@ConfigurationProperties` for all externalised
configuration. Never hard-code URLs, timeouts, credentials, or feature flags —
always externalise via `application.yml` with environment-variable placeholders.

```java
@ConfigurationProperties(prefix = "external-systems")
public record ExternalSystemsProperties(
    SapHrmsProperties sapHrms,
    DgpProperties dgp
) {
    public record SapHrmsProperties(
        String baseUrl,
        String username,
        String password,
        int connectTimeoutMs,
        int readTimeoutMs
    ) {}
}
```

In `application.yml`:
```yaml
external-systems:
  sap-hrms:
    base-url: ${SAP_HRMS_BASE_URL:https://saphrms.msil.co.in/api}
    username: ${SAP_HRMS_USERNAME:placeholder}
    password: ${SAP_HRMS_PASSWORD:placeholder}
    connect-timeout-ms: 3000
    read-timeout-ms: 5000
```

---

## Code Review Checklist Mapping

Every generated file must satisfy these checklist items from
`00_global/CODE-REVIEW-CHECKLIST.md`. Each rule below includes the checklist ID
and a concrete Spring Boot 4 / Java 21 implementation.

### General (G-01, G-02)

- **G-01 Coding Standards:** Follow the package structure above. Class names are
  nouns (`EmployeeDetails`), method names are verbs (`fetchEmployeeById`).
  Constants are `UPPER_SNAKE_CASE`.
- **G-02 Self-Documenting Code:** Code must be understandable from reading alone.
  Use descriptive names — `fetchEmployeesByDepartment(String departmentCode)`
  not `getEmps(String d)`. Javadoc explains *why*, not *what*.

### Commenting (C-01, C-02)

- **C-01, C-02 Comments Clear and Current:** Add a Javadoc block to every public
  class, record, and public method. Comments must explain intent, constraints,
  and design decisions. When updating code, update the adjacent comment. Do not
  leave stale or misleading comments.

```java
/**
 * Fallback for {@link #fetchEmployeeById}.
 *
 * <p>Returns a degraded employee record so the caller can decide whether to
 * proceed or surface an error. The status field is set to INACTIVE so
 * downstream consumers can detect the degraded state.</p>
 *
 * @param employeeId the requested employee ID
 * @param ex         the exception that triggered the fallback
 * @return a degraded employee record with INACTIVE status
 */
```

### Source Code (SC-01 through SC-09)

| ID | Rule | Implementation |
|---|---|---|
| SC-01 | Operation names describe behaviour | `fetchEmployeeById`, `mapToDomain`, `parseEmployeeStatus` |
| SC-02 | Parameters have descriptive names | `departmentCode` not `d`; `employeeId` not `id` |
| SC-03 | Minimise loop nesting | Use `stream().map().toList()` over nested for-loops; extract nested logic into private methods |
| SC-04 | Variables well named | `rawStatus` not `s`; `authHeader` not `h` |
| SC-05 | Change descriptions in comments | When modifying existing code, add a comment describing what changed and why |
| SC-06 | Function names have meaning | Never `process()`, `handle()`, `doStuff()` — always `fetchEmployeeById`, `mapToDomain` |
| SC-07 | Exception handling | Every external call wrapped in try-catch; domain exceptions for business errors; global handler for HTTP translation |
| SC-08 | No hard-coded values | Use `@ConfigurationProperties` for URLs, timeouts, thresholds; use enums or constants for domain values |
| SC-09 | Specific logic checked | Document any complex business logic in a remark comment |

### Performance (P-02, P-04, P-05, P-06, P-07)

| ID | Rule | Spring Boot 4 Implementation |
|---|---|---|
| P-02 | Dispose resources with `finally` or try-with-resources | Use try-with-resources for `Stream`, `InputStream`, `Reader`, `Connection`; Spring manages bean lifecycle — do not manually close injected beans |
| P-04 | Variables initialised with default value | Record components should document nullability; use `Optional` or explicit defaults in mapping methods (e.g. `parseEmployeeStatus` defaults to `INACTIVE`) |
| P-05 | Session variables disposed | Stateless services preferred; if using session, use `@SessionScope` with proper cleanup; avoid storing mutable state in singleton beans |
| P-06 | StringBuilder for concatenation | In Java 21, prefer `String.formatted()`, `StringTemplate` processors, or `StringBuilder` for loops; the compiler handles simple concatenation |
| P-07 | Connection objects closed | `RestClient` is configured with timeouts; JPA EntityManager managed by `@Transactional`; never hold raw `Connection` objects outside transactions |

### Security (S-01 through S-07)

| ID | Rule | Spring Boot 4 Implementation |
|---|---|---|
| S-01 | Client-side and server-side validation | Bean Validation on DTOs (`@NotBlank`, `@Size`, `@Pattern`); `@Validated` on controllers; never trust client-side validation alone |
| S-02 | Validate type, length, format, range | `@NotBlank @Size(max = 20)` on path params; `@Pattern(regexp = "...")` for format; custom validators for complex rules |
| S-03 | CAPTCHA on required pages | Frontend concern; backend exposes verification endpoint when needed |
| S-04 | Parameterised queries | Spring Data JPA derived queries or `@Query` with named parameters; never string-concatenate SQL |
| S-05 | Page-level authentication | Spring Security filter chain with method-level `@PreAuthorize`; actuator endpoints secured |
| S-06 | Encryption for passwords / sensitive data | `BCryptPasswordEncoder` or `Argon2PasswordEncoder`; secrets in environment variables or vault; never in source or logs |
| S-07 | Custom error page | Global `@RestControllerAdvice` returns RFC 7807 Problem Details; never expose stack traces in responses |

---

## Vulnerability Prevention Rules

The following rules are distilled from real Snyk vulnerability data in the EPMS
dependency stack (Spring Boot 4, Spring Security 7, Tomcat 11, Jackson 2/3, Netty 4,
Spring Data 4, Hibernate Validator 9). Each rule references the vulnerability
class and severity observed.

### V-01 Deserialization of Untrusted Data (Critical)

*Observed in: jackson-databind 2.x/3.x — 51 instances, Critical severity*

**Rules:**
- Never enable `defaultTyping` on `ObjectMapper`. If polymorphic deserialization is
  required, use `@JsonTypeInfo(use = Id.NAME)` with an explicit, closed set of
  subtypes — never `Id.CLASS`.
- Never accept a `@RequestBody` that maps to `Object`, `Map<String, Object>`,
  or a generic `JsonNode` without subsequent schema validation.
- Define explicit DTO record types for every endpoint. The DTO must list every
  field that is accepted. Reject unexpected fields globally with
  `spring.jackson.deserialization.fail-on-unknown-properties: true` (Spring Boot
  disables this by default). Do NOT use `@JsonIgnoreProperties(ignoreUnknown = true)`:
  it silently ignores unknown fields (VAPT API-5, RF-37 mass assignment).
- For file uploads, validate content type and size before processing:
  `spring.servlet.multipart.max-file-size`, `max-request-size`.

```java
// Vulnerable — accepts arbitrary types
@PostMapping("/process")
public void process(@RequestBody Map<String, Object> data) { ... }

// Secure — explicit DTO; unknown fields rejected by the global Jackson setting
public record ProcessRequest(
    @NotBlank @Size(max = 100) String type,
    @NotNull @Size(max = 10_000) String payload
) {}
```

### V-02 Allocation Without Limits / DoS (High)

*Observed in: jackson-core, jackson-databind, tomcat, spring-data-commons,
spring-expression — 246 instances, the most frequent vulnerability class*

**Rules:**
- Set explicit bounds on every collection input: `@Size(max = N)` on lists and
  arrays in request DTOs.
- Set `@Size(max = N)` and `@Length(max = N)` on string fields — unbounded strings
  can exhaust memory.
- Configure Spring Boot server limits in `application.yml`:
```yaml
server:
  max-http-request-header-size: 8KB
  tomcat:
    max-connections: 200
    threads:
      max: 200
      min-spare: 10
spring:
  jackson:
    deserialization:
      max-string-length: 1_000_000   # Jackson 3 — bound string length
      max-number-length: 1_000
```
- Apply `@Bulkhead` on all external calls to bound concurrent resource use.
- For pagination endpoints, always require `limit` and `offset` / `page` with
  server-side maximums — never allow unbounded `findAll()`.

### V-03 Directory Traversal (High)

*Observed in: spring-webmvc 7.x, spring-context-support 7.x — 44 instances*

**Rules:**
- Never concatenate user input into file paths. Use `Path.normalize()` and verify
  the result is within an allowed root:
```java
Path base = Paths.get(uploadDir).toAbsolutePath().normalize();
Path resolved = base.resolve(userInput).normalize();
if (!resolved.startsWith(base)) {
    throw new IllegalArgumentException("Invalid path");
}
```
- For file downloads, validate the requested filename against an allowlist or
  use a database lookup by ID rather than accepting a raw path.
- Disable Spring MVC static-resource serving for user-uploaded content; serve
  uploads through a controlled endpoint.

### V-04 SSRF — Server-Side Request Forgery (Medium/High)

*Observed in: jackson-databind, spring-web — 44 instances*

**Rules:**
- Never accept a raw URL from user input and make an HTTP request to it. If a
  callback URL must be supported, validate it against an allowlist of domains
  and IP ranges:
```java
private static final Set<String> ALLOWED_HOSTS = Set.of("api.partner.com");
URI uri = URI.create(userUrl);
if (!ALLOWED_HOSTS.contains(uri.getHost())) {
    throw new IllegalArgumentException("URL host not allowed");
}
```
- Block requests to private/internal IP ranges (`10.x`, `172.16-31.x`, `192.168.x`,
  `127.x`, `169.254.x`, `::1`) when accepting URLs. This prevents metadata-service
  attacks on cloud infrastructure.
- When using `RestClient`, validate the base URL at startup and never let callers
  override the host.

### V-05 Improper Authentication / Auth Bypass (Critical/High)

*Observed in: tomcat-embed-core, spring-boot-actuator, spring-security-config —
28+24+14 instances*

**Rules:**
- Secure all actuator endpoints except `/actuator/health` (liveness/readiness).
  Never expose `env`, `beans`, `configprops`, `heapdump` without authentication:
```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  endpoint:
    health:
      show-details: when-authorized   # not "always"
```
- Use Spring Security with a configured `SecurityFilterChain`. Never ship a
  service with `permitAll()` on all routes in production.
- Validate JWT claims explicitly: `iss`, `aud`, `exp`, `nbf`. Use Spring Security's
  OAuth2 resource server with `JwtDecoder` — do not hand-parse tokens.
- For Basic Auth, always use HTTPS; store credentials in a vault or environment
  variables, never in `application.yml` committed to source.

### V-06 Missing Authorization / Access Control Bypass (Critical/High)

*Observed in: spring-security-config 7.x, spring-cloud-context 5.x —
14+11+3 instances*

**Rules:**
- Use method-level authorization with `@PreAuthorize` for fine-grained access:
```java
@PreAuthorize("hasRole('ADMIN') and @projectSecurity.canAccess(#projectId)")
@GetMapping("/projects/{projectId}")
public ProjectDetails getProject(@PathVariable String projectId) { ... }
```
- Never rely solely on URL-based security. Defend at both the filter chain and
  the method layer.
- For multi-tenant data, always filter queries by tenant ID — never trust that
  the caller will only request their own data.

### V-07 SQL Injection (Medium)

*Observed in: spring-data-jpa 4.x — 5 instances*

**Rules:**
- Always use derived queries or `@Query` with named/bind parameters:
```java
// Vulnerable — string concatenation
@Query("SELECT e FROM Employee e WHERE e.name = '" + name + "'")

// Secure — named parameter
@Query("SELECT e FROM Employee e WHERE e.name = :name")
List<Employee> findByName(@Param("name") String name);
```
- Never use `EntityManager.createNativeQuery(String)` with concatenated input.
- For dynamic queries, use `CriteriaBuilder` / `Specification` — never string
  building.
- Validate and sanitise sort parameters: accept only a known set of column names.

### V-08 XSS — Cross-Site Scripting (Medium)

*Observed in: spring-web, spring-webmvc — 35 instances*

**Rules:**
- For REST APIs returning JSON, JSON encoding handles most XSS, but never
  `@ResponseBody` raw HTML. If HTML must be returned, use `HtmlUtils.htmlEscape()`.
- Set `Content-Type: application/json` on all API responses (Spring does this by
  default with `@RestController`).
- Never use `message` from a user in an error response without sanitisation.
- Configure Spring MVC to disable HSTS only in dev; in production enable HSTS:
```yaml
server:
  servlet:
    encoding:
      charset: UTF-8
      force: true
```

### V-09 Open Redirect (Medium)

*Observed in: spring-webmvc, spring-security-web, tomcat — 35 instances*

**Rules:**
- Never redirect to a URL taken from a query parameter without validation:
```java
// Vulnerable
@GetMapping("/redirect")
public String redirect(@RequestParam String url) {
    return "redirect:" + url;
}

// Secure — validate against allowlist
private static final Set<String> ALLOWED_REDIRECTS = Set.of("/dashboard", "/home");
@GetMapping("/redirect")
public String redirect(@RequestParam String target) {
    if (!ALLOWED_REDIRECTS.contains(target)) {
        throw new IllegalArgumentException("Invalid redirect target");
    }
    return "redirect:" + target;
}
```

### V-10 Timing Attack (High)

*Observed in: spring-security-core, tomcat — 26 instances*

**Rules:**
- Use `BCryptPasswordEncoder.matches()` or `Argon2PasswordEncoder` for password
  comparison — they are constant-time. Never use `String.equals()` for password
  or token comparison.
- For HMAC verification, use `MessageDigest.isEqual()` (constant-time) — never
  `Arrays.equals()` on digests.
- Avoid early-return on authentication failure that reveals whether the username
  exists (user enumeration). Return the same error for "wrong username" and
  "wrong password".

### V-11 ReDoS — Regular Expression Denial of Service (Medium)

*Observed in: jackson-core, spring-core — 25 instances*

**Rules:**
- Never use unbounded quantifiers in user-input validation regexes. Avoid
  patterns like `(a+)+` or `(a*)*` that cause catastrophic backtracking.
- Prefer `@Pattern` with simple, anchored regexes: `^[A-Z0-9-]{1,20}$`.
- Test regexes with pathological inputs before deploying.
- For complex parsing, prefer non-regex approaches (split, tokeniser).

### V-12 XXE — XML External Entity (High)

*Observed in: jaxb-core — 7 instances*

**Rules:**
- If XML processing is required, disable external entities:
```java
DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
dbf.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
dbf.setXIncludeAware(false);
dbf.setExpandEntityReferences(false);
```
- Prefer JSON over XML for all new APIs. Use XML only when an external system
  requires it, and then use JAXB with a secure configuration.

### V-13 Insecure / Weak Cryptography (High)

*Observed in: spring-security-crypto (predictable IV), spring-boot (weak PRNG) —
14+7+4 instances*

**Rules:**
- Use `SecureRandom` for any security-sensitive randomness — never `Math.random()`
  or `java.util.Random`.
- Use `BCryptPasswordEncoder` or `Argon2PasswordEncoder` for password hashing — never
  MD5, SHA-1, or unsalted hashes.
- For symmetric encryption, use AES-GCM (authenticated) with a random 12-byte IV
  per encryption — never reuse IVs, never use CBC with a predictable IV.
- For token generation, use `SecureRandom.getInstanceStrong()` or
  `UUID.randomUUID()` (which uses `SecureRandom` internally).

### V-14 Sensitive Information Exposure (Medium)

*Observed in: spring-security-core, spring-security-web, log4j-api —
14+15+7 instances*

**Rules:**
- Never log secrets, passwords, tokens, or PII. Use structured logging and
  redact sensitive fields:
```java
log.info("Processing request for employee: {}", employeeId);
// Never: log.info("Auth header: {}", authHeader);
```
- Disable actuator `env`, `configprops`, `heapdump`, `threaddump` endpoints in
  production or secure them behind admin auth.
- Do not include stack traces in HTTP error responses — log them server-side,
  return a generic message to the client.
- Configure Logback to not write to stdout in production — use structured JSON
  logging to a file or log aggregator.

### V-15 HTTP Request Smuggling (High)

*Observed in: tomcat-embed-core, spring-webmvc — 23 instances*

**Rules:**
- Let Spring Boot / Tomcat manage request parsing — do not manually read raw
  request bytes or set `Transfer-Encoding` / `Content-Length` headers on
  responses.
- When proxying requests, strip `Transfer-Encoding` headers and let the backend
  re-derive `Content-Length`.
- Configure Tomcat to reject malformed requests:
```yaml
server:
  tomcat:
    reject-illegal-header-name: true
    reject-illegal-header-value: true
```

### V-16 Expression Language / SpEL Injection (Medium/High)

*Observed in: spring-expression, hibernate-validator, spring-data-keyvalue —
20+6 instances*

**Rules:**
- Never pass user input to `SpelExpressionParser` or `Expression.getValue()`.
- Never use `@Value("#{${user.input}}")` with user-controlled values.
- Bean Validation message interpolators use EL — do not include user input in
  validation message templates; use parameterised messages only.

### V-17 Replay Attack (Critical)

*Observed in: tomcat-embed-core, spring-security-oauth2-jose — 14 instances*

**Rules:**
- For state-changing operations, require and validate a nonce or idempotency key.
- Validate JWT `exp` and `nbf` claims; set short token lifetimes.
- Use `@EnableWebSecurity` with CSRF protection enabled for browser-based clients;
  for API clients, require a signed bearer token with a `jti` claim.

---

## Code Generation Guidelines

### Controllers (Driving Adapters)

```java
@RestController
@RequestMapping("/api/v1/resource")
@Validated
@Tag(name = "Resource", description = "Resource management")
public class ResourceController {

    private static final Logger log = LoggerFactory.getLogger(ResourceController.class);
    private final ResourceService service;

    public ResourceController(ResourceService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get resource by ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Found",
            content = @Content(schema = @Schema(implementation = ResourceDetails.class))),
        @ApiResponse(responseCode = "404", description = "Not found",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<ResourceDetails> getById(
            @PathVariable @NotBlank @Size(max = 36) String id,
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        log.debug("Fetching resource {}, correlation: {}", id, correlationId);
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    @Operation(summary = "Create resource")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Created"),
        @ApiResponse(responseCode = "400", description = "Validation error",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<ResourceDetails> create(@Valid @RequestBody CreateResourceRequest request) {
        ResourceDetails created = service.create(request.toCommand());
        return ResponseEntity.created(URI.create("/api/v1/resource/" + created.id()))
                .body(created);
    }
}
```

**Controller rules:**
- Thin — delegate to an application service, no business logic.
- `@Validated` on the class for `@PathVariable` / `@RequestParam` validation.
- `@Valid` on `@RequestBody` for DTO validation.
- All path and query parameters get `@NotBlank` / `@NotNull` and `@Size(max = N)`.
- OpenAPI `@Operation`, `@ApiResponses` on every endpoint.
- Accept `X-Correlation-ID` header and propagate to logs.

### DTOs (Request / Response)

```java
public record CreateResourceRequest(
    @NotBlank @Size(max = 100) String name,
    @Size(max = 500) String description,
    @NotNull @Size(min = 1, max = 20) List<@NotBlank @Size(max = 50) String> tags
) {
    public CreateResourceCommand toCommand() {
        return new CreateResourceCommand(name, description, List.copyOf(tags));
    }
}
```

**DTO rules:**
- Always `record` types (immutable).
- Unknown fields are rejected globally (`fail-on-unknown-properties: true`); never add
  `@JsonIgnoreProperties(ignoreUnknown = true)`, which ignores them instead.
- Every field gets validation constraints: `@NotBlank`, `@NotNull`, `@Size`,
  `@Pattern`, `@Email`, `@Min`, `@Max`.
- Bound all collections with `@Size(max = N)`.
- Conversion to domain command via a `toCommand()` method.

### Domain Model

```java
/** Immutable domain record — no infrastructure dependencies. */
public record ResourceDetails(
    String id,
    String name,
    String description,
    ResourceStatus status,
    Instant createdAt
) {}
```

```java
public enum ResourceStatus {
    ACTIVE, INACTIVE, PENDING, ARCHIVED
}
```

**Domain rules:**
- Pure Java — no Spring, Jackson, or JPA annotations.
- `record` for value objects, `enum` for status fields.
- Nullability documented in Javadoc; optional fields are nullable, required
  fields are not.

### Domain Exceptions

```java
public class IntegrationException extends RuntimeException {
    private final String externalSystem;

    public IntegrationException(String externalSystem, String message) {
        super(message);
        this.externalSystem = externalSystem;
    }

    public IntegrationException(String externalSystem, String message, Throwable cause) {
        super(message, cause);
        this.externalSystem = externalSystem;
    }

    public String getExternalSystem() {
        return externalSystem;
    }
}
```

**Exception rules:**
- Domain exceptions extend a common base.
- Include context (e.g. `externalSystem`) for observability.
- Never leak infrastructure exception types across the domain boundary.

### Application Services

```java
@Service
public class ResourceService {
    private static final Logger log = LoggerFactory.getLogger(ResourceService.class);
    private final ResourcePort port;

    public ResourceService(ResourcePort port) {
        this.port = port;
    }

    public ResourceDetails findById(String id) {
        return port.fetchById(id);
    }
}
```

**Service rules:**
- Thin orchestrator — delegate to ports, no infrastructure logic.
- `@Service` stereotype; constructor injection.
- No `@Transactional` here — transaction boundaries are on port implementations
  (adapters) for external systems, or on repository methods for JPA.

### Error Handling (RFC 7807 Problem Details)

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(ResourceNotFoundException ex) {
        log.warn("Resource not found: {}", ex.getMessage());
        ApiError error = ApiError.of(
            URI.create("urn:problem:resource-not-found").toString(),
            "Resource Not Found",
            HttpStatus.NOT_FOUND.value(),
            ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex) {
        log.warn("Validation failed: {}", ex.getMessage());
        List<FieldError> errors = ex.getBindingResult().getFieldErrors().stream()
            .map(fe -> new FieldError(fe.getField(), fe.getDefaultMessage(),
                fe.getRejectedValue() != null ? fe.getRejectedValue().toString() : null))
            .toList();
        return ResponseEntity.badRequest().body(
            ApiError.withErrors("urn:problem:validation-error", "Bad Request", 400,
                "Request validation failed", errors));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpected(Exception ex) {
        log.error("Unexpected error", ex);
        // Never expose stack trace to client
        return ResponseEntity.status(500).body(
            ApiError.of("urn:problem:internal-error", "Internal Server Error", 500,
                "An unexpected error occurred. Please contact support."));
    }
}
```

**Error handling rules:**
- Single `@RestControllerAdvice` for all exceptions.
- Every exception type maps to a specific HTTP status (see mapping table below).
- Problem Details (`application/problem+json`) with `type`, `title`, `status`,
  `detail`, and optional `instance` / `errors` fields.
- Never expose stack traces, internal class names, or SQL errors to the client.
- Log the full exception server-side; return a sanitised message to the client.

**Exception → HTTP Status Mapping:**

| Exception | HTTP Status | URN |
|---|---|---|
| `*NotFoundException` | 404 | `urn:problem:*-not-found` |
| `MethodArgumentNotValidException` | 400 | `urn:problem:validation-error` |
| `ConstraintViolationException` | 400 | `urn:problem:validation-error` |
| `MissingServletRequestParameterException` | 400 | `urn:problem:missing-parameter` |
| `MethodArgumentTypeMismatchException` | 400 | `urn:problem:type-mismatch` |
| `CallNotPermittedException` | 503 | `urn:problem:circuit-breaker-open` |
| `BulkheadFullException` | 429 | `urn:problem:bulkhead-full` |
| `ExternalSystemException` | 502 | `urn:problem:external-system-error` |
| `ExternalSystemTimeoutException` | 504 | `urn:problem:gateway-timeout` |
| `IntegrationException` (catch-all) | 502 | `urn:problem:integration-error` |
| `Exception` (catch-all) | 500 | `urn:problem:internal-error` |

### External Adapters (Driven Adapters)

Apply Resilience4j `@CircuitBreaker`, `@Bulkhead`, and `@Retry` on every external
call with a `fallbackMethod`. Map external responses to domain records. Translate
infrastructure exceptions to domain exceptions. See the `integration-adapter-generator`
skill for the full pattern.

### Configuration

- One `@ConfigurationProperties` record per configuration domain.
- One `RestClient` bean per external system with per-system timeouts.
- `@EnableConfigurationProperties` on the main application class or a `@Configuration`.
- OpenAPI configuration via a `@Bean OpenAPI` with server URL and security schemes.

### Logging

```java
private static final Logger log = LoggerFactory.getLogger(MyClass.class);

// Good — structured, no secrets
log.info("Fetching employee {} from SAP HRMS", employeeId);
log.debug("Correlation ID: {}", correlationId);

// Bad — logs secrets or PII
// log.info("Auth header: {}", authHeader);       // NEVER
// log.debug("Password: {}", password);            // NEVER
// log.info("User SSN: {}", ssn);                  // NEVER
```

**Logging rules:**
- SLF4J with parameterised messages (not string concatenation).
- `log.debug` for detailed tracing, `log.info` for key business events,
  `log.warn` for expected failures, `log.error` for unexpected failures with
  stack trace.
- Never log secrets, tokens, passwords, or PII.
- Correlation ID accepted via header and included in all log messages for the
  request.

---

## Testing Standards

Every generated class must have a corresponding unit test. Test classes follow
the `<ClassName>Test` naming convention.

### Test Layers

| Layer | What to test | How | Example class |
|---|---|---|---|
| Service | Delegation to ports, fallback logic | Mock ports with Mockito | `ResourceServiceTest` |
| Adapter | Response mapping, error handling, fallback | Mock `RestClient` with `MockRestServiceServer` or stub | `ResourceAdapterTest` |
| Controller | HTTP status codes, validation, JSON structure | Standalone MockMvc with mocked service | `ResourceControllerTest` |
| Exception handler | Exception-to-HTTP mapping | Direct handler invocation | `GlobalExceptionHandlerTest` |

### Boundary Conditions to Always Test

- Normal / happy path
- Null optional fields
- Unknown / invalid enum values (verify default behaviour)
- Empty collections (not null — `List.of()`)
- Resource not found (null response body → 404)
- External system error (RestClientException → 502)
- Validation failures (blank required fields, oversize values, missing params)
- Unexpected runtime exception (500 catch-all)
- Circuit breaker / bulkhead fallback (when using Resilience4j)

### Test Data Factory

Use a `TestDataFactory` utility class for reusable test data:

```java
public final class TestDataFactory {
    private TestDataFactory() {}

    public static ResourceDetails validResource(String id) {
        return new ResourceDetails(id, "Test Resource", "Description",
            ResourceStatus.ACTIVE, Instant.parse("2024-01-01T00:00:00Z"));
    }

    public static ResourceDetails degradedResource(String id) {
        return new ResourceDetails(id, "UNAVAILABLE", null,
            ResourceStatus.INACTIVE, null);
    }
}
```

---

## application.yml Security Baseline

Every Spring Boot 4 service must include these security-relevant settings:

```yaml
server:
  port: 8080
  tomcat:
    reject-illegal-header-name: true
    reject-illegal-header-value: true
    max-connections: 200
    threads:
      max: 200
      min-spare: 10
  servlet:
    encoding:
      charset: UTF-8
      force: true

spring:
  jackson:
    deserialization:
      fail-on-unknown-properties: true       # reject unexpected fields
      max-string-length: 1_000_000            # bound string deserialization
  servlet:
    multipart:
      max-file-size: 10MB
      max-request-size: 10MB

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  endpoint:
    health:
      show-details: when-authorized
  health:
    circuitbreakers:
      enabled: true
```

---

## VAPT Controls (mandatory)

Source: `05 Data/VAPT/VAPT_Test_List.txt` and `05 Data/VAPT/VAPT_Reference.txt`. Full control matrix,
code, `application.yml` additions and verification: **`references/vapt-controls.md`** (read it
when the task touches sessions, headers, CORS, uploads, logging, rate limiting, or release checks).
Control IDs (SM, AC, IV, DP, CS, EL, HS, XL, API, RF) are shared with
`epms-react-ui-builder/references/security-controls.md`. These apply in addition to V-01..V-17.

Always apply:
- **Sessions:** new id on login and re-auth, invalidate on logout, idle + absolute timeout, one
  concurrent session (confirm policy), cookie `Secure; HttpOnly; SameSite`, cookie-only tracking. [SM]
- **Headers on every response:** CSP (no `unsafe-inline`, `form-action 'none'`, `report-to`), HSTS
  (`includeSubDomains; preload`), `nosniff`, `X-Frame-Options: DENY`, `X-XSS-Protection: 1`,
  `Referrer-Policy: strict-origin-when-cross-origin`, `Permissions-Policy`, COOP/COEP/CORP,
  `Cache-Control: no-store, no-cache, must-revalidate` + `Pragma: no-cache`; no `Server` or
  `X-Powered-By`; `Content-Type` with `charset=UTF-8`. [RF-1..5, 11, 12; HS; IV]
- **Authorisation per object**, ownership taken from the authenticated principal, never from a
  client-supplied id; deny by default; log every denial. [AC, API-1, API-4]
- **CORS:** exact allow-listed origins, never `*` with credentials. **Methods:** only those the API
  uses. [HS-1, HS-6, HS-7]
- **Rate limiting** per MSIL policy, stricter on authentication endpoints; `429` + `Retry-After`. [HS-5, API-3, API-6]
- **Responses:** DTO projections only, no passwords/tokens, no stack traces, no version strings. [API-5, API-13, EL-4]
- **Uploads:** extension + content type + magic number + size + malware scan + compression ratio,
  server-generated storage key. [IV-2, IV-7, IV-9, API-7]
- **Logging:** security events before and after the transaction with timestamp, severity, user id,
  source IP, outcome and description; sanitise values (log injection); separate security/audit
  log; ship to the SIEM; never log secrets or personal data. [EL-1..9, API-11]
- **Data:** Argon2/BCrypt for secrets, AES-256-GCM with a random IV for sensitive fields, no sensitive
  data in URLs or headers, retention purge job, encrypted backups, no real data in non-production. [DP, API-12, API-14]
- **Third parties:** SBOM on every build, dependency + licence scans, SAST/DAST, no unmaintained
  libraries, graceful degradation, replacement plan. [XL]
- **Open decisions** (D1..D10 in the frontend `security-controls.md`): method list vs PUT/DELETE,
  HSTS value, X-XSS-Protection, cache lifetime, rate-limit values, single-session policy.

## Pre-Generation Checklist

Before writing any Spring Boot code, verify:

1. Have you read the applicable use-case specification and traceability IDs?
2. Have you inspected existing patterns in the codebase?
3. Does the code follow the hexagonal layer structure?
4. Are all configuration values externalised (no hard-coded values)?
5. Are all request DTOs validated (type, length, format, range)?
6. Are all external calls wrapped with resilience patterns?
7. Is there a global exception handler returning RFC 7807 Problem Details?
8. Are secrets in environment variables, not in source?
9. Are actuator endpoints secured?
10. Is logging structured with no secrets/PII?
11. Are there unit tests for every class with boundary conditions?
12. Does the code compile with `mvn clean test`?
13. Are the VAPT controls in `references/vapt-controls.md` applied (headers, sessions, CORS, rate limits, uploads, security logging)?
14. Does every endpoint that loads by id check ownership from the principal, with a negative test for another user's id?
15. Are unknown JSON fields rejected globally, and are responses DTOs without sensitive fields?

## Post-Generation Verification

After generating code, run:

```bash
mvn clean test          # all tests pass
mvn dependency:tree     # verify dependency versions
```

Confirm:
- All tests pass (0 failures, 0 errors).
- No secrets in committed files.
- OpenAPI spec is generated at `/v3/api-docs`.
- Health endpoint returns UP.
- No stack traces in error responses.
