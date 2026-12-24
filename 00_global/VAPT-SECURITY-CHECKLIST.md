# VAPT security checklist

Source: `Final_Application_Security_Checklist_v1.0_17-12-2026.xlsx`, **Security Controls** tab. Each item retains the displayed workbook control number; some workbook control numbers are duplicated or displayed without trailing zeroes. The workbook is the authoritative source for its original wording and assessment.

## How to use

Apply the relevant controls when designing and writing code, reviewing changes, and remediating existing code. Review all trust boundaries, including UI, BFF, downstream services, integrations, infrastructure and deployment configuration. A control marked not applicable requires a documented reason; reassess applicability when the architecture changes.

For each applicable control, inspect implementation and runtime configuration, add a targeted negative or regression test where practical, and record evidence, owner and remediation status. Do not treat prior workbook claims as proof of current compliance. Report infrastructure or identity-provider controls to the responsible owner and verify their configuration. Document approved exceptions and compensating controls with the security architect; do not silently suppress findings.

Use existing centralized authentication and authorization mechanisms. Enforce access on the server for every request and object; never trust client-supplied identity or UI checks. Use established libraries and approved configuration rather than custom cryptography. Avoid secrets or sensitive data in source, URLs, logs and error responses.

The source assessment describes SSO-managed credentials and a web application. Password, OTP and mobile controls are conditional on those features being present; verify the assumption instead of omitting them. In particular, secret URLs are not access control, SameSite alone is not a complete CSRF defense, and disabling TLS certificate validation is never an acceptable workaround.

## Workbook controls

### 1. Authentication

- [ ] **Control 1.1:** Verify all pages and resources require authentication except those specifically intended to be public.
  - Prior assessment note: Public surface is limited to health/info probes. Confirm SPRINGDOC_ENABLED stays false in UAT/Prod. Revalidate in the current environment.

- [ ] **Control 1.2:** Verify that two factor authentication is required before any application-specific sensitive operations are permitted as per the risk profile of the application.
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 1.3:** Implement and verify there are no default passwords in use for the application framework or any components used by the application (such as “admin/password”).
  - Prior assessment note: LocalSecurityConfig injects a fixed dev identity only under the 'local' profile. Confirm that profile is never active in UAT/Prod. Revalidate in the current environment.

- [ ] **Control 1.4:** Implement and verify all password fields do not echo the user’s password when it is entered.
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 1.5:** Enforce password complexity requirements established by policy or regulation.
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 1.6:** Verify that all authentication credentials are encrypted and stored in a protected location (not in source code).
  - Prior assessment note: GCP check: Secret Manager holds SESSION_SECRET, SSO_API_KEY, SSO_CLIENT_ID and the DB password in both dev and UAT. Confirm the rotation schedule. Revalidate in the current environment.

- [ ] **Control 1.7:** Authentication failure responses should not indicate which part of the authentication data was incorrect. For example, instead of "Invalid username" or "Invalid password", just use "Invalid username and/or password" for both. Error responses must be truly identical in both display and source code.
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 1.8:** Verify that the system can be configured to disallow the use of a configurable number of previous passwords.
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 1.9:** Use only HTTP POST requests to transmit authentication credentials.
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 1.1:** Verify that account passwords are salted using a salt that is unique to that account and utilize standard, tested, authentication services whenever possible (bcrypt, scrypt or PBKDF2) before storing the password.
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 1.11:** Verify all authentication controls have a centralized implementation and are enforced on the server side. Ensure that the table/file that stores the passwords and keys is read/write-able only by the application.

- [ ] **Control 1.12:** Verify all authentication controls fail securely (application/database error messages should not be exposed publicly).

- [ ] **Control 1.13:** Implement and verify that username enumeration is not possible via login, password reset, or forgot account functionality.
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 1.14:** Verify that all authentication decisions are logged. This should include requests with missing required information, needed for security investigations.

