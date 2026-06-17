# Feature: Music Library — Songs, Albums, Genres & Artists CRUD

**Status:** APPROVED — v6
**Created:** 2026-06-17
**Updated:** 2026-06-17 (v6 — Round 3 findings resolved; spec approved for implementation)
**Author:** Product Owner

> **v6 Change Log — Round 3 findings resolved:**
> - **Backend B1** — 404 error code clarified: all `404 Not Found` responses use error code `NOT_FOUND` in the `ErrorResponse` DTO (`{ "error": "NOT_FOUND", "message": "..." }`). `GlobalExceptionHandler` must map `EntityNotFoundException` (or equivalent) to this shape.
> - **Backend B2** — PUT Song error table expanded: explicit 422 codes (`ARTIST_NOT_FOUND`, `GENRE_NOT_FOUND`, `ALBUM_NOT_FOUND`) now listed in PUT `/api/songs/{id}` error table.
> - **Backend B3** — POST required fields clarified: all fields marked "Required: Yes" in the POST request body tables are mandatory. Fields marked "Required: No" may be omitted or sent as `null`. This applies identically to PUT (full replacement).
> - **QA W2** — AC added: `PUT /api/songs/{id}` with explicit `albumId: null` → `200 OK` with `"albumId": null` in response (user-initiated disassociation).
> - **QA W3** — Edge case added: `GET /api/{entity}` when no records exist → `200 OK` with empty array `[]` (not `204`).
> - **QA W4** — BR-03 complementary AC added: `POST /api/songs` with `releaseYear > album.releaseYear` → `201 Created` (BR-03 is permissive in both directions).
> - **QA W1** — Multi-field validation note added: ACs for validation errors assume a single invalid field at a time. Multi-field error determinism (DTO declaration order) applies only when multiple Bean Validation constraints fail simultaneously; test cases should send one invalid field per request.
> - **Security W1** — JWT `exp` claim requirement added to Security Requirements.
> - **Security W2** — H2 console requirement added: `spring.h2.console.enabled=true` only for `local` profile; must be `false` in all other profiles.
> - **DevOps W1** — H2 JDBC URL must include `DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE` to prevent in-memory DB from closing between connection pool cycles.
> - **Frontend W3** — Genre decade client-side validation explicitly requires year to be a multiple of 10 (aligned with BR-04).

> **v5 Change Log — Blockers resolved from approval gate round 2:**
> - **Backend B1** — Clarified which FK fields are required vs optional in PUT per entity: Album requires `artistId` and `genreId` (non-null); Song requires `artistId` and `genreId` (non-null), `albumId` is optional (may be `null`). Added explicit note to Common PUT Rules and to each entity's PUT endpoint definition.
> - **Backend B2** — `@Max(currentYear)` is not a compile-time constant. Added requirement for a `@ValidYearNotFuture` custom annotation with a `ConstraintValidator<ValidYearNotFuture, Integer>` that evaluates `Year.now().getValue()` at runtime. Backend Expert must implement this alongside the `@ValidDecade` validator.
> - **Backend B3** — Flyway: added `spring.jpa.hibernate.ddl-auto=validate` (prod) / `none` (local with Flyway) requirement. Added requirement for vendor-neutral SQL in Flyway migration scripts (no dialect-specific DDL). H2 compatibility mode `MODE=PostgreSQL` recommended for local profile to share a single script set.
> - **Backend B4** — CORS `cors.allowed-origin` for prod: injected via environment variable `CORS_ALLOWED_ORIGIN`, bound to Spring property using `${cors.allowed-origin:http://localhost:4200}` placeholder. Backend Expert must use this placeholder in `SecurityConfig`; DevOps Expert injects the variable via K8s ConfigMap.
> - **Backend W1** — BR-04 updated: `decade` year must be a multiple of 10 (e.g., `"2023s"` is invalid even if year ≤ current year).
> - **Backend W2** — BR-16 added: cascade delete behaviour implemented at **service layer** (explicit UPDATE then DELETE), not via DB `ON DELETE SET NULL` constraint.
> - **Frontend B10** — AuthInterceptor null-token behaviour specified: if token is null, the `Authorization` header is omitted and the request proceeds unauthenticated; the backend returns `401`; the `401` error handler clears the token and shows the session-expired message.
> - **QA B1** — PUT year/decade validation ACs added for all four entities.
> - **QA B2** — Blanket 401 AC added covering all POST, PUT, and DELETE operations across all entities.
> - **QA B3** — BR-03 positive AC added (song with `releaseYear` earlier than its album accepted).
> - **QA B4** — AC added: `PUT /api/songs/{id}` with non-existent `albumId` → `422 ALBUM_NOT_FOUND`.
> - **QA B5** — AC added: `POST /api/songs` with explicit `"albumId": null` → `201 Created` with `"albumId": null` in response.

