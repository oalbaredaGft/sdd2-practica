# Feature: Initial Stack Integration Test

**Status:** APPROVED v5 — Ready for implementation  
**Created:** 2026-06-15  
**Updated:** 2026-06-15 (v5 approved — all five approval gate rounds completed; no blocking issues remaining)  
**Author:** Product Owner  
**Approved:** 2026-06-15 — Backend Expert ✅ · Frontend Expert ✅ · DevOps Expert ✅ · QA Expert ✅ · Security Expert ✅

---

> **v5 Change Log — Blockers and priority warnings resolved from approval gate round 4:**
> - **QA B1-NEW (BLOCKER)** Fixed internal contradiction in Business Rule 20: `"alphabetical field name ordering"` is incorrect because `"password"` (p) precedes `"username"` (u) alphabetically, which contradicts the expected result (`username` first). Corrected to **DTO declaration order** — `username` is declared before `password` in the request DTO class. Updated BR20 and v4 changelog entry accordingly.
> - **Backend W_NEW6** Fixed version typo in Dependencies table: Spring Security row said `"Included in Boot 3.3.x"` — corrected to `3.5.x`.
> - **Backend W_NEW6** Fixed version reference in Security Requirements: JWT library note said `"included with Spring Boot 3.3.x"` — corrected to `3.5.x`.
> - **QA W1-NEW** Added definition of `Cleared` to the state table notation: `Cleared` means a content reset to empty string as part of a transition (same end state as `Empty` but signals an explicit reset action).
> - **QA W2-NEW** Added Acceptance Criterion and Edge Case for `Authorization` header present but using a non-Bearer scheme (e.g., `Basic`) — backend must return `401` with `"Missing or invalid token"`.
> - **Frontend W-new1** Added explicit note: the values `200 OK` and `401 Unauthorized` in the status indicator are **hardcoded string constants**, not derived from `statusText`.

> **v4 Change Log — Blockers and priority warnings resolved from approval gate round 3:**
> - **QA B1 (BLOCKER)** Fixed incorrect CORS header name: `Access-Control-Allow-Max-Age` does not exist in the HTTP standard. Corrected to `Access-Control-Max-Age` in CORS AC, CORS table, and Business Rule 6.
> - **QA W6** Added Section 1 whitespace-only field behavior: whitespace-only input treated as empty (button stays disabled).
> - **QA W7** Added CORS acceptance criterion for `POST /api/auth/token` preflight (CORS applies to all `/api/**` routes).
> - **QA W4/W5** Clarified Section 2 state table: added notation note explaining that `Empty` means empty string content (element visible in DOM, not hidden).
> - **Backend NEW4** Defined Bean Validation error determinism: when multiple fields are blank simultaneously, `username` error is returned first (DTO declaration order — `username` declared before `password`). TBD enforcement by Backend Expert.
> - **Backend NEW5** Documented `AuthenticationEntryPoint` exception-to-message mapping (missing header / expired / invalid) as Business Rule 21.
> - **Backend NEW1/NEW2** Updated Spring Boot dependency guidance: use the currently-supported lifecycle line (3.5.x recommended; 3.3.x EOL ~Nov 2025); exact patch version must be pinned before first PR.
> - **Frontend W6-residual** Added `statusText` rendering note for Section 2: trim result; if empty, display numeric code only.
> - **DevOps NEW2** Clarified Angular version pinning: `package.json` must use exact version without `^` or `~`.
> - **DevOps NEW3** Added `.nvmrc` requirement to Prerequisites to enforce Node.js 20 LTS version.
> - **Security/DevOps NEW (CWE-312)** Added security note: credentials `testuser / TestPass123!` appear in this committed spec; repositories must add an allowlist entry for `docs/initial-integration-test.md` in gitleaks/detect-secrets configuration.

> **v3 Change Log — Blockers and priority warnings resolved from approval gate round 2:**
> - **NB1** JWT library decided: `spring-security-oauth2-resource-server` (Spring Boot 3.3.x built-in). Removed ambiguity between `spring-security-oauth2-resource-server` and `jjwt`.
> - **NB2** Clarification: Business Rules 11–14 were present in v2 (false positive from approval gate truncated prompt). No content change needed.
> - **NB3 (CWE-327)** Added explicit JWT algorithm pinning: backend must reject any JWT with `alg: none`, `alg: RS256`, or any non-HS256 algorithm header.
> - **Security W9 (CWE-16)** Removed `Access-Control-Allow-Credentials: true` — unnecessary since no cookies are used; `withCredentials: false` is now explicit.
> - **Backend W2** Password encoding specified: `{noop}` prefix for local test only, with explicit security trade-off notation.
> - **Backend W3** SecurityFilterChain scope clarified: JWT filter applies to all profiles; only `POST /api/auth/token` controller is `@Profile("local")`-gated.
> - **Backend W4** JWT secret startup validation added: fail-fast if secret < 32 characters.
> - **Backend W5** Actuator made deterministic: NOT included in `pom.xml`.
> - **Frontend W1** Section 1 state table: added "Unexpected 4xx" row.
> - **Frontend W2** Angular backend URL config location specified: `src/environments/environment.ts`.
> - **Frontend W3** Angular version contradiction resolved: `18.2.x` (latest stable 18.2 at implementation time).
> - **Frontend W4** `token-input` behavior on Section 1 failure defined: NOT cleared.
> - **Frontend W5** `expiresIn` frontend disposition defined: ignored by UI.
> - **DevOps W1** `.gitignore` path specified: `**/application-local.properties`.
> - **DevOps W3** `.example` file passwords replaced with synthetic placeholders to avoid secret scanner false positives.
> - **QA W1** CORS AC: added `Access-Control-Max-Age: 3600`, removed `Access-Control-Allow-Credentials: true`.
> - **QA W2** Multi-field `400` behavior defined: first error only.
> - **QA W3** Section 1 AC: added 5xx scenario.
> - **Security W1 (CWE-287)** Credential validation mechanism specified: properties comparison only, no DB lookup.
> - **Security W5 (CWE-16)** Actuator deterministic: not included in `pom.xml`.
> - **Security W8 (CWE-209)** Added `server.error.include-stacktrace=never` and `server.error.include-message=never` requirements.