- [ ] **Control 1.15:** Verify that forgot password and other recovery paths send a link including a time-limited activation token rather than the password itself. Additional authentication based on soft-tokens (e.g. SMS token, native mobile applications, etc.) can be required as well before the link is sent over.
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 1.16:** Verify that time-based OTPs have a defined lifetime before expiring
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 1.17:** Verify that approved cryptographic algorithms are used in the generation, seeding, storage(if required) and verification.
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 1.18:** Verify that time-based OTP can be used only once within the validity period.
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 1.19:** Verify that if a time-based OTP is re-used during the validity period, it is logged and rejected with secure notifications being sent to the holder of the device
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 1.2:** Verify that device/system is allowed to send defined number of OTPs to any user. System should either block/blacklist the phone number for a certain time period in case of continuous hits on sendOTP request.
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 1.21:** Implement support for secure authorization protocols like OAuth 2.0 or OpenID Connect wherever suitable to ensure safe and standardized user authentication and make sure OAuth permissions only allow the minimum access needed for a task.
  - Prior assessment note: Confirm the OAuth scopes requested at the Cognito app client are the minimum needed. Revalidate in the current environment.

- [ ] **Control 1.22:** Implement account lockout after a set number of failed login attempts to prevent unauthorized access, as per the MSIL informatioin security policy.
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 1.23:** Verify that session tokens or login IDs are immediately invalidated when a user logs out or resets their password to prevent unauthorized reuse.
  - Prior assessment note: Implemented (VAPT 5). Make sure EPMP_SESSION_VERSION_CHECK_MODE=ENFORCE is set in UAT/Prod. The Cognito token stays valid until expiry but the BFF refuses it. GCP check: UAT logs show the session version advancing at each sign-in and sign-out. The ENFORCE setting itself is not visible in logs. Revalidate in the current environment.

- [ ] **Control 1.24:** Verify that the expired sessions or tokens are removed from both memory and storage.

- [ ] **Control 1.25:** Verify that password hints or security questions are either not used or are designed in a way that makes them hard to guess, should be enforce MSIL passowrd policy.
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

### 2. Session Management

- [ ] **Control 2.1:** Verify that the framework’s default session management control implementation is used by the application.

- [ ] **Control 2.2:** Implement and verify that sessions are invalidated when the user logs out.
  - Prior assessment note: Implemented. Depends on EPMP_SESSION_VERSION_CHECK_MODE=ENFORCE (see 1.23). GCP check: UAT logs show the session version advancing at each sign-in and sign-out. The ENFORCE setting itself is not visible in logs. Revalidate in the current environment.

- [ ] **Control 2.3:** Implement and verify that sessions timeout after a specified period of inactivity.
  - Prior assessment note: Confirm that this lifetime-plus-prompt model meets the MSIL inactivity requirement. Revalidate in the current environment.

- [ ] **Control 2.4:** Implement and verify that sessions timeout after an administratively-configurable maximum time period regardless of activity (an absolute timeout).
  - Prior assessment: Partial. Make the TTL configurable per environment (env variable) to meet 'administratively configurable'. Revalidate before remediation.

- [ ] **Control 2.5:** Implement and verify that the session id is never disclosed other than in cookie headers; particularly in URLs, error messages, or logs. This includes verifying that the application does not support URL rewriting of session cookies.

- [ ] **Control 2.6:** Implement and verify that the session id is changed on login to prevent session fixation.

- [ ] **Control 2.7:** Implement and verify that only session ids generated by the application framework are recognized as valid by the application.

- [ ] **Control 2.8:** Implement and verify that the session id is changed upon re-authentication.

- [ ] **Control 2.9:** Implement and verify that authenticated session tokens are sufficiently long and random to withstand session guessing attacks.
  - Prior assessment note: Confirm the session secret is at least 32 random characters in every environment. Revalidate in the current environment.

- [ ] **Control 2.1:** Implement and verify that authenticated session tokens using cookies have their path set to an appropriately restrictive value for that site. The domain cookie attribute restriction should not be set unless for a business requirement, such as single sign on.

- [ ] **Control 2.11:** Implement and verify that authenticated session tokens using cookies are protected with the secure attribute and a strict transport security header.
  - Prior assessment note: The cookie Secure flag depends on NODE_ENV=production. The dev ConfigMap sets NODE_ENV=dev. Confirm in the running UAT/Prod pods that the cookie is sent with Secure. Revalidate in the current environment.

- [ ] **Control 2.12:** Implement and verify that authenticated session tokens using cookies sent via HTTP, are protected by the use of "HttpOnly".