> **v4 Change Log — Blockers and priority warnings resolved from approval gate round 1:**
> - **Backend B1** — PUT body for `/api/albums/{id}` and `/api/songs/{id}` explicitly defined as identical to POST (full replacement semantics).
> - **Backend B2** — FK null contradiction resolved: PUT always requires all mandatory FKs. A record with a null FK (from cascade delete) must supply a valid FK in any subsequent PUT; sending `null` for a required FK returns `400 VALIDATION_ERROR`.
> - **Backend B3** — Minimum year `1000` defined for `birthYear`, `releaseYear`, and the year extracted from `decade`.
> - **Backend B4** — Error shape for `409`/`422` explicitly references the existing `ErrorResponse` DTO.
> - **Backend W1** — `Album.title` and `Song.title` have no uniqueness constraint (BR-12 added).
> - **Backend W2** — No cross-entity constraint between `Song.artistId` and `Album.artistId`; compilation albums explicitly allowed (BR-13 added).
> - **Frontend B1** — `AppComponent` restructured as shell with `<router-outlet>` and top navigation bar.
> - **Frontend B2** — `LoginComponent` → route `/login`; `HealthComponent` → route `/health`.
> - **Frontend B3** — Modal mechanism: Angular CDK Dialog (`@angular/cdk`) — new dependency.
> - **Frontend B4** — JWT attachment: centralized `AuthInterceptor` registered via `withInterceptors`.
> - **Frontend B5** — `albumId` "None" sends `"albumId": null` in request body (field present with null value, not omitted).
> - **Frontend B6** — Auth gate criterion: `token !== null` (presence check only; no client-side expiration parsing).
> - **Frontend W1** — Token storage: memory-only. "localStorage" reference removed from spec.
> - **DevOps B1** — PostgreSQL topology: in-cluster StatefulSet + PVC.
> - **DevOps B2** — Dockerfile: TBD by DevOps Expert (out of scope for this spec iteration; noted as dependency).
> - **DevOps B3** — Spring production profile: `prod` (`SPRING_PROFILES_ACTIVE=prod`).
> - **DevOps B4** — Schema migration: Flyway (runs on application startup).
> - **DevOps B5** — CORS `allowed-origin` configurable via `cors.allowed-origin` Spring property (no hardcoded `localhost` in prod profile).
> - **QA B1** — Business Rules renumbered sequentially (BR-11 moved to correct position after BR-10).
> - **QA B2** — `GET /{id}` 200 OK ACs added for Genre, Album, and Song.
> - **QA B3** — `PUT /api/albums/{id}` ACs added (happy path + 404 + 422 sad paths).
> - **QA B4** — Future year validation sad path ACs added for Artist, Album, Genre, and Song.
> - **QA B5** — `DELETE /{id}` 404 ACs added for Genre, Album, and Song.
> - **QA B6** — `PUT /{id}` 404 ACs added for all four entities.
> - **QA B7** — Cascade verification defined: `GET` on a linked child record after parent deletion returns FK field as `null` in the response body.
> - **QA B8** — `Album.title` and `Song.title` uniqueness explicitly stated: no constraint (BR-12).
> - **QA B9** — Response body contract section referenced in AC section header.
> - **Security B1** — CORS `Access-Control-Allow-Methods` updated to `GET, POST, PUT, DELETE, OPTIONS`.
> - **Security B2** — Cascade delete threat model documented and risk explicitly accepted (BR-14).
> - **Security W3** — PUT body must NOT include `id` field; path ID always prevails (BR-15 added).

---

## Summary

This feature transforms the application into a **music library API**. It introduces four core domain entities — **Artist**, **Genre**, **Album**, and **Song** — each exposed through a full CRUD REST API. Songs are linked to an Artist (required), a Genre (required), and optionally an Album. Albums are linked to an Artist (required) and a Genre (required). Genres and Artists stand alone. All write operations (`POST`, `PUT`, `DELETE`) require JWT authentication. Read operations (`GET`) are publicly accessible without a token. The feature covers data persistence, input validation, relationship management, cascade behaviour on deletion, and an Angular frontend UI for all four entities.

---

## Actors & Roles

| Actor | Authentication | Permitted Operations |
|---|---|---|
| Anonymous user | None (no JWT required) | `GET` any resource (`/api/artists`, `/api/genres`, `/api/albums`, `/api/songs` and their `/{id}` variants) |
| Authenticated user | Valid JWT token (single user defined in `application-local.properties`) | All CRUD operations: `POST`, `PUT`, `DELETE` on any resource |

No role distinction exists. Any valid JWT grants full write access.

---

## Acceptance Criteria

All responses conform to the Response Body Shapes defined in the API Contract section.

### Artist

- **Given** an anonymous user, **when** they `GET /api/artists`, **then** `200 OK` is returned with the full list of artists.
- **Given** an anonymous user, **when** they `GET /api/artists/{id}` with an existing id, **then** `200 OK` is returned with the Artist object.
- **Given** an anonymous user, **when** they `GET /api/artists/{id}` with a non-existent id, **then** `404 Not Found` is returned with error code `NOT_FOUND`.
- **Given** an authenticated user, **when** they `POST /api/artists` with valid `name`, `country`, and `birthYear`, **then** the artist is persisted and `201 Created` is returned with the created resource.
- **Given** an authenticated user, **when** they `POST /api/artists` with a `name` that already exists (case-insensitive), **then** `409 Conflict` is returned with error code `ARTIST_ALREADY_EXISTS`.
- **Given** an authenticated user, **when** they `POST /api/artists` with a `birthYear` greater than the current year, **then** `400 Bad Request` is returned with error code `VALIDATION_ERROR`.
- **Given** an authenticated user, **when** they `POST /api/artists` with a `birthYear` less than 1000, **then** `400 Bad Request` is returned with error code `VALIDATION_ERROR`.
- **Given** a user without a valid JWT, **when** they `POST /api/artists`, **then** `401 Unauthorized` is returned with error code `UNAUTHORIZED`.
- **Given** an authenticated user, **when** they `PUT /api/artists/{id}` with valid data, **then** the artist is updated and `200 OK` is returned with the updated Artist object.
- **Given** an authenticated user, **when** they `PUT /api/artists/{id}` with a non-existent id, **then** `404 Not Found` is returned with error code `NOT_FOUND`.
- **Given** an authenticated user, **when** they `PUT /api/artists/{id}` with a `name` that already exists on a different artist (case-insensitive), **then** `409 Conflict` is returned with error code `ARTIST_ALREADY_EXISTS`.
- **Given** an authenticated user, **when** they `DELETE /api/artists/{id}` and the artist is referenced by songs or albums, **then** `artistId` is set to `null` on all linked songs and albums, the artist is deleted, and `204 No Content` is returned.
- **Given** an authenticated user, **when** they `DELETE /api/artists/{id}` with a non-existent id, **then** `404 Not Found` is returned.
- **Given** a cascade delete has occurred on an Artist, **when** `GET /api/songs/{linkedSongId}` or `GET /api/albums/{linkedAlbumId}` is called, **then** the response body contains `"artistId": null`.
- **Given** an authenticated user, **when** they `PUT /api/artists/{id}` with a `birthYear` greater than the current year, **then** `400 Bad Request` is returned with error code `VALIDATION_ERROR`.
- **Given** a user without a valid JWT, **when** they `PUT /api/artists/{id}`, **then** `401 Unauthorized` is returned with error code `UNAUTHORIZED`.
- **Given** a user without a valid JWT, **when** they `DELETE /api/artists/{id}`, **then** `401 Unauthorized` is returned with error code `UNAUTHORIZED`.

### Genre