---

## Summary

A minimal full-stack application to validate the correct setup and end-to-end communication between a **Java Spring Boot** backend and an **Angular** frontend. The backend runs on `http://localhost:8080` and exposes two endpoints: `POST /api/auth/token` (local-only JWT issuance, profile-gated with `@Profile("local")`) and `GET /api/health` (JWT-protected health check). The Angular frontend runs on `http://localhost:4200` and provides a single-page UI divided into two sections: one to obtain a JWT by submitting test credentials, and one to call the health endpoint with that JWT and display the response. CORS is explicitly configured with all required headers. No database, external identity provider, or deployment infrastructure is required. The environment target is **local development only**.

---

## Actors & Roles

| Actor     | Role               | Description                                                                                                              |
|-----------|--------------------|--------------------------------------------------------------------------------------------------------------------------|
| Developer | Authenticated User | A developer who submits test credentials via the Angular UI to obtain a JWT, then uses that JWT to call the health API. |

---

## Acceptance Criteria

### Token Issuance (`POST /api/auth/token`)

- **Given** the backend is running with the `local` Spring profile active, **when** a `POST /api/auth/token` request is made with `Content-Type: application/json` and valid credentials `{ "username": "testuser", "password": "TestPass123!" }`, **then** the response is `200 OK` with body `{ "token": "<jwt_string>", "expiresIn": 3600 }`.
- **Given** the backend is running, **when** `POST /api/auth/token` is called with invalid credentials, **then** the response is `401 Unauthorized` with body `{ "error": "Unauthorized", "message": "Bad credentials" }`.
- **Given** the backend is running, **when** `POST /api/auth/token` is called with a missing `username` or `password` field, **then** the response is `400 Bad Request` with body `{ "error": "Bad Request", "message": "<field> must not be blank" }`.
- **Given** the backend is running **without** the `local` Spring profile, **when** a `POST /api/auth/token` request is made, **then** the response is `404 Not Found` (endpoint is not registered).

### Health Check (`GET /api/health`)

- **Given** the backend is running, **when** `GET /api/health` is called with a valid Bearer JWT issued by `POST /api/auth/token`, **then** the response is `200 OK` with body `{ "status": "UP" }`.
- **Given** the backend is running, **when** `GET /api/health` is called without an `Authorization` header, **then** the response is `401 Unauthorized` with body `{ "error": "Unauthorized", "message": "Missing or invalid token" }`.
- **Given** the backend is running, **when** `GET /api/health` is called with an invalid or malformed JWT, **then** the response is `401 Unauthorized` with body `{ "error": "Unauthorized", "message": "Invalid token" }`.
- **Given** the backend is running, **when** `GET /api/health` is called with an expired JWT, **then** the response is `401 Unauthorized` with body `{ "error": "Unauthorized", "message": "Token expired" }`.
- **Given** the backend is running, **when** `GET /api/health` is called with a JWT signed with the wrong key, **then** the response is `401 Unauthorized` with body `{ "error": "Unauthorized", "message": "Invalid token" }`.
- **Given** the backend is running, **when** `GET /api/health` is called with a JWT whose `iss` claim is not `local-integration-test`, **then** the response is `401 Unauthorized` with body `{ "error": "Unauthorized", "message": "Invalid token" }`.
- **Given** the backend is running, **when** `GET /api/health` is called with an `Authorization` header that is present but does not use the Bearer scheme (e.g., `Authorization: Basic dXNlcjpwYXNz`), **then** the response is `401 Unauthorized` with body `{ "error": "Unauthorized", "message": "Missing or invalid token" }`.

### CORS

- **Given** the Angular app at `http://localhost:4200` sends a CORS preflight `OPTIONS` request to `http://localhost:8080/api/health`, **when** the preflight is received, **then** the response includes `Access-Control-Allow-Origin: http://localhost:4200`, `Access-Control-Allow-Headers: Authorization, Content-Type`, `Access-Control-Allow-Methods: GET, POST, OPTIONS`, and `Access-Control-Max-Age: 3600`. The response must **not** include `Access-Control-Allow-Credentials: true`.
- **Given** the Angular app at `http://localhost:4200` sends a CORS preflight `OPTIONS` request to `http://localhost:8080/api/auth/token`, **when** the preflight is received, **then** the response includes `Access-Control-Allow-Origin: http://localhost:4200`, `Access-Control-Allow-Headers: Authorization, Content-Type`, `Access-Control-Allow-Methods: GET, POST, OPTIONS`, and `Access-Control-Max-Age: 3600`. The response must **not** include `Access-Control-Allow-Credentials: true`.