- [ ] **Control 2.13:** Verify that the application does not permit duplicate concurrent user sessions, originating from different machines.
  - Prior assessment note: Implemented (VAPT 5). Depends on EPMP_SESSION_VERSION_CHECK_MODE=ENFORCE. GCP check: UAT logs show the session version advancing at each sign-in and sign-out. The ENFORCE setting itself is not visible in logs. Revalidate in the current environment.

- [ ] **Control 2.14:** Implement automatic session expiration when a user changes their password or their privilege is modified.
  - Prior assessment note: Existing sessions are not ended on a role change; the new role applies after the cache expires. Revalidate in the current environment.

- [ ] **Control 2.15:** Verify that session data stored on the server is properly secured, encrypted if saved long term and only accessible to the right user.

- [ ] **Control 2.16:** Verify session token IDs are not shared between multiple users or systems to prevent cross-access.

- [ ] **Control 2.17:** Verify that cookies are set with the SameSite=Strict or SameSite=Lax to help prevent CSRF attacks.

- [ ] **Control 2.18:** Verify that session tokens are not exposed in HTTP referrer headers, which could accidentally leak them to other websites.

### 3. Access Control

- [ ] **Control 3.1:** Implement and verify that users can only access application resources for which they possess specific authorization.
  - Prior assessment note: GCP check: UAT logs from the execution, governance and closure services show 'SECURITY_AUDIT denied' (enforced), and no 'would-deny' (log-only) entries in the last 14 days. Confirm EPMP_PROJECT_ACCESS_MODE=ENFORCE in UAT/Prod. Revalidate in the current environment.

- [ ] **Control 3.2:** Implement and verify that all user and data attributes and policy information used by access controls cannot be manipulated by end users unless specifically authorized.

- [ ] **Control 3.3:** Implement and verify that direct object references are protected, such that only authorized objects or data are accessible to each user (for example, protect against direct object reference tampering).

- [ ] **Control 3.4:** Verify that directory browsing is disabled unless deliberately desired.

- [ ] **Control 3.5:** Verify that the application or framework generates strong random anti-CSRF tokens unique to the user as part of all high value transactions or accessing sensitive data, and that the application verifies the presence of this token with the proper value for the current user when processing these requests.
  - Prior assessment: Deviation. Accept the compensating controls with SA sign-off, or add an Origin/Referer check on the Next.js route handlers. Revalidate before remediation.

- [ ] **Control 3.6:** Regularly audit access control policies to detect misconfigurations or unauthorized changes
  - Prior assessment: Open. Define a periodic access review owner and frequency. Revalidate before remediation.

- [ ] **Control 3.7:** Implement role-based access control (RBAC) or attribute-based access control (ABAC) where appropriate, and ensure permissions are centrally managed and make sure that access control policies are reviewed regularly and updated when new features or roles are introduced.

- [ ] **Control 3.8:** Make sure the system keeps a record whenever someone is blocked from accessing something, and check these records to spot any suspicious activity.

### 4. Input Validation

- [ ] **Control 4.1:** Implement and verify that all input validation failures result in input rejection.

- [ ] **Control 4.2:** Implement and verify that all input validation or encoding routines are performed and enforced on the server side based on content check, file extension check, content type check, file size and magic numbers

- [ ] **Control 4.3:** Implement and verify that all input validation routines are performed on the client-side as a first line of defense to enhace user experience, based on constraints such as input length, allowed characters, required fields, format checks using regex, and HTML5 input types and that client-side validation is aligned with server-side validation rules.

- [ ] **Control 4.4:** Implement and verify that all untrusted data that are output to HTML (including HTML elements, HTML attributes, JavaScript data values, CSS blocks, and URI attributes) are properly escaped for the applicable context.

- [ ] **Control 4.5:** Implement and verify the use allow security practices of the following characters for example: A-Z, a-z, 0-9.

- [ ] **Control 4.6:** Implement input validation for all HTTP parameters, headers, cookies, JSON/XML bodies and file uploads.

- [ ] **Control 4.7:** Verify uploaded files are scanned for malware and validated correct type, size and format before processing.
  - Prior assessment: Open. Add antivirus/malware scanning (for example ClamAV or GCS malware scanning) for BRD, VCF, QA and closure uploads. Revalidate before remediation.