- **Given** an anonymous user, **when** they `GET /api/genres`, **then** `200 OK` is returned with the full list of genres.
- **Given** an anonymous user, **when** they `GET /api/genres/{id}` with an existing id, **then** `200 OK` is returned with the Genre object.
- **Given** an anonymous user, **when** they `GET /api/genres/{id}` with a non-existent id, **then** `404 Not Found` is returned.
- **Given** an authenticated user, **when** they `POST /api/genres` with a valid `name` and `decade`, **then** the genre is persisted and `201 Created` is returned.
- **Given** an authenticated user, **when** they `POST /api/genres` with a `name` that already exists (case-insensitive), **then** `409 Conflict` is returned with error code `GENRE_ALREADY_EXISTS`.
- **Given** an authenticated user, **when** they `POST /api/genres` with a `decade` representing a future decade (e.g., `"2080s"`), **then** `400 Bad Request` is returned with error code `VALIDATION_ERROR`.
- **Given** an authenticated user, **when** they `POST /api/genres` with an invalid `decade` format (e.g., `"1980"` or `"198"`), **then** `400 Bad Request` is returned with error code `VALIDATION_ERROR`.
- **Given** an authenticated user, **when** they `PUT /api/genres/{id}` with valid data, **then** the genre is updated and `200 OK` is returned.
- **Given** an authenticated user, **when** they `PUT /api/genres/{id}` with a non-existent id, **then** `404 Not Found` is returned.
- **Given** an authenticated user, **when** they `PUT /api/genres/{id}` with a `name` that already exists on a different genre (case-insensitive), **then** `409 Conflict` is returned with error code `GENRE_ALREADY_EXISTS`.
- **Given** an authenticated user, **when** they `DELETE /api/genres/{id}` and the genre is referenced by songs or albums, **then** `genreId` is set to `null` on all linked songs and albums, the genre is deleted, and `204 No Content` is returned.
- **Given** an authenticated user, **when** they `DELETE /api/genres/{id}` with a non-existent id, **then** `404 Not Found` is returned.
- **Given** a cascade delete has occurred on a Genre, **when** `GET /api/songs/{linkedSongId}` or `GET /api/albums/{linkedAlbumId}` is called, **then** the response body contains `"genreId": null`.
- **Given** an authenticated user, **when** they `PUT /api/genres/{id}` with a `decade` representing a future decade (e.g., `"2080s"`), **then** `400 Bad Request` is returned with error code `VALIDATION_ERROR`.
- **Given** an authenticated user, **when** they `PUT /api/genres/{id}` with an invalid `decade` format (e.g., `"1980"` or `"198"`), **then** `400 Bad Request` is returned with error code `VALIDATION_ERROR`.
- **Given** a user without a valid JWT, **when** they `POST /api/genres`, **then** `401 Unauthorized` is returned with error code `UNAUTHORIZED`.
- **Given** a user without a valid JWT, **when** they `PUT /api/genres/{id}`, **then** `401 Unauthorized` is returned with error code `UNAUTHORIZED`.
- **Given** a user without a valid JWT, **when** they `DELETE /api/genres/{id}`, **then** `401 Unauthorized` is returned with error code `UNAUTHORIZED`.

### Album

- **Given** an anonymous user, **when** they `GET /api/albums`, **then** `200 OK` is returned with the full list of albums.
- **Given** an anonymous user, **when** they `GET /api/albums/{id}` with an existing id, **then** `200 OK` is returned with the Album object.
- **Given** an anonymous user, **when** they `GET /api/albums/{id}` with a non-existent id, **then** `404 Not Found` is returned.
- **Given** an authenticated user, **when** they `POST /api/albums` with a valid `title`, `artistId`, `releaseYear`, and `genreId`, **then** the album is persisted and `201 Created` is returned.
- **Given** an authenticated user, **when** they `POST /api/albums` with an `artistId` that does not exist, **then** `422 Unprocessable Entity` is returned with error code `ARTIST_NOT_FOUND`.
- **Given** an authenticated user, **when** they `POST /api/albums` with a `genreId` that does not exist, **then** `422 Unprocessable Entity` is returned with error code `GENRE_NOT_FOUND`.
- **Given** an authenticated user, **when** they `POST /api/albums` with a `releaseYear` greater than the current year, **then** `400 Bad Request` is returned with error code `VALIDATION_ERROR`.
- **Given** an authenticated user, **when** they `PUT /api/albums/{id}` with valid `title`, `artistId`, `releaseYear`, and `genreId`, **then** the album is updated and `200 OK` is returned with the updated Album object.
- **Given** an authenticated user, **when** they `PUT /api/albums/{id}` with a non-existent id, **then** `404 Not Found` is returned.
- **Given** an authenticated user, **when** they `PUT /api/albums/{id}` with an `artistId` that does not exist, **then** `422 Unprocessable Entity` is returned with error code `ARTIST_NOT_FOUND`.
- **Given** an authenticated user, **when** they `PUT /api/albums/{id}` with a `genreId` that does not exist, **then** `422 Unprocessable Entity` is returned with error code `GENRE_NOT_FOUND`.
- **Given** an authenticated user, **when** they `DELETE /api/albums/{id}` and it has associated songs, **then** `albumId` is set to `null` on all linked songs, the album is deleted, and `204 No Content` is returned.
- **Given** an authenticated user, **when** they `DELETE /api/albums/{id}` with a non-existent id, **then** `404 Not Found` is returned.
- **Given** a cascade delete has occurred on an Album, **when** `GET /api/songs/{linkedSongId}` is called, **then** the response body contains `"albumId": null`.
- **Given** an authenticated user, **when** they `PUT /api/albums/{id}` with a `releaseYear` greater than the current year, **then** `400 Bad Request` is returned with error code `VALIDATION_ERROR`.
- **Given** a user without a valid JWT, **when** they `POST /api/albums`, **then** `401 Unauthorized` is returned with error code `UNAUTHORIZED`.
- **Given** a user without a valid JWT, **when** they `PUT /api/albums/{id}`, **then** `401 Unauthorized` is returned with error code `UNAUTHORIZED`.
- **Given** a user without a valid JWT, **when** they `DELETE /api/albums/{id}`, **then** `401 Unauthorized` is returned with error code `UNAUTHORIZED`.

### Song