### Angular UI — Section 1: Obtain Token

- **Given** the Angular app is running and both `username` and `password` fields are non-empty, **when** the user clicks "Get Token", **then** the token received from `POST /api/auth/token` is displayed in the token output area (`data-testid="token-output"`) and is automatically populated into the token input of Section 2 (`data-testid="token-input"`).
- **Given** the Angular app is running, **when** the user clicks "Get Token" with invalid credentials, **then** the error area (`data-testid="section1-error"`) displays `"Invalid credentials. Please check your username and password."`.
- **Given** the backend is unreachable, **when** the user clicks "Get Token", **then** the error area (`data-testid="section1-error"`) displays `"Connection error: could not reach the backend."`.
- **Given** the backend returns a 5xx response, **when** the user clicks "Get Token", **then** the error area (`data-testid="section1-error"`) displays `"An unexpected server error occurred. Please try again."`.

### Angular UI — Section 2: Health Check

- **Given** the Angular app is running with a valid JWT in the token input (`data-testid="token-input"`), **when** the user clicks "Check Health", **then** the response area (`data-testid="response-display"`) shows `{"status": "UP"}` (pretty-printed via `JSON.stringify`) and the status indicator (`data-testid="status-indicator"`) shows `200 OK`.
- **Given** the Angular app is running with an invalid or expired JWT, **when** the user clicks "Check Health", **then** the error area (`data-testid="section2-error"`) displays `"Authentication failed: invalid or expired token."` and the status indicator shows `401 Unauthorized`.
- **Given** the backend is unreachable, **when** the user clicks "Check Health", **then** the error area (`data-testid="section2-error"`) displays `"Connection error: could not reach the backend."`.
- **Given** the backend returns a 5xx response, **when** the user clicks "Check Health", **then** the error area (`data-testid="section2-error"`) displays `"An unexpected server error occurred. Please try again."`.

---

## API Contract

### `POST /api/auth/token` — Obtain a JWT

> **Profile gate**: this endpoint is registered **only** when the Spring `local` profile is active. It must not exist in any other environment. Enforcement: `@Profile("local")` annotation on the controller bean.

**Request**

| Field          | Value                     |
|----------------|---------------------------|
| Method         | `POST`                    |
| Path           | `/api/auth/token`         |
| Content-Type   | `application/json`        |
| Auth required  | No                        |

| Request Field | Type   | Required | Validation                |
|---------------|--------|----------|---------------------------|
| `username`    | String | Yes      | Non-blank, max 50 chars   |
| `password`    | String | Yes      | Non-blank, max 100 chars  |

**Request body example:**
```json
{ "username": "testuser", "password": "TestPass123!" }
```

**Responses**

| Scenario             | HTTP Status        | Response `Content-Type` | Body                                                                      |
|----------------------|--------------------|-------------------------|---------------------------------------------------------------------------|
| Valid credentials    | `200 OK`           | `application/json`      | `{ "token": "<jwt_string>", "expiresIn": 3600 }`                         |
| Invalid credentials  | `401 Unauthorized` | `application/json`      | `{ "error": "Unauthorized", "message": "Bad credentials" }`              |
| Missing/blank fields | `400 Bad Request`  | `application/json`      | `{ "error": "Bad Request", "message": "<fieldName> must not be blank" }` |
| Profile not active   | `404 Not Found`    | N/A                     | No body (endpoint not registered)                                         |

**Response field definitions — `200 OK`:**

| Field       | Type    | Description                                                                 |
|-------------|---------|-----------------------------------------------------------------------------|
| `token`     | String  | Signed JWT (HS256). Compact serialization: `header.payload.signature`.      |
| `expiresIn` | Integer | Token validity duration in **seconds**. Fixed value: `3600`.                |

> **`expiresIn` frontend disposition:** This field is received by the Angular HTTP service but **ignored by the UI** in this test. No countdown, expiry indicator, or automatic token refresh is shown. Token refresh is explicitly out of scope.

**JWT payload claims:**

| Claim | Value                                       |
|-------|---------------------------------------------|
| `sub` | `testuser` (the authenticated username)     |
| `iss` | `local-integration-test`                    |
| `iat` | Unix timestamp of token issuance            |
| `exp` | Unix timestamp of expiration (`iat + 3600`) |

---

### `GET /api/health` — Backend Health Check

**Request**

| Field          | Value                                          |
|----------------|------------------------------------------------|
| Method         | `GET`                                          |
| Path           | `/api/health`                                  |
| Auth required  | Yes — `Authorization: Bearer <token>` header   |
| Request body   | None                                           |

**Responses**