- [ ] **Control 4.8:** Implement character encoding safeguards to prevent encoding-based attacks (for example, double encoding, mixed encodings)

- [ ] **Control 4.9:** Verify that content-type spoofing is mitigated by validating Content-Type header and inspecting uploaded file content.

- [ ] **Control 4.1:** Implement server-side templating best practices to mitigate Server-Side Template Injection (SSTI) and Client-Side Template Injection (CSTI).

- [ ] **Control 4.11:** Implement Content-Security-Policy (CSP) to restrict the sources of executable scripts, styles, fonts and frames.

- [ ] **Control 4.12:** Implement 'X-Content-Type-Options: nosniff' to prevent MIME-type sniffing.

- [ ] **Control 4.13:** Implement 'X-Frame-Options: DENY' or 'SAMEORIGIN' to prevent clickjacking.

- [ ] **Control 4.14:** Implement Strict-Transport-Security (HSTS) to enforce HTTPS and prevent downgrade attacks.

- [ ] **Control 4.15:** Implement Referrer-Policy to control how much referrer info is leaked in requests.

- [ ] **Control 4.16:** Implement Permissions-Policy to restrict the use of browser features like geolocation, camera and microphone.

- [ ] **Control 4.17:** Implement Cross-Origin-Resource-Policy to prevent the browser from loading sensitive resources on unauthorized sites.

- [ ] **Control 4.18:** Implement Cross-Origin-Embedder-Policy and Cross-Origin-Opener-Policy for modern cross-origin isolation.
  - Prior assessment: Open. Add COOP: same-origin (and COEP if no cross-origin embeds are needed) in next.config.mjs. Revalidate before remediation.

- [ ] **Control 4.19:** Implement 'Cache-Control: no-store' and 'Pragma: no-cache' for sensitive pages like login and payment.

- [ ] **Control 4.2:** Implement and verify that Cross-Origin resource Sharing (CORS) configurations validate the Origin header against a strict allowlist of trusted domains. This prevents browsers from sending or accepting cross-origin requests from unauthorized or malicious origins.

### 5. Data Protection

- [ ] **Control 5.1:** Implement and verify that the list of sensitive data processed by this application is identified, and that there is an explicit policy for how access to this data must be controlled, and when this data must be encrypted (both at rest and in transit).
  - Prior assessment: Open. Provide the sensitive-data inventory and handling policy. Revalidate before remediation.

- [ ] **Control 5.2:** Implement and verify that there is a method to remove each type of sensitive data from the application at the end of its required retention period.(e.g. personal information or certain financial data)
  - Prior assessment: Open. Define retention per data type and add purge jobs. Revalidate before remediation.

- [ ] **Control 5.3:** Implement appropriate access controls for sensitive data stored on the server. This includes cached data, temporary files and data that should be accessible only by specific system users
  - Prior assessment note: Confirm GCS bucket IAM is private and uniform bucket-level access is on. Revalidate in the current environment.

- [ ] **Control 5.4:** Implement and verify that all forms containing sensitive information have disabled client side caching, including autocomplete features.

- [ ] **Control 5.5:** Implement and verify that all cached or temporary copies of sensitive data sent to the client are protected from unauthorized access or purged/invalidated after the authorized user accesses the sensitive data (e.g., the proper no-cache and no-store Cache-Control headers are set).

- [ ] **Control 5.6:** Ensure that unnecessary application and system documentation is removed prior to application go-live as this can reveal useful information to attackers.

- [ ] **Control 5.7:** Ensure that server-side source-code is protected from being downloaded by a user.

- [ ] **Control 5.8:** Ensure that comments in user accessible production code that may reveal backend system or other sensitive information are removed.

- [ ] **Control 5.9:** Implement and verify that access control policies are in place for each data category and applied consistently across the application.

- [ ] **Control 5.1:** Implement and verify that strong hashing algorithms (e.g., Bcrypt, Argon2, PBKDF2) with salting are used for passwords and other secrets.
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 5.11:** Encrypt all backups, and store them in an access-controlled, secure storage solution.
  - Prior assessment: Open. Infra to confirm backups are encrypted and access-controlled. Revalidate before remediation.

- [ ] **Control 5.12:** Disable browser autocomplete for sensitive fields (e.g., login, payment, personal info).