- **Given** an anonymous user, **when** they `GET /api/songs`, **then** `200 OK` is returned with the full list of songs.
- **Given** an anonymous user, **when** they `GET /api/songs/{id}` with an existing id, **then** `200 OK` is returned with the Song object.
- **Given** an anonymous user, **when** they `GET /api/songs/{id}` with a non-existent id, **then** `404 Not Found` is returned.
- **Given** an authenticated user, **when** they `POST /api/songs` with valid `title`, `artistId`, `releaseYear`, `genreId`, and optional `albumId`, **then** the song is persisted and `201 Created` is returned.
- **Given** an authenticated user, **when** they `POST /api/songs` with an `artistId` that does not exist, **then** `422 Unprocessable Entity` is returned with error code `ARTIST_NOT_FOUND`.
- **Given** an authenticated user, **when** they `POST /api/songs` with a `genreId` that does not exist, **then** `422 Unprocessable Entity` is returned with error code `GENRE_NOT_FOUND`.
- **Given** an authenticated user, **when** they `POST /api/songs` with an `albumId` that does not exist, **then** `422 Unprocessable Entity` is returned with error code `ALBUM_NOT_FOUND`.
- **Given** an authenticated user, **when** they `POST /api/songs` with a `releaseYear` greater than the current year, **then** `400 Bad Request` is returned with error code `VALIDATION_ERROR`.
- **Given** an authenticated user, **when** they `PUT /api/songs/{id}` with valid data, **then** the song is updated and `200 OK` is returned.
- **Given** an authenticated user, **when** they `PUT /api/songs/{id}` with a non-existent id, **then** `404 Not Found` is returned.
- **Given** an authenticated user, **when** they `DELETE /api/songs/{id}` with an existing id, **then** `204 No Content` is returned.
- **Given** an authenticated user, **when** they `DELETE /api/songs/{id}` with a non-existent id, **then** `404 Not Found` is returned.
- **Given** an authenticated user, **when** they `PUT /api/songs/{id}` with a `releaseYear` greater than the current year, **then** `400 Bad Request` is returned with error code `VALIDATION_ERROR`.
- **Given** an authenticated user, **when** they `PUT /api/songs/{id}` with an `albumId` that does not exist, **then** `422 Unprocessable Entity` is returned with error code `ALBUM_NOT_FOUND`.
- **Given** an authenticated user, **when** they `POST /api/songs` with `"albumId": null` explicitly in the request body, **then** the song is persisted without an album association, `201 Created` is returned, and the response body contains `"albumId": null`.
- **Given** an authenticated user, **when** they `PUT /api/songs/{id}` with explicit `"albumId": null` in the request body, **then** the song is updated with no album association, `200 OK` is returned, and the response body contains `"albumId": null`.
- **Given** an Album with `releaseYear: 1970`, **when** an authenticated user `POST /api/songs` with `releaseYear: 1980` and that `albumId`, **then** `201 Created` is returned (song releaseYear after album releaseYear is also accepted — BR-03 is permissive in both directions).
- **Given** a user without a valid JWT, **when** they `POST /api/songs`, **then** `401 Unauthorized` is returned with error code `UNAUTHORIZED`.
- **Given** a user without a valid JWT, **when** they `PUT /api/songs/{id}`, **then** `401 Unauthorized` is returned with error code `UNAUTHORIZED`.
- **Given** a user without a valid JWT, **when** they `DELETE /api/songs/{id}`, **then** `401 Unauthorized` is returned with error code `UNAUTHORIZED`.

---

## API Contract

### Common Response Shape — Error

All error responses (`400`, `401`, `404`, `409`, `422`, `500`) use the existing `ErrorResponse` DTO:

```json
{
  "error": "<ERROR_CODE>",
  "message": "<Human-readable message>"
}
```

### Common Rules for PUT Endpoints

- PUT performs a **full replacement** of the resource. All fields required by POST are also required by PUT.
- The request body for PUT must **NOT** include the `id` field. The path parameter `{id}` always prevails; any `id` present in the body is silently ignored (see BR-15).
- **Required vs optional FKs per entity in PUT:**
  - `PUT /api/albums/{id}`: `artistId` and `genreId` are **required** (must be non-null, must reference existing entities).
  - `PUT /api/songs/{id}`: `artistId` and `genreId` are **required** (non-null); `albumId` is **optional** (may be `null` to clear the album association).
- If a record has a required FK set to `null` by a previous cascade delete, any subsequent PUT on that record must supply a valid non-null value for that FK. Sending `null` for a required FK returns `400 VALIDATION_ERROR`.

---

### Artist Endpoints

#### `POST /api/artists`
- **Auth required:** Yes — valid JWT Bearer token
- **Request body:**

| Field | Type | Required | Validation |
|---|---|---|---|
| `name` | String | Yes | Non-blank; max 200 chars; unique (case-insensitive) |
| `country` | String | Yes | Non-blank; max 100 chars |
| `birthYear` | Integer | Yes | Min 1000; max = current calendar year |

- **Success:** `201 Created` — returns created Artist object
- **Errors:**

| HTTP Status | Error Code | Condition |
|---|---|---|
| 400 | `VALIDATION_ERROR` | Missing or invalid fields (including `birthYear` < 1000 or > current year) |
| 401 | `UNAUTHORIZED` | Missing or invalid JWT |
| 409 | `ARTIST_ALREADY_EXISTS` | An artist with the same name already exists (case-insensitive) |

#### `GET /api/artists`
- **Auth required:** No
- **Success:** `200 OK` — returns array of Artist objects (no pagination)

#### `GET /api/artists/{id}`
- **Auth required:** No
- **Success:** `200 OK` — returns Artist object
- **Errors:** `404 NOT_FOUND`

#### `PUT /api/artists/{id}`
- **Auth required:** Yes — valid JWT Bearer token
- **Request body:** same shape as POST
- **Success:** `200 OK` — returns updated Artist object
- **Errors:** `400`, `401`, `404`, `409`

#### `DELETE /api/artists/{id}`
- **Auth required:** Yes — valid JWT Bearer token
- **Success:** `204 No Content` — `artistId` set to `null` on all linked songs and albums
- **Errors:** `401`, `404`

---

### Genre Endpoints

#### `POST /api/genres`
- **Auth required:** Yes — valid JWT Bearer token
- **Request body:**

| Field | Type | Required | Validation |
|---|---|---|---|
| `name` | String | Yes | Non-blank; max 100 chars; unique (case-insensitive) |
| `decade` | String | Yes | Must match pattern `^\d{4}s$` (e.g., `"1970s"`); extracted year must be ≥ 1000 and ≤ current calendar year |

- **Success:** `201 Created` — returns created Genre object
- **Errors:**

| HTTP Status | Error Code | Condition |
|---|---|---|
| 400 | `VALIDATION_ERROR` | Missing or invalid fields |
| 401 | `UNAUTHORIZED` | Missing or invalid JWT |
| 409 | `GENRE_ALREADY_EXISTS` | A genre with the same name already exists (case-insensitive comparison) |