| Scenario                             | HTTP Status        | Response `Content-Type` | Body                                                                        |
|--------------------------------------|--------------------|-------------------------|-----------------------------------------------------------------------------|
| Valid JWT, backend healthy           | `200 OK`           | `application/json`      | `{ "status": "UP" }`                                                        |
| Missing `Authorization` header       | `401 Unauthorized` | `application/json`      | `{ "error": "Unauthorized", "message": "Missing or invalid token" }`        |
| Malformed / invalid JWT              | `401 Unauthorized` | `application/json`      | `{ "error": "Unauthorized", "message": "Invalid token" }`                   |
| Expired JWT                          | `401 Unauthorized` | `application/json`      | `{ "error": "Unauthorized", "message": "Token expired" }`                   |
| Wrong signature or wrong `iss` claim | `401 Unauthorized` | `application/json`      | `{ "error": "Unauthorized", "message": "Invalid token" }`                   |

> All `401` responses are produced by a **custom `AuthenticationEntryPoint`** that serializes a JSON body with the `{ "error", "message" }` shape. Spring Security's default behavior (empty or HTML body) must be overridden. TBD implementation by Backend Expert.

---

### CORS Configuration

The backend must apply the following CORS configuration globally to all `/api/**` routes:

| CORS Header                        | Value                         |
|------------------------------------|-------------------------------|
| `Access-Control-Allow-Origin`      | `http://localhost:4200`       |
| `Access-Control-Allow-Headers`     | `Authorization, Content-Type` |
| `Access-Control-Allow-Methods`     | `GET, POST, OPTIONS`          |
| `Access-Control-Max-Age`           | `3600`                        |

> **`Access-Control-Allow-Credentials` must be omitted** (or explicitly set to `false`) — Angular `HttpClient` does not use `withCredentials: true` since no cookies are involved; including this header is an unnecessary attack surface (CWE-16).  
> **Wildcard `*` is forbidden** for `Access-Control-Allow-Origin`.  
> **Angular proxy.conf.json is NOT used.** The Angular dev server sends requests directly to `http://localhost:8080`; all CORS handling is done on the backend.

---

## UI / Frontend Behaviour

### Angular App Configuration

| Parameter                   | Value                        |
|-----------------------------|------------------------------|
| Dev server URL              | `http://localhost:4200`      |
| Backend base URL            | `http://localhost:8080`      |
| API base path               | `http://localhost:8080/api`  |
| Proxy config                | None — direct CORS           |
| Backend URL config file     | `src/environments/environment.ts` as `apiBaseUrl: 'http://localhost:8080/api'` |
| Bootstrap style             | Standalone components with `provideHttpClient()` in `app.config.ts` (Angular 18+ — **NOT** `HttpClientModule`) |

---

### Screen: Integration Test Page

Single-page application rendered at the root route `/`. The page is divided into two visually distinct sections.

---

#### Section 1 — Obtain Token

| UI Element           | Type            | `data-testid`       | Description                                                    | Validation                | Default  |
|----------------------|-----------------|---------------------|----------------------------------------------------------------|---------------------------|----------|
| Username field       | Text input      | `username-input`    | Developer enters the test username.                            | Required, non-empty       | Empty    |
| Password field       | Password input  | `password-input`    | Developer enters the test password.                            | Required, non-empty       | Empty    |
| "Get Token" button   | Button          | `get-token-button`  | Calls `POST /api/auth/token`. Disabled if either field empty.  | N/A                       | Disabled |
| Loading indicator    | Spinner         | `section1-spinner`  | Shown while `POST /api/auth/token` is in flight.               | N/A                       | Hidden   |
| Token output area    | Read-only input | `token-output`      | Displays the JWT string returned. Auto-fills Section 2.        | N/A                       | Empty    |
| Error message area   | Text block      | `section1-error`    | Displays error text on 401 or network error. Hidden on success.| N/A                       | Hidden   |

**Section 1 state transitions:**

| State              | Trigger                         | Button state | Spinner | Token output | Error area                                                         |
|--------------------|---------------------------------|--------------|---------|--------------|--------------------------------------------------------------------|
| Initial            | Page load                       | Disabled     | Hidden  | Empty        | Hidden                                                             |
| Ready              | Both fields non-empty           | Enabled      | Hidden  | —            | —                                                                  |
| Loading            | "Get Token" clicked             | Disabled     | Visible | Cleared      | Cleared                                                            |
| Success (200)      | Response received               | Enabled      | Hidden  | JWT string   | Hidden                                                             |
| Auth error (401)   | Response received               | Enabled      | Hidden  | Cleared      | `"Invalid credentials. Please check your username and password."` |
| Network error      | Status 0 / no response          | Enabled      | Hidden  | Cleared      | `"Connection error: could not reach the backend."`                |
| Server error (5xx) | Response received               | Enabled      | Hidden  | Cleared      | `"An unexpected server error occurred. Please try again."`        |
| Unexpected error (4xx) | Response received           | Enabled      | Hidden  | Cleared      | `"An unexpected error occurred (HTTP <code>)."`                   |

---

#### Section 2 — Health Check