- [ ] **Control 5.13:** Ensure that server-side source code cannot be accessed via browser (e.g., through misconfigured file extensions or directory listing).

- [ ] **Control 5.14:** Verify that third-party libraries and integrations handling sensitive data are up to date and trusted.

- [ ] **Control 5.15:** Ensure that data sent to third parties complies with privacy laws (e.g., GDPR, HIPAA).
  - Prior assessment note: Pending. The epmp-ai owner to confirm what data reaches the model provider and that it meets privacy policy. Revalidate in the current environment.

- [ ] **Control 5.16:** Review all external API calls to confirm that no sensitive data is leaked via URLs or headers.

### 6. Communication Security

- [ ] **Control 6.1:** Implement and verify that TLS is used for all connections (including both external and backend connections) that are authenticated or that involve sensitive data or functions.
  - Prior assessment: Partial. GCP check: dev and UAT pods run Istio sidecars connected to Cloud Service Mesh, and UAT logs confirm the Cloud SQL Auth Proxy is in use. The mesh can encrypt service-to-service calls with mTLS, but whether mTLS is STRICT could not be confirmed with read-only access. Infra to confirm the PeerAuthentication mode is STRICT. Revalidate before remediation.

- [ ] **Control 6.2:** Implement and verify that Transport Layer Security (TLS) protocol v1.2 or greater is used with strong algoritms and avoid using weak (CBC) algorithms and SSL is disabled.
  - Prior assessment: Open. Attach a Gateway SSL policy with minimum TLS 1.2. Revalidate before remediation.

- [ ] **Control 6.3:** Implement and verify that failed TLS connections do not fall back to an insecure HTTP connection.
  - Prior assessment note: Confirm an HTTP to HTTPS redirect exists on the Gateway. Revalidate in the current environment.

- [ ] **Control 6.4:** Implement and verify that TLS certificates should be valid and have the correct domain name, not be expired, and be installed with intermediate certificates when required.
  - Prior assessment note: Confirm certificate expiry monitoring. Revalidate in the current environment.

- [ ] **Control 6.5:** Ensure that cryptographic keys are managed securely.
  - Prior assessment note: GCP check: application secrets (session secret, SSO API key, DB credentials) are stored in Secret Manager in dev and UAT. Confirm the rotation schedule. Revalidate in the current environment.

- [ ] **Control 6.6:** Remove old or expired SSL certificates so that only the valid ones are used.
  - Prior assessment: Open. Infra to confirm removal of old certificates. Revalidate before remediation.

- [ ] **Control 6.7:** Turn off old or weak encryption methods like RC4, DES, 3DES, NULL, or EXPORT. These are not safe anymore.
  - Prior assessment: Open. See 6.2. Revalidate before remediation.

### 7. Error Handling & Logging

- [ ] **Control 7.1:** Verify security logging controls provide the ability to log before executing the transaction. E.g.- in case of both success and failure events that are identified as security-relevant.
  - Prior assessment: Partial. Add audit logging for key state changes, logged before the change is applied. Revalidate before remediation.

- [ ] **Control 7.2:** Implement and verify that each log event includes: a timestamp from a reliable source, severity level of the event, an indication that this is a security relevant event (if mixed with other logs), the identity of the user that caused the event (if there is a user associated with the event), the source IP address of the request associated with the event, whether the event succeeded or failed, and a description of the event.
  - Prior assessment: Partial. Add client IP (X-Forwarded-For) and outcome to security log events. GCP check: UAT frontend logs split one error object across several log entries, which makes them harder to search and correlate. Use one-line (JSON) logging. Revalidate before remediation.

- [ ] **Control 7.3:** Implement and verify that security logs are protected from unauthorized access and modification.
  - Prior assessment note: Confirm Cloud Logging IAM and log bucket retention. Revalidate in the current environment.

- [ ] **Control 7.4:** Verify that the application does not output error messages or stack traces containing sensitive data that could assist an attacker, including session id and personal information.

- [ ] **Control 7.5:** Keep system-level and user-level activities separate in your logs. This means storing technical system events (like server errors) apart from user actions (like login attempts), so it’s easier to analyze and troubleshoot issues
  - Prior assessment: Partial. Use a dedicated logger name or Cloud Logging filter for security events. Revalidate before remediation.