#### `GET /api/genres`
- **Auth required:** No
- **Success:** `200 OK` — returns array of Genre objects (no pagination)

#### `GET /api/genres/{id}`
- **Auth required:** No
- **Success:** `200 OK` — returns Genre object
- **Errors:** `404 NOT_FOUND`

#### `PUT /api/genres/{id}`
- **Auth required:** Yes — valid JWT Bearer token
- **Request body:** same shape as POST
- **Success:** `200 OK` — returns updated Genre object
- **Errors:** `400`, `401`, `404`, `409`

#### `DELETE /api/genres/{id}`
- **Auth required:** Yes — valid JWT Bearer token
- **Success:** `204 No Content` — `genreId` set to `null` on all linked songs and albums
- **Errors:** `401`, `404`

---

### Album Endpoints

#### `POST /api/albums`
- **Auth required:** Yes — valid JWT Bearer token
- **Request body:**

| Field | Type | Required | Validation |
|---|---|---|---|
| `title` | String | Yes | Non-blank; max 200 chars |
| `artistId` | Long | Yes | Must reference an existing Artist |
| `releaseYear` | Integer | Yes | Min 1000; max = current calendar year |
| `genreId` | Long | Yes | Must reference an existing Genre |

- **Success:** `201 Created` — returns created Album object
- **Errors:**

| HTTP Status | Error Code | Condition |
|---|---|---|
| 400 | `VALIDATION_ERROR` | Missing or invalid fields |
| 401 | `UNAUTHORIZED` | Missing or invalid JWT |
| 422 | `ARTIST_NOT_FOUND` | `artistId` does not reference an existing artist |
| 422 | `GENRE_NOT_FOUND` | `genreId` does not reference an existing genre |

#### `GET /api/albums`
- **Auth required:** No
- **Success:** `200 OK` — returns array of Album objects (no pagination)

#### `GET /api/albums/{id}`
- **Auth required:** No
- **Success:** `200 OK` — returns Album object
- **Errors:** `404 NOT_FOUND`

#### `PUT /api/albums/{id}`
- **Auth required:** Yes — valid JWT Bearer token
- **Request body:** same shape as POST (no `id` field): `title` (required), `artistId` (required), `releaseYear` (required), `genreId` (required)
- **Success:** `200 OK` — returns updated Album object
- **Errors:**

| HTTP Status | Error Code | Condition |
|---|---|---|
| 400 | `VALIDATION_ERROR` | Missing or invalid fields |
| 401 | `UNAUTHORIZED` | Missing or invalid JWT |
| 404 | `NOT_FOUND` | Album with the given id does not exist |
| 422 | `ARTIST_NOT_FOUND` | `artistId` does not reference an existing artist |
| 422 | `GENRE_NOT_FOUND` | `genreId` does not reference an existing genre |

#### `DELETE /api/albums/{id}`
- **Auth required:** Yes — valid JWT Bearer token
- **Success:** `204 No Content` — `albumId` set to `null` on all linked songs
- **Errors:** `401`, `404`

---

### Song Endpoints

#### `POST /api/songs`
- **Auth required:** Yes — valid JWT Bearer token
- **Request body:**

| Field | Type | Required | Validation |
|---|---|---|---|
| `title` | String | Yes | Non-blank; max 200 chars |
| `artistId` | Long | Yes | Must reference an existing Artist |
| `albumId` | Long | No | If provided, must reference an existing Album; send `null` to explicitly set no album |
| `releaseYear` | Integer | Yes | Min 1000; max = current calendar year |
| `genreId` | Long | Yes | Must reference an existing Genre |

- **Success:** `201 Created` — returns created Song object
- **Errors:**

| HTTP Status | Error Code | Condition |
|---|---|---|
| 400 | `VALIDATION_ERROR` | Missing or invalid fields |
| 401 | `UNAUTHORIZED` | Missing or invalid JWT |
| 422 | `ARTIST_NOT_FOUND` | `artistId` does not reference an existing artist |
| 422 | `GENRE_NOT_FOUND` | `genreId` does not reference an existing genre |
| 422 | `ALBUM_NOT_FOUND` | `albumId` provided but does not reference an existing album |

#### `GET /api/songs`
- **Auth required:** No
- **Success:** `200 OK` — returns array of Song objects (no pagination)

#### `GET /api/songs/{id}`
- **Auth required:** No
- **Success:** `200 OK` — returns Song object
- **Errors:** `404 NOT_FOUND`

#### `PUT /api/songs/{id}`
- **Auth required:** Yes — valid JWT Bearer token
- **Request body:** same shape as POST (no `id` field): `title` (required), `artistId` (required), `albumId` (optional — send `null` to clear), `releaseYear` (required), `genreId` (required)
- **Success:** `200 OK` — returns updated Song object
- **Errors:**

| HTTP Status | Error Code | Condition |
|---|---|---|
| 400 | `VALIDATION_ERROR` | Missing or invalid fields (including `releaseYear` out of range) |
| 401 | `UNAUTHORIZED` | Missing or invalid JWT |
| 404 | `NOT_FOUND` | Song with the given id does not exist |
| 422 | `ARTIST_NOT_FOUND` | `artistId` does not reference an existing artist |
| 422 | `GENRE_NOT_FOUND` | `genreId` does not reference an existing genre |
| 422 | `ALBUM_NOT_FOUND` | `albumId` provided (non-null) but does not reference an existing album |

#### `DELETE /api/songs/{id}`
- **Auth required:** Yes — valid JWT Bearer token
- **Success:** `204 No Content`
- **Errors:** `401`, `404`

---

### Response Body Shapes

#### Artist
```
{
  "id": Long,
  "name": String,
  "country": String,
  "birthYear": Integer
}
```

#### Genre
```
{
  "id": Long,
  "name": String,
  "decade": String   (e.g., "1970s")
}
```

#### Album
```
{
  "id": Long,
  "title": String,
  "artistId": Long | null,
  "releaseYear": Integer,
  "genreId": Long | null
}
```

#### Song
```
{
  "id": Long,
  "title": String,
  "artistId": Long | null,
  "albumId": Long | null,
  "releaseYear": Integer,
  "genreId": Long | null
}
```

---

## UI / Frontend Behaviour

### Application Shell — AppComponent Restructuring