| UI Element            | Type        | `data-testid`         | Description                                                                    | Validation                     | Default  |
|-----------------------|-------------|-----------------------|--------------------------------------------------------------------------------|--------------------------------|----------|
| Token input field     | Text input  | `token-input`         | Bearer JWT. Auto-filled from Section 1. Editable manually.                     | Required, non-empty (trimmed)  | Empty    |
| "Check Health" button | Button      | `check-health-button` | Calls `GET /api/health`. Disabled when token is empty or whitespace-only.      | N/A                            | Disabled |
| Loading indicator     | Spinner     | `section2-spinner`    | Shown while `GET /api/health` is in flight.                                    | N/A                            | Hidden   |
| Response display area | Pre block   | `response-display`    | Shows `JSON.stringify(body, null, 2)` of the API response on success.          | N/A                            | Empty    |
| Status indicator      | Label/badge | `status-indicator`    | Shows the HTTP status code and text (e.g., `200 OK`, `401 Unauthorized`).      | N/A                            | Empty    |
| Error message area    | Text block  | `section2-error`      | Human-readable error. Hidden on success.                                        | N/A                            | Hidden   |

**Section 2 state transitions:**

| State              | Trigger                    | Button state | Spinner | Response area                 | Status indicator   | Error area                                                        |
|--------------------|----------------------------|--------------|---------|-------------------------------|--------------------|-------------------------------------------------------------------|
| Initial            | Page load                  | Disabled     | Hidden  | Empty                         | Empty              | Hidden                                                            |
| Ready              | Token input non-empty      | Enabled      | Hidden  | —                             | —                  | —                                                                 |
| Loading            | "Check Health" clicked     | Disabled     | Visible | Cleared                       | Cleared            | Cleared                                                           |
| Success (200)      | Response received          | Enabled      | Hidden  | `{"status": "UP"}` (pretty)   | `200 OK`           | Hidden                                                            |
| Auth error (401)   | Response received          | Enabled      | Hidden  | Empty                         | `401 Unauthorized` | `"Authentication failed: invalid or expired token."`              |
| Network error      | Status 0 / no response     | Enabled      | Hidden  | Empty                         | Empty              | `"Connection error: could not reach the backend."`               |
| Server error (5xx) | Response received          | Enabled      | Hidden  | Empty                         | `<code> <text>`    | `"An unexpected server error occurred. Please try again."`       |
| Unexpected error   | Other 4xx received         | Enabled      | Hidden  | Empty                         | `<code> <text>`    | `"An unexpected error occurred (HTTP <code>)."`                  |

> **"Raw JSON" rendering:** Angular's `HttpClient` deserializes the response automatically. The display area must re-serialize the response object using `JSON.stringify(body, null, 2)` for human-readable output.  
> **Auto-fill on success:** When Section 1 returns a successful `200 OK`, the `token` value from the response is programmatically written to the `token-input` field in Section 2.  
> **Auto-fill on failure:** When Section 1 returns a non-200 response (401, 5xx, or network error), the `token-input` field in Section 2 is **NOT cleared** — it retains its previous value.  
> **State table notation:** `Empty` means the element's **text content is an empty string** and the element **remains visible in the DOM** (not hidden). `Hidden` means the element is not rendered (`display: none` or equivalent). `Cleared` means the element's text content is **reset to an empty string as part of a state transition** — the end state is identical to `Empty`, but `Cleared` explicitly signals that a content reset action occurred during the transition (e.g., clearing stale results when a new request begins).  
> **Status indicator rendering:** The values `200 OK` and `401 Unauthorized` shown in the status indicator are **hardcoded string constants** — they are not derived from `HttpErrorResponse.statusText`. For states using the `<code> <text>` notation (5xx, unexpected 4xx), the text portion is sourced from `HttpErrorResponse.statusText`, trimmed. If `statusText` is an empty string (HTTP/2 connections or certain CORS error scenarios), only the numeric code is displayed (e.g., `500` instead of `500 Internal Server Error`).

---

## Business Rules