- [ ] **Control 7.6:** Store logs safely by setting the right file permissions and access controls. Also, make sure logs don’t grow too large or fill up the disk, which could cause system issues or hide important activity.

- [ ] **Control 7.7:** Implement input sanitization to clean any user data before adding it to logs or errors, preventing log injection attacks.

- [ ] **Control 7.8:** Implement regular log audits and reviews to catch unusual activity and ensure compliance with security policies.
  - Prior assessment: Open. Define log review cadence and alert rules. Revalidate before remediation.

- [ ] **Control 7.9:** Implement logging checks on third-party tools, APIs, and internal systems to ensure they follow the same secure logging standards.
  - Prior assessment: Partial. Document logging expectations for integrations. Revalidate before remediation.

### 8. HTTP Security

- [ ] **Control 8.1:** Implement and verify that the application accepts only a defined set of HTTP request methods, such as GET, POST unused methods like PUT, DELETE, TRACE and OPTIONS are explicitly blocked.
  - Prior assessment note: DELETE and OPTIONS remain allowed because the application uses them. Record this as an accepted deviation from the control text. Revalidate in the current environment.

- [ ] **Control 8.2:** Implement and verify that every HTTP response contains a content type header specifying a safe character set (e.g., UTF-8).

- [ ] **Control 8.3:** Implement and verify that HTTP headers and/or other mechanisms for older browsers have been included to protect against click jacking attacks.

- [ ] **Control 8.4:** Implement and verify that the HTTP headers do not expose detailed version information of system components.

- [ ] **Control 8.5:** Implement request rate limiting to block excessive requests and protect against abuse or denial-of-service attacks, as per MSIL policy.
  - Prior assessment note: GCP check: UAT BFF startup logs confirm 'Rate limit counts are kept in the database [requests/min=300, uploads/min=5]', and 'Rate limit exceeded' warnings for repeated VCF uploads were logged on 14-12-2026. Limits are per user; unauthenticated traffic relies on the Gateway/WAF. The store fails open if the DB is down. Revalidate in the current environment.

- [ ] **Control 8.6:** Implement and verify CORS settings to allow requests only from trusted origins, blocking unauthorized cross-site access.

- [ ] **Control 8.7:** Implement and verify that the Access-Control-Allow-Credentials header is never used with a wildcard (*) origin, as this creates a serious security risk.

- [ ] **Control 8.8:** Implement and verify a strict Content-Security-Policy (CSP) to control which sources can load scripts, styles, fonts, media, and frames, reducing the risk of attacks.

- [ ] **Control 8.9:** Implement and verify the use of the X-Content-Type-Options: nosniff header to block browsers from guessing file types and prevent MIME-type sniffing attacks

- [ ] **Control 8.1:** Implement and verify that the X-Frame-Options header is set to DENY or SAMEORIGIN to block clickjacking attacks and protect your application’s interface.

- [ ] **Control 8.11:** Implement and verify Strict-Transport-Security (HSTS) with 'max-age' and 'includeSubDomains' to enforce secure HTTPS connections across your site.

- [ ] **Control 8.12:** Implement and verify that the Referrer-Policy is set to no-referrer, strict-origin, or strict-origin-when-cross-origin to protect sensitive referrer information from being leaked.

- [ ] **Control 8.13:** Implement and verify that Cache-Control: no-store, no-cache, must-revalidate is applied to all sensitive endpoints to prevent caching of confidential data.

- [ ] **Control 8.14:** Implement and verify the Permissions-Policy header to control which browser features (like camera, microphone, or geolocation) can be used, enhancing privacy and security.

- [ ] **Control 8.15:** Implement and verify the Cross-Origin-Embedder-Policy, Cross-Origin-Opener-Policy, and Cross-Origin-Resource-Policy headers to strengthen origin isolation and protect against cross-origin attacks.
  - Prior assessment: Open. See 4.18. Revalidate before remediation.

- [ ] **Control 8.16:** Implement and verify the SameSite attribute for all cookies is set to Strict or Lax to protect against cross-site request forgery (CSRF) attacks.

- [ ] **Control 8.17:** Make sure cookies that store login or private info are set to Secure, HttpOnly, and SameSite so they stay safe from hackers and misuse.

- [ ] **Control 8.18:** Make sure your website doesn’t reveal what software or version it’s using in the response headers like Server or X-Powered-By.