`AppComponent` is refactored to become the application shell. It contains:
- A top **navigation bar** with links to all routes: `/login`, `/health`, `/artists`, `/genres`, `/albums`, `/songs`.
- A `<router-outlet>` where all routed components are rendered.

`LoginComponent` is moved to route `/login`. `HealthComponent` is moved to route `/health`. Both become standalone routed components and are **no longer embedded directly** in the `AppComponent` template.

### Route Table

| Route | Component |
|---|---|
| `/login` | `LoginComponent` (existing, converted to route) |
| `/health` | `HealthComponent` (existing, converted to route) |
| `/artists` | `ArtistListComponent` (new) |
| `/genres` | `GenreListComponent` (new) |
| `/albums` | `AlbumListComponent` (new) |
| `/songs` | `SongListComponent` (new) |

Default redirect on unknown routes: `/artists`. Default redirect for unauthenticated access to write actions: show read-only list (no redirect to `/login`).

### Modal/Dialog Mechanism

All create/edit forms use **Angular CDK Dialog** (`@angular/cdk/dialog`). This requires adding `@angular/cdk` as a new dependency. A single reusable dialog component is created per entity (e.g., `ArtistFormDialogComponent`). The dialog is closed via `DialogRef` and signals success back to the list component to trigger a list refresh.

### JWT Attachment Strategy

A centralized **`AuthInterceptor`** (`auth.interceptor.ts`) is registered via `withInterceptors([authInterceptor])` in `app.config.ts`. The interceptor reads the token from `AuthService` (memory-only) and attaches `Authorization: Bearer <token>` to all outgoing requests with method `POST`, `PUT`, or `DELETE`. `GET` requests are not modified (no token attached).

### Auth Gate Criterion

A user is considered authenticated when `AuthService.getToken() !== null`. No client-side JWT expiration parsing is performed. If a write request returns `401`, the UI shows the error message `"Session expired, please log in again"` and clears the stored token.

### Token Storage

Token is stored **in memory only** (in `AuthService`). No `localStorage`, `sessionStorage`, or cookies are used.

### Common UI Patterns (all four entities)

- **List view**: displays all records in a table. Each row shows key fields and includes **Edit** and **Delete** action buttons rendered only when `token !== null`.
- **"Add" button**: rendered only when `token !== null`.
- **Create/Edit form**: a single Angular CDK Dialog reused for both create and edit. "Add" opens the dialog with an empty form; "Edit" opens it pre-populated. On successful save the dialog closes and the list refreshes.
- **Delete confirmation**: before sending `DELETE`, the UI shows a confirmation prompt. Only on confirmation is the request sent. Mechanism (browser `window.confirm()` or lightweight inline confirmation) is TBD by Frontend Expert.
- **Loading state**: a loading indicator is shown while any HTTP request is in progress.
- **Empty state**: a message (e.g., `"No genres found."`) is shown when the list has no records.
- **Error state**: a visible error message is shown when an API call returns a non-2xx response.

### albumId "None" Payload

When the user selects "None" for the optional `albumId` in the Song form, the request body sends `"albumId": null` (the field is **present** with a null value, not omitted).

### TypeScript Interface Distinction

Frontend Expert must define two separate TypeScript interfaces per entity:
- **Request DTO** (used for form submission): FK fields are required `number`.
- **Response DTO** (used to display list data): FK fields are `number | null` to handle cascade-nullified references.

### Artist Form Fields

| Field | Type | Validation |
|---|---|---|
| `name` | Text input | Required; max 200 chars |
| `country` | Text input | Required; max 100 chars |
| `birthYear` | Number input | Required; integer; min 1000; max = current year |

### Genre Form Fields

| Field | Type | Validation |
|---|---|---|
| `name` | Text input | Required; max 100 chars |
| `decade` | Text input | Required; must match `^\d{4}s$`; extracted year ≤ current year; extracted year must be a multiple of 10; placeholder: `"e.g. 1970s"` |

### Album Form Fields

| Field | Type | Validation |
|---|---|---|
| `title` | Text input | Required; max 200 chars |
| `artistId` | Dropdown (loaded from `GET /api/artists` when dialog opens) | Required |
| `releaseYear` | Number input | Required; integer; min 1000; max = current year |
| `genreId` | Dropdown (loaded from `GET /api/genres` when dialog opens) | Required |

### Song Form Fields

| Field | Type | Validation |
|---|---|---|
| `title` | Text input | Required; max 200 chars |
| `artistId` | Dropdown (loaded from `GET /api/artists` when dialog opens) | Required |
| `albumId` | Dropdown (loaded from `GET /api/albums` when dialog opens) | Optional; includes a `"— None —"` option that sends `null` |
| `releaseYear` | Number input | Required; integer; min 1000; max = current year |
| `genreId` | Dropdown (loaded from `GET /api/genres` when dialog opens) | Required |

### Dropdown Loading Strategy

All dropdowns are loaded via HTTP when the dialog opens (eager load on open). If the HTTP call for dropdown data fails, the dialog shows an error state and the submit button is disabled.

---

## Business Rules

- **BR-01** — A Song's `releaseYear` must not be in the future (≤ current calendar year). Minimum value: 1000.
- **BR-02** — An Album's `releaseYear` must not be in the future (≤ current calendar year). Minimum value: 1000.
- **BR-03** — No constraint is enforced between a Song's `releaseYear` and its parent Album's `releaseYear`.
- **BR-04** — A Genre's `decade` field must represent a real decade. The year extracted from the string (e.g., `1970` from `"1970s"`) must be ≥ 1000, ≤ current calendar year, **and a multiple of 10** (e.g., `"2023s"` is invalid even if 2023 ≤ current year because 2023 is not a multiple of 10).
- **BR-05** — Artist is a first-class entity. Songs and Albums reference an Artist via `artistId` (Long FK).
- **BR-06** — On Genre deletion: `genreId` is set to `null` on all Songs and Albums that referenced the deleted genre. The genre record is then deleted. No error is raised due to existing references.
- **BR-07** — On Album deletion: `albumId` is set to `null` on all Songs that referenced the deleted album. The album record is then deleted.
- **BR-08** — On Artist deletion: `artistId` is set to `null` on all Songs and Albums that referenced the deleted artist. The artist record is then deleted.
- **BR-09** — Genre names must be unique (case-insensitive). Attempting to create or update a genre to a name that already exists returns `409 GENRE_ALREADY_EXISTS`.
- **BR-10** — Artist `birthYear` must not be in the future (≤ current calendar year). Minimum value: 1000.
- **BR-11** — Artist names must be unique (case-insensitive). Attempting to create or update an artist to a name that already exists returns `409 ARTIST_ALREADY_EXISTS`.
- **BR-12** — `Album.title` and `Song.title` have no uniqueness constraint. Duplicate titles are permitted.
- **BR-13** — No cross-entity consistency constraint is enforced between `Song.artistId` and `Album.artistId`. A song may belong to an album by a different artist (compilation albums explicitly supported).
- **BR-14** — Cascade delete threat model: this is an internal API with a single trusted authenticated actor per environment. Mass cascade deletes are not considered a security threat requiring role-based restriction for this scope. This risk is explicitly accepted and documented.
- **BR-15** — PUT request bodies must not include the `id` field. The path parameter `{id}` is always the authoritative identifier. Any `id` present in the body is silently ignored.
- **BR-16** — Cascade delete behaviour (BR-06, BR-07, BR-08) is implemented at the **service layer**: the service performs an explicit bulk UPDATE (set FK to null) followed by the DELETE of the parent record, all within a single transaction. DB-level `ON DELETE SET NULL` constraints must NOT be used.