1. The `Authorization` header must use the Bearer scheme exactly: `Authorization: Bearer <token>`. No other scheme is accepted.
2. JWT validation on the backend must check: cryptographic signature (HS256), expiration (`exp` claim), and issuer (`iss` claim must equal `local-integration-test`). The accepted JWT algorithm (`alg` header) must be **pinned exclusively to HS256**; the backend must reject any JWT presenting `alg: none`, `alg: RS256`, or any non-HS256 value with `401 Unauthorized` and body `{ "error": "Unauthorized", "message": "Invalid token" }` (CWE-327 mitigation). Implementation using `spring-security-oauth2-resource-server` — TBD by Backend Expert.
3. JWT algorithm: **HS256**. The signing secret must be at least **256 bits (32 characters minimum)** and defined in `application-local.properties` only. The application must perform a **fail-fast startup validation** and refuse to start if the configured secret is shorter than 32 characters (TBD implementation by Backend Expert via `@Validated` configuration class or `@PostConstruct` assertion). TBD secret generation by Backend Expert.
4. JWT issuer claim: **`local-integration-test`**. The backend must reject any JWT with a different `iss` value with `401 Unauthorized` and `"Invalid token"` message.
5. The `exp` claim expiration duration is **3600 seconds** (1 hour). The `expiresIn` field in the response body must reflect this same value. Both must be derived from the same configuration property.
6. The CORS configuration must include: `Access-Control-Allow-Origin: http://localhost:4200`, `Access-Control-Allow-Headers: Authorization, Content-Type`, `Access-Control-Allow-Methods: GET, POST, OPTIONS`, `Access-Control-Max-Age: 3600`. `Access-Control-Allow-Credentials` must be **omitted or set to `false`** — Angular `HttpClient` must NOT use `withCredentials: true`. Wildcard `*` is forbidden for `Access-Control-Allow-Origin`. The CORS configuration applies to all `/api/**` routes, including both `POST /api/auth/token` and `GET /api/health`.
7. Angular proxy.conf.json is **NOT** used. Direct CORS from the backend is the approach. No proxy configuration file should be committed.
8. The `POST /api/auth/token` controller bean must be annotated with `@Profile("local")`. The Spring Boot application must be started with `-Dspring-boot.run.profiles=local` for local development. Without this profile, the endpoint must return `404`.
9. Test credentials (`testuser` / `TestPass123!`) must be defined **exclusively** in `application-local.properties`. They must not appear in `application.properties` or any shared configuration file.
10. `application-local.properties` must be listed in `.gitignore`. A template file `application-local.properties.example` must be committed to the repository with documented placeholder values (see Security Requirements).
11. The JWT token obtained in Section 1 of the Angular UI is held in **component memory only**. It must NOT be written to `localStorage`, `sessionStorage`, or cookies.
12. The token input in Section 2 must be **trimmed** before being appended to the `Authorization` header. Whitespace-only input is treated as empty; the "Check Health" button remains disabled.
13. No database or external service connection is required; the health endpoint verifies only that the application context is alive.
14. Spring Boot Actuator **must NOT be included** in the `pom.xml` for this integration test. This eliminates all Actuator endpoint conflicts and avoids exposing operational data. If Actuator is inadvertently present on the classpath, all endpoints must be disabled via `management.endpoints.enabled-by-default=false`.
15. All `401` error responses from the backend must return `Content-Type: application/json` and a body with shape `{ "error": "Unauthorized", "message": "<reason>" }`. A custom `AuthenticationEntryPoint` is required; Spring Security's default empty-body behavior is NOT acceptable. TBD by Backend Expert.
16. Credential validation for `POST /api/auth/token` must compare the submitted `username` and `password` against `app.local.auth.username` and `app.local.auth.password` property values **only** — no database lookup or external identity provider (CWE-287 mitigation).
17. `app.local.auth.password` in `application-local.properties` must use Spring Security's `{noop}` prefix (plaintext comparison). This is an **explicit, accepted security trade-off for local development only** — never acceptable in any non-local environment.
18. The `SecurityFilterChain` that secures `GET /api/health` with JWT validation applies to **all Spring profiles**. Only the `POST /api/auth/token` controller bean is `@Profile("local")`-gated.
19. `application.properties` must set `server.error.include-stacktrace=never` and `server.error.include-message=never` to prevent stack trace and internal path disclosure in error responses (CWE-209 mitigation).
20. When `POST /api/auth/token` receives a request with multiple simultaneously blank/missing fields, the `400 Bad Request` response must return **only one** validation error message (not an array). The reported error must be deterministic: when both `username` and `password` are absent or blank, the `username` field error is returned first (**DTO declaration order** — `username` is declared before `password` in the request DTO class). TBD enforcement by Backend Expert (e.g., iterating over the `ConstraintViolation` set in the order fields appear in the DTO class declaration, selecting the first violation).
21. The custom `AuthenticationEntryPoint` must produce distinct `message` values based on the JWT failure type: `"Missing or invalid token"` when the `Authorization` header is absent or not in `Bearer <value>` format; `"Token expired"` when the JWT `exp` claim has passed; `"Invalid token"` for all other failures (wrong signature, wrong `iss`, unsupported `alg` including `alg: none`, malformed structure). TBD implementation by Backend Expert — must inspect the exception/error type produced by `spring-security-oauth2-resource-server` to discriminate expired from invalid.

---

## Edge Cases & Error Scenarios