### 9. Mobile Development

Apply this section if a mobile client is introduced or reviewed; the source assessment considered it outside the existing web application scope.

- [ ] **Control 9.1:** Implement and verify that the client application validates SSL certificates
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 9.2:** Implement and verify that the mobile app implements certificate pinning to prevent the proxying of app traffic.
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 9.3:** Implement and verify that unique device ID (UDID) values are used as security controls.
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 9.4:** Implement and verify that the mobile app does not store sensitive data onto shared resources on the device (e.g. SD card or shared folders)
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 9.5:** Implement and verify that sensitive data is not stored in an unencrypted SQLite database on the device.
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 9.6:** Implement and verify that the mobile app prevents leaking of sensitive data via autosnapshot feature of iOS.
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 9.7:** Implement and verify that the app cannot be run on a jailbroken or rooted device.
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 9.8:** Implement and verify that the session timeout is of a reasonable value.
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 9.9:** Implement and verify the permissions being requested as well as the resources that it is authorized to access (i.e. AndroidManifest.xml, iOS Entitlements).
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 9.1:** Implement and verify that crash logs do not contain sensitive data like credentials, customer information, user information etc..
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 9.11:** Implement and verify that the application binary has been obfuscated.
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 9.12:** Implement and verify that the application does not log sensitive data to the system log or file system.
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 9.13:** Implement and verify any 3rd-party libraries in use are up to date, contain no known vulnerabilities.
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 9.14:** Implement and verify that the query string is not used for sensitive data. Instead, a POST request via SSL should be used with a CSRF token.
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 9.15:** Implement and verify that, if applicable, any personal account numbers are truncated prior to storing on the device.
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 9.16:** Implement and verify that data logged via the keyboard (iOS) does not contain credentials, financial information or other sensitive data.
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 9.17:** Implement and verify that sensitive data is stored in a cryptographically secure manner (even when stored in the iOS keychain).
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 9.18:** Implement and verify that anti-debugging and reverse engineering mechanisms are implemented in the app.
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 9.19:** Implement and verify that the app does not export sensitive activities, intents, content providers etc. on Android.
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 9.2:** Implement and verify that any exposed intents, content providers and broadcast receivers perform full data validation on input (Android).
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 9.21:** Implement and verify that all test data has been removed from the app container (.ipa, .apk, .bar).
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 9.22:** Implement and verify that the application does not enable autocomplete for sensitive text input fields, such as passwords, personal information or credit cards.
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 9.23:** Make sure web data like HTTPS traffic isn’t saved in browser or server caches to keep sensitive info private and secure.
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 9.24:** Make sure the mobile device uses secure boot to start safely and uses TEE (Trusted Execution Environment) to protect sensitive tasks like passwords or encryption.
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

### 10. External Libraries

- [ ] **Control 10.1:** Implement and verify that all 3rd party software (all libraries, frameworks, components, and other products, whether commercial, free, open-source, or closed-source) used during development of application are disclosed.
  - Prior assessment: Open. Generate an SBOM (CycloneDX) in the pipeline. Revalidate before remediation.

- [ ] **Control 10.2:** Implement and verify any 3rd-party libraries in use are up to date, contain no known vulnerabilities.

- [ ] **Control 10.3:** Implement and verify that files/libraries obtained from 3rd party are scanned by antivirus scanners to prevent upload of known malicious content.
  - Prior assessment: Partial. Confirm registry-level scanning (Artifact Registry) or add AV scan. Revalidate before remediation.

- [ ] **Control 10.4:** Use Zero Trust rules to tightly control access and reduce risks when connecting with third-party tools or services.

- [ ] **Control 10.5:** Make sure your app doesn’t crash if a third-party service fails. It should handle the issue smoothly and keep working safely.

- [ ] **Control 10.6:** Ensure that open-source licenses and usage terms are reviewed to avoid legal and compliance issues.
  - Prior assessment: Open. Add a license check (Snyk license policy or similar). Revalidate before remediation.

- [ ] **Control 10.7:** Make sure third-party code is also checked for security issues using tools like SAST, DAST, and vulnerability scans just like your own code.
  - Prior assessment: Partial. Add DAST (for example ZAP) against UAT. Revalidate before remediation.