---

## Edge Cases & Error Scenarios

- `POST /api/songs` with `albumId` pointing to a non-existent album → `422`, `ALBUM_NOT_FOUND`.
- `POST /api/songs` with `genreId` pointing to a non-existent genre → `422`, `GENRE_NOT_FOUND`.
- `POST /api/songs` with `artistId` pointing to a non-existent artist → `422`, `ARTIST_NOT_FOUND`.
- `POST /api/albums` with `artistId` pointing to a non-existent artist → `422`, `ARTIST_NOT_FOUND`.
- `POST /api/albums` with `genreId` pointing to a non-existent genre → `422`, `GENRE_NOT_FOUND`.
- `DELETE /api/genres/{id}` when genre is referenced → sets `genreId` to `null` on all references, then deletes; returns `204`.
- `DELETE /api/albums/{id}` when album has songs → sets `albumId` to `null` on all songs, then deletes; returns `204`.
- `DELETE /api/artists/{id}` when artist is referenced → sets `artistId` to `null` on all references, then deletes; returns `204`.
- `DELETE /api/genres/{id}` with non-existent id → `404`, `NOT_FOUND`.
- `DELETE /api/albums/{id}` with non-existent id → `404`, `NOT_FOUND`.
- `DELETE /api/songs/{id}` with non-existent id → `404`, `NOT_FOUND`.
- `PUT /api/artists/{id}` with non-existent id → `404`, `NOT_FOUND`.
- `PUT /api/genres/{id}` with non-existent id → `404`, `NOT_FOUND`.
- `PUT /api/albums/{id}` with non-existent id → `404`, `NOT_FOUND`.
- `PUT /api/songs/{id}` with non-existent id → `404`, `NOT_FOUND`.
- `GET /{entity}/{id}` with a non-numeric id (any entity) → `400`, `VALIDATION_ERROR`.
- `POST /api/genres` with `decade` value `"198"` or `"1980"` (missing `s`) → `400`, `VALIDATION_ERROR`.
- `POST /api/genres` with a future decade (e.g., `"2080s"`) → `400`, `VALIDATION_ERROR`.
- `POST /api/genres` with `decade` value `"2023s"` (year not a multiple of 10) → `400`, `VALIDATION_ERROR`.
- `PUT /api/genres/{id}` with a future or invalid decade → `400`, `VALIDATION_ERROR` (same rules as POST).
- `PUT /api/albums/{id}` with `releaseYear: 2099` (future year) → `400`, `VALIDATION_ERROR`.
- `PUT /api/songs/{id}` with `releaseYear: 2099` (future year) → `400`, `VALIDATION_ERROR`.
- `PUT /api/artists/{id}` with `birthYear: 2099` (future year) → `400`, `VALIDATION_ERROR`.
- `PUT /api/songs/{id}` with `albumId` pointing to a non-existent album → `422`, `ALBUM_NOT_FOUND`.
- `POST /api/songs` with `"albumId": null` (field present, value null) → `201 Created`, response body contains `"albumId": null`.
- `POST /api/songs` with `releaseYear: 2099` (future year) → `400`, `VALIDATION_ERROR`.
- `POST /api/albums` with `releaseYear: 2099` (future year) → `400`, `VALIDATION_ERROR`.
- `POST /api/artists` with `birthYear: 2099` (future year) → `400`, `VALIDATION_ERROR`.
- `POST /api/artists` with `birthYear: 500` (< 1000) → `400`, `VALIDATION_ERROR`.
- `GET /api/songs/{id}` after the song's `artistId` was nullified by Artist deletion → response contains `"artistId": null`.
- `GET /api/songs/{id}` after the song's `albumId` was nullified by Album deletion → response contains `"albumId": null`.
- `GET /api/albums/{id}` after the album's `genreId` was nullified by Genre deletion → response contains `"genreId": null`.
- `POST /api/artists` with a duplicate name (case-insensitive) → `409`, `ARTIST_ALREADY_EXISTS`.
- `PUT /api/artists/{id}` updating name to one that conflicts with another artist → `409`, `ARTIST_ALREADY_EXISTS`.
- `PUT /api/genres/{id}` updating name to one that conflicts with another genre → `409`, `GENRE_ALREADY_EXISTS`.
- `GET /api/{entity}` when no records exist → `200 OK` with empty array `[]` (never `204 No Content`).
- Multiple validation errors on the same request (e.g., both `title` and `releaseYear` are invalid) → `400` with the **first** validation error only (DTO field declaration order). Test cases for validation errors should send one invalid field at a time.

---

## Security Requirements