| Scenario                                        | Expected Behaviour                                                                                                 |
|-------------------------------------------------|--------------------------------------------------------------------------------------------------------------------|
| Section 1: one field empty or whitespace-only   | If either `username-input` or `password-input` is empty or contains only whitespace characters, it is treated as empty. The `get-token-button` remains disabled; no HTTP request is made. (Mirrors Section 2 `token-input` whitespace behaviour.) |
| Section 1: one field empty                      | "Get Token" button remains disabled; no HTTP request is made.                                                      |
| Section 1: wrong credentials                    | `POST /api/auth/token` returns `401`; Section 1 error: `"Invalid credentials. Please check your username and password."` |
| Section 1: both fields absent (direct API call) | Only reachable via direct API call (UI prevents this). Backend returns `400 Bad Request` with body `{ "error": "Bad Request", "message": "username must not be blank" }` — **first validation error only** (single string, not an array). |
| Section 1: backend unreachable                  | Angular `HttpClient` status 0; Section 1 error: `"Connection error: could not reach the backend."`                |
| Section 1: server returns 5xx                   | Section 1 error: `"An unexpected server error occurred. Please try again."`                                        |
| Section 1: profile not active (`404`)           | Section 1 error: `"An unexpected error occurred (HTTP 404)."`                                                      |
| Section 2: token field empty or whitespace-only | "Check Health" button remains disabled; no HTTP request is made.                                                   |
| Section 2: malformed JWT                        | Backend returns `401` with `"Invalid token"`; Section 2 error: `"Authentication failed: invalid or expired token."` |
| Section 2: expired JWT                          | Backend returns `401` with `"Token expired"`; Section 2 error: `"Authentication failed: invalid or expired token."` |
| Section 2: wrong issuer in JWT                  | Backend returns `401` with `"Invalid token"`; Section 2 error: `"Authentication failed: invalid or expired token."` |
| Section 2: wrong signature in JWT               | Backend returns `401` with `"Invalid token"`; Section 2 error: `"Authentication failed: invalid or expired token."` |
| Section 2: backend unreachable                  | Angular `HttpClient` status 0; Section 2 error: `"Connection error: could not reach the backend."`                |
| Section 2: backend returns 5xx                  | Section 2 error: `"An unexpected server error occurred. Please try again."`                                        |
| Section 2: backend returns unexpected 4xx       | Section 2 error: `"An unexpected error occurred (HTTP <code>)."`                                                   |
| Section 2: non-Bearer `Authorization` header    | If the `Authorization` header is present but does not use the Bearer scheme (e.g., `Authorization: Basic ...`), the backend returns `401` with `"Missing or invalid token"`; Section 2 error: `"Authentication failed: invalid or expired token."` |
| CORS misconfiguration                           | Browser blocks preflight; frontend shows `"Connection error..."` (browser console shows CORS policy error).        |
| Auto-fill Section 1 → Section 2                 | After successful `POST /api/auth/token`, `token-input` in Section 2 is populated with the returned JWT.           |

---

## Security Requirements

- **Authentication required:** Yes — Bearer JWT on `GET /api/health`.
- **Authorization:** Any successfully authenticated user (no role distinction for this test).
- **JWT algorithm:** HS256. The signing secret must be minimum 256 bits (32 characters minimum). Defined in `application-local.properties` only. Never logged or exposed. The backend must **pin the accepted algorithm exclusively to HS256** and reject any JWT presenting `alg: none`, `alg: RS256`, or any non-HS256 algorithm header with `401 Unauthorized` (CWE-327 mitigation).
- **JWT library:** `spring-security-oauth2-resource-server` (included with Spring Boot 3.5.x). TBD implementation by Backend Expert.
- **JWT issuer (`iss`):** `local-integration-test`. The backend must reject tokens with any other issuer.
- **JWT claims validated:** `exp` (expiration), `iss` (issuer = `local-integration-test`), `alg` (must be HS256), signature integrity.
- **JWT secret startup validation:** The application must fail to start if the configured secret is shorter than 32 characters. TBD by Backend Expert.
- **Credential validation mechanism:** `username` and `password` are validated by direct comparison against `app.local.auth.username` and `app.local.auth.password` property values only — no database lookup (CWE-287 mitigation).
- **Password encoding:** `app.local.auth.password` in `application-local.properties` uses Spring Security `{noop}` prefix (plaintext). **Explicit trade-off: acceptable for local development only — never for non-local environments.**
- **SecurityFilterChain scope:** The `SecurityFilterChain` securing `GET /api/health` applies to all Spring profiles. Only the `POST /api/auth/token` controller bean is `@Profile("local")`-gated.
- **Test credentials:** `username: testuser`, `password: TestPass123!`. These values are documented in this spec; the `.example` file uses synthetic placeholders. Credentials must not appear in any shared configuration file.
- **`application-local.properties.example` — committed template content:**
  ```
  # Local-only test credentials — NEVER use in any shared or deployed environment
  # Actual test credentials are documented in docs/initial-integration-test.md
  app.local.auth.username=REPLACE_WITH_LOCAL_TEST_USERNAME
  app.local.auth.password=REPLACE_WITH_LOCAL_TEST_PASSWORD
  # JWT signing secret — minimum 32 characters, randomly generated
  app.jwt.secret=REPLACE_WITH_AT_LEAST_32_CHARACTER_RANDOM_SECRET
  app.jwt.issuer=local-integration-test
  app.jwt.expiration-seconds=3600
  ```