- [ ] **Control 10.8:** Set up a clear process to quickly replace or remove risky third-party libraries, with backup plans and alerts to everyone involved.

### 11. API Security

- [ ] **Control 11.1:** Implement and verify that the object level authorization checks should be considered in every function that accesses a data source using an input from the user.

- [ ] **Control 11.2:** Implement and verify that the session ID for single user always get destroyed after logout operation to control the broken authentication using expired session ID.
  - Prior assessment note: Implemented. Depends on EPMP_SESSION_VERSION_CHECK_MODE=ENFORCE. GCP check: UAT logs show the session version advancing at each sign-in and sign-out. The ENFORCE setting itself is not visible in logs. Revalidate in the current environment.

- [ ] **Control 11.3:** Implement and verify the implementation of anti brute-force mechanisms to mitigate credential stuffing, dictionary attack and brute force attacks on your authentication endpoints. These mechanism should be stricter than the regular rate limiting mechanism on your API.
  - Prior assessment note: Credential brute-force protection is an IdP setting. Confirm Cognito lockout. Revalidate in the current environment.

- [ ] **Control 11.4:** Implement and verify that there is no use of an ID that has been sent from the client, but instead using an ID that is stored in the session object when accessing a database record by the record ID.

- [ ] **Control 11.5:** Implement and verify the responses from the API to make sure they contain only legitimate data.

- [ ] **Control 11.6:** Implement and verify the implementation of a limit on how often a client can call the API within a defined timeframe.

- [ ] **Control 11.7:** Implement and verify that if your API accepts compressed files then check compression ratios before expanding the files to protect yourself against "zip bombs".

- [ ] **Control 11.8:** Implement and verify that special characters should be escaped using the specific syntax for the target interpreter.
  - Prior assessment note: Confirm IamDirectory view/where fragments are never built from request input. Revalidate in the current environment.

- [ ] **Control 11.9:** Implement and verify to document all aspects of your API such as authentication, errors, redirects, rate limiting, cross-origin resource sharing (CORS) policy and endpoints, including their parameters, requests, and responses.

- [ ] **Control 11.1:** Implement and verify to avoid using production data with non-production API deployments. If this is unavoidable, these endpoints should get the same security treatment as the production ones.
  - Prior assessment: Open. Confirm no production data is in non-production, or apply equal controls. Revalidate before remediation.

- [ ] **Control 11.11:** Implement and verify the use of Security Information and Event Management (SIEM) system to aggregate and manage logs from all components of the API stack and hosts.
  - Source applicability: not applicable to the assessed application; reassess if the feature or architecture changes.

- [ ] **Control 11.12:** Use AES encryption to lock sensitive data with strong security so no one can read it without the right key.
  - Prior assessment note: Confirm Google-managed or customer-managed keys per MSIL policy. Revalidate in the current environment.

- [ ] **Control 11.13:** Make sure APIs never send back private info like passwords or tokens unless it’s truly needed and the user is allowed to see it.

- [ ] **Control 11.14:** Never use real production data in test environments, but if you must, protect it with the same security as live systems.
  - Prior assessment: Open. See 11.10. Revalidate before remediation.

- [ ] **Control 11.15:** Hide your API endpoints from the public unless needed, using secret URLs or login checks to keep them safe from attackers.

- [ ] **Control 11.16:** Use API gateways to control who can access your APIs, limit how often they’re used, speed things up with caching, and keep track of everything with logging.

- [ ] **Control 11.17:** Use simple versioning like /v1/ in your APIs and never show detailed version numbers or tech info in URLs, headers, or error messages.

- [ ] **Control 11.18:** Implement and verify that security-focused headers such as Content-Type, Cache-Control, Strict-Transport-Security, X-Content-Type-Options, X-Frame-Options and Access-Control-Allow-Origin are properly configured in all API responses according to security best practices.

## Remediation and verification record

For each finding capture: control identifier, affected endpoint or component, risk and observed evidence, owner, planned fix, test results, environment configuration evidence, and closure or approved exception. Prioritize exposed paths and high-impact authorization, session, injection, data protection and transport failures. Re-test the original failure and related access paths after the fix.

Deployment and operational controls require evidence from the responsible infrastructure, identity, security or operations team. A code change alone does not establish compliance with those controls.