- **Authentication required:** No for `GET` operations; Yes (JWT Bearer) for `POST`, `PUT`, `DELETE`.
- **Authorization rules:** Any valid JWT grants full write access. No role-based restrictions. Threat model: single trusted internal actor per environment (see BR-14).
- **Token validation:** Same JWT validation mechanism as defined in the `initial-integration-test` spec (HS256 algorithm; secret min 32 chars; `alg: none` rejected). JWT tokens **must include an `exp` claim**; the backend must reject expired tokens with `401 UNAUTHORIZED`.
- **Input validation:** All string fields enforce `@NotBlank` and `@Size` constraints. Numeric year fields (`birthYear`, `releaseYear`) enforce `@Min(1000)` and a custom `@ValidYearNotFuture` annotation whose `ConstraintValidator<ValidYearNotFuture, Integer>` evaluates `Year.now().getValue()` at runtime (standard `@Max` requires a compile-time constant and cannot be used). The `decade` field requires a separate custom `@ValidDecade` annotation whose validator enforces: regex `^\d{4}s$` + extracted year ≥ 1000 + extracted year ≤ current year + extracted year is a multiple of 10. Backend Expert is responsible for both custom validators.
- **SQL injection:** Prevented by JPA/Hibernate parameterised queries only. No native queries with string concatenation permitted.
- **Sensitive data:** No PII. No encryption at rest required for this scope.
- **PUT body ID field:** The `id` field must not be accepted and acted upon from PUT request bodies. If present, it is ignored (see BR-15). Backend Expert must ensure no unintended mass-assignment via entity binding.
- **H2 console:** `spring.h2.console.enabled=true` is permitted **only** for the `local` profile. It must be explicitly set to `false` in all other profiles (prod and any CI/test profiles). Backend Expert is responsible for this configuration.
- **JWT interceptor (frontend):** The Angular `AuthInterceptor` only attaches the `Authorization: Bearer <token>` header to `POST`, `PUT`, and `DELETE` requests. `GET` requests are never modified. If the token is `null` when the interceptor runs for a write request, the `Authorization` header is **omitted** (the request proceeds unauthenticated); the backend returns `401`; the `401` error handler in the component clears the stored token and displays `"Session expired, please log in again"`.
- **CORS:** Applies to all `/api/**` routes. Explicit configuration:
  - `Access-Control-Allow-Origin`: bound via Spring property placeholder `${cors.allowed-origin:http://localhost:4200}`. For `local` profile, the default `http://localhost:4200` applies. For `prod` profile, the environment variable `CORS_ALLOWED_ORIGIN` must be set (e.g., via K8s ConfigMap key `CORS_ALLOWED_ORIGIN=https://musiclibrary.internal`). Backend Expert must use the placeholder in `SecurityConfig`; DevOps Expert injects the variable.
  - `Access-Control-Allow-Methods`: `GET, POST, PUT, DELETE, OPTIONS`
  - `Access-Control-Allow-Headers`: `Authorization, Content-Type`
  - `Access-Control-Max-Age`: `3600`
  - `Access-Control-Allow-Credentials`: `false`

---

## Non-Functional Requirements

- **Performance SLA:** None defined. This is a low-traffic development/bench project.
- **Data volume:** Small — no significant load expected. No specific optimisation required.
- **Availability:** No SLA. Local development and on-premise Kubernetes deployment only.

---

## Dependencies

### Backend
- JWT authentication infrastructure already implemented (`SecurityConfig`, `JwtProperties`, `AuthController`).
- Database: JPA/Hibernate with **H2** for `local` profile; **PostgreSQL** for `prod` profile.
- **Flyway** (new dependency): schema migrations run on application startup for both profiles.
  - `spring.jpa.hibernate.ddl-auto` must be set to `none` (local, Flyway manages schema) and `validate` (prod).
  - H2 must be configured with `MODE=PostgreSQL` and `DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE` to prevent in-memory DB from closing between pool cycles. Full JDBC URL for local: `jdbc:h2:mem:musicdb;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE`.
  - Single set of Flyway migration scripts (`db/migration/`) compatible with both dialects. Use `BIGINT GENERATED ALWAYS AS IDENTITY` (SQL standard) for primary keys. No `SERIAL`, no `AUTO_INCREMENT`.
- CORS: `SecurityConfig` must use `${cors.allowed-origin:http://localhost:4200}` placeholder. `application-local.properties` does not need to define this property (default applies). `application-prod.properties` or K8s ConfigMap must set `CORS_ALLOWED_ORIGIN` env var.
- **Two custom Bean Validation annotations required** (Backend Expert implements both):
  - `@ValidYearNotFuture` — for `birthYear` and `releaseYear` fields: validates `Integer` is ≥ 1000 and ≤ `Year.now().getValue()`.
  - `@ValidDecade` — for `decade` field: validates `String` matches `^\d{4}s$`, extracted year ≥ 1000, ≤ current year, and is a multiple of 10.

### Frontend
- Angular routing and HTTP client infrastructure already in place from `initial-integration-test` feature.
- **`@angular/cdk@18.2.x`** (new dependency, exact version matching Angular major+minor): required for Angular CDK Dialog. Version must be pinned without `^` or `~` in `package.json`.
- `AuthInterceptor` (`auth.interceptor.ts`) must be implemented and registered in `app.config.ts` via `withInterceptors([authInterceptor])`. Null-token behaviour: omit header, let request proceed (see Security Requirements).
- Route `/` (empty path) must redirect to `/artists` (separate `redirectTo` rule in addition to the wildcard `path: '**'` redirect).

### Infrastructure / DevOps
- **Dockerfile**: TBD by DevOps Expert (backend + frontend containers). Out of scope for this spec iteration.
- **PostgreSQL deployment**: in-cluster StatefulSet + PVC. Kubernetes manifests TBD by DevOps Expert.
- **Spring profile for Kubernetes**: `prod` (`SPRING_PROFILES_ACTIVE=prod`).
- **Flyway migrations**: run on application startup. Rollback strategy TBD by DevOps Expert.
- **K8s Secret**: must contain `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`. Naming convention TBD by DevOps Expert.
- **K8s health probe**: `GET /api/health` currently requires JWT and cannot be used as a K8s liveness/readiness probe. Backend Expert must expose a public endpoint or open the existing one for the `prod` profile. TBD by Backend Expert and DevOps Expert.
- **Ingress**: exposure strategy (NodePort / LoadBalancer / Ingress) TBD by DevOps Expert.
- **Angular build**: `environment.ts` backend URL must be injectable at Docker build time. Mechanism TBD by DevOps Expert.

---

## Out of Scope

- Streaming or playback of audio files.
- User playlists.
- Image/cover art upload.
- Advanced search or full-text search.
- Pagination on list endpoints.
- Filtering or sorting on list endpoints.
- Multiple artists per song or album (one artist per record).
- Role-based access control.
- Audit logging of DELETE operations.
- Client-side JWT expiration validation.

---

## Open Questions

> ✅ All Round 3 findings resolved. **Spec APPROVED — Backend Expert ✅ · Frontend Expert ✅ · DevOps Expert ✅ · QA Expert ✅ · Security Expert ✅**
> Approved: 2026-06-17