- **`application-local.properties` in `.gitignore`:** mandatory — entry must use `**/application-local.properties` pattern to match the file at any directory depth. This file must never be committed to version control.
- **`@Profile("local")` enforcement:** `POST /api/auth/token` must not be accessible without the `local` Spring profile active.
- **Spring Boot Actuator:** NOT included in `pom.xml`. This eliminates all endpoint conflicts with `/api/health`.
- **Error response hardening:** `application.properties` must include `server.error.include-stacktrace=never` and `server.error.include-message=never` to prevent stack trace and internal message disclosure (CWE-209 mitigation).
- **HTTPS:** Not required for local development. HTTPS/TLS is **mandatory** for all non-local environments and must be enforced before any deployment beyond localhost.
- **Input validation:** `username` and `password` validated server-side (non-blank, max length). User-supplied values written to logs must be sanitized to prevent CRLF injection (CWE-117 mitigation). Token input on the Angular side is trimmed before use.
- **No sensitive data in logs:** JWT tokens, passwords, and the `Authorization` header value must never appear in application logs at any level (INFO, DEBUG, TRACE). TBD log masking strategy by Backend Expert.
- **Token storage in Angular:** component memory only. No `localStorage`, `sessionStorage`, or cookies.
- **Angular `withCredentials`:** Angular `HttpClient` must NOT use `withCredentials: true` — no cookies are involved in this feature.
- **Angular proxy.conf.json:** NOT used. No proxy configuration file should exist in the repository.
- **CORS:** `Access-Control-Allow-Origin: http://localhost:4200` explicit. `Access-Control-Allow-Credentials` must be omitted or set to `false`. Wildcard `*` forbidden. CORS applies to all `/api/**` routes (both `POST /api/auth/token` and `GET /api/health`).
- **Spec credentials (CWE-312):** The values `testuser` and `TestPass123!` appear in this document, which is committed to version control. Risk is low for a private or local-only repository, but if the repository is public or scanned by secret detection tools (gitleaks, detect-secrets), an allowlist entry for `docs/initial-integration-test.md` must be added to the scanner configuration to suppress false positives. These credentials are exclusively for local development and carry no real-world access.

---

## Non-Functional Requirements

- **Response time (observational):** `GET /api/health` is expected to respond in < 500ms on a developer machine under zero concurrent load. This is an **observational target only** — no formal SLA validation is required for this integration test. Formal performance and load tests are explicitly out of scope.
- **Backend startup:** Application must be ready to serve requests within **60 seconds** of the `mvn spring-boot:run -Dspring-boot.run.profiles=local` command. _Measurement: from command execution until the Spring Boot "Started [ApplicationName] in X seconds" log line appears in the console._
- **Frontend startup:** Angular dev server must be ready within **120 seconds** of the `ng serve` command. _Measurement: from command execution until the `Compiled successfully` message appears in the Angular CLI console._
- **Data volume:** N/A — no persistent data in this test.
- **Availability:** Local development only — no high-availability requirements.
- **Browser compatibility:** Angular app must run in **Google Chrome** latest stable (minimum Chrome 120). No other browsers are in scope for this test.

---

## Prerequisites

The following tools must be installed on the developer machine before running this application:

| Tool          | Required Version | Notes                                                 |
|---------------|------------------|-------------------------------------------------------|
| Java          | 21 LTS           | Any distribution — Eclipse Temurin recommended        |
| Apache Maven  | 3.9.x+           | Used to build and run the Spring Boot backend         |
| Node.js       | 20 LTS           | Required by Angular CLI                               |
| npm           | 10.x+            | Bundled with Node.js 20 LTS                           |
| Angular CLI   | 18.2.x           | Install via: `npm install -g @angular/cli@18.2`       |
| Google Chrome | Latest stable    | For running and testing the Angular frontend          |
| `.nvmrc`      | Node.js `20`     | A `.nvmrc` file containing `20` must be committed to the repository root to enforce the Node.js LTS version across all developer machines (compatible with `nvm`, `fnm`, and similar version managers). |

---

## Dependencies

| Dependency                    | Required Version       | Notes                                                                                    |
|-------------------------------|------------------------|------------------------------------------------------------------------------------------|
| Java                          | 21 LTS                 | —                                                                                        |
| Spring Boot                   | 3.5.x (min 3.5.0)      | Use the currently-supported Spring Boot lifecycle line. 3.3.x EOL ~Nov 2025 — Backend Expert must verify and pin an exact patch version in `pom.xml` before the first implementation PR. |
| Spring Security               | Included in Boot 3.5.x | JWT via `spring-security-oauth2-resource-server` (decided — see Business Rule 2 and Security Requirements)   |
| Angular                       | 18.2.x                 | Pin to latest stable 18.2.x patch at implementation time; must be locked in `package.json` using an **exact version without `^` or `~`** (e.g., `"@angular/core": "18.2.14"`).  |
| Angular `HttpClient`          | Provided by Angular 18 | Bootstrapped with `provideHttpClient()` in `app.config.ts` — NOT `HttpClientModule`      |
| No database                   | N/A                    | No persistence layer required                                                            |
| No external identity provider | N/A                    | JWT issued locally via `POST /api/auth/token`                                            |

---

## Out of Scope

- Database integration or any persistence layer.
- Production, staging, or Docker/Kubernetes deployment configuration.
- Role-based access control beyond a single authenticated user.
- JWT refresh token flow.
- Frontend routing beyond a single root page.
- Formal performance and load tests (the observational target in the NFR section does not require automated tooling).
- CI/CD pipeline configuration.
- HTTPS/TLS configuration.
- Spring Boot Actuator configuration (Backend Expert must handle potential conflict between `/actuator/health` and `/api/health`).
- Angular proxy.conf.json (not used in this setup).
- Token persistence (localStorage, sessionStorage, cookies).
- Multi-browser compatibility beyond Google Chrome latest stable.
- Automated tests (unit, integration, E2E) — to be defined and implemented by `@qa-expert` in a subsequent task.

---

## Open Questions

_(None — spec approved. All blocking issues resolved across five approval gate rounds.)_
