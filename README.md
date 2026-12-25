# Film Festival Submission Portal

A Spring Boot REST API for filmmaker profiles and film festival submissions. The Lab 03 implementation adds Jakarta Bean Validation, database-level pagination, and centralized JSON exception handling to the Lab 02 API.

## Technologies

- Java 17 compilation target
- Spring Boot 4.1.2, Spring MVC, Spring Data JPA, Hibernate, and Jakarta Bean Validation
- PostgreSQL for local application runs
- H2 in-memory database for automated tests
- Maven Wrapper

## Project structure

```text
src/main/java/edu/sst/filmfestivalsubmissionportal/
├── controller/   REST endpoints
├── dto/          Request/response DTOs, page response DTOs, ErrorResponse, PatchField
├── entity/       JPA entities and database mappings
├── exception/    Custom runtime exceptions and GlobalExceptionHandler
├── repository/   Spring Data JPA repositories and paged queries
└── service/      Transactions, page mapping, and request handling
src/test/java/    Repository, DTO validation, and API integration tests
src/test/resources/application-test.properties  H2 test settings
```

## Database and local setup

Create a PostgreSQL database named `filmfestival`. The default connection uses `localhost:5432`, database `filmfestival`, and user `postgres`. The password is read from the `DB_PASSWORD` environment variable; no password is stored in the project. Hibernate uses `ddl-auto=update` for the application database.

In PowerShell:

```powershell
cd D:\SpringBoot\FilmFestivalSubmissionPortal
$env:DB_PASSWORD = Read-Host "Enter your PostgreSQL password"
.\mvnw.cmd spring-boot:run
```

The server is configured on Spring Boot's default port, 8080. Stop it with Ctrl+C and clear the environment variable with:

```powershell
Remove-Item Env:DB_PASSWORD
```

## API endpoints

All endpoints use JSON. Create operations return 201. Successful reads, replacements, and patches return 200. Individual-resource operations return their existing single response DTO. Collection operations return page response DTOs.

### Filmmaker profiles

| Method | Path | Purpose | Response |
|---|---|---|---|
| POST | `/api/profiles` | Create a profile | `FilmmakerProfileResponse` |
| GET | `/api/profiles` | List profiles (paginated) | `FilmmakerProfilePageResponse` |
| GET | `/api/profiles/{id}` | Get one profile | `FilmmakerProfileResponse` |
| PUT | `/api/profiles/{id}` | Replace a profile | `FilmmakerProfileResponse` |
| PATCH | `/api/profiles/{id}` | Update supplied fields | `FilmmakerProfileResponse` |
| GET | `/api/profiles/search?tag=documentary` | Search profiles by tag (paginated) | `FilmmakerProfilePageResponse` |

### Film listings

| Method | Path | Purpose | Response |
|---|---|---|---|
| POST | `/api/listings` | Create a listing | `FilmEntryResponse` |
| GET | `/api/listings` | List submissions (paginated) | `FilmEntryPageResponse` |
| GET | `/api/listings/{id}` | Get one listing | `FilmEntryResponse` |
| PUT | `/api/listings/{id}` | Replace a listing | `FilmEntryResponse` |
| PATCH | `/api/listings/{id}` | Update supplied fields | `FilmEntryResponse` |
| GET | `/api/listings/search?tag=documentary` | Search listings by tag (paginated) | `FilmEntryPageResponse` |
| GET | `/api/listings/by-owner/{ownerId}` | List one owner's submissions (paginated) | `FilmEntryPageResponse` |

Profile create/replace example:

```json
{
  "name": "Mira Sen",
  "email": "mira@example.test",
  "bio": "Independent documentary filmmaker",
  "tags": ["documentary"]
}
```

Listing create/replace example (use an existing profile ID):

```json
{
  "title": "Night Market",
  "synopsis": "A short documentary about an evening market",
  "tags": ["documentary", "short-film"],
  "ownerId": 1
}
```

Individual profile responses contain `id`, `name`, `email`, `bio`, and `tags`. Individual listing responses contain `id`, `title`, `synopsis`, `tags`, and `ownerId`.

## Validation and PATCH behavior

- Profile `name` and listing `title` are required, nonblank, and 2–100 characters after trimming surrounding whitespace.
- Profile `email` is required, must use a valid email format, and is at most 254 characters after trimming. The request DTO trims surrounding whitespace; email is normalized to lowercase before persistence, and the database has a named unique constraint.
- Profile `bio` and listing `synopsis` are required, nonblank, and 5–1000 characters after trimming surrounding whitespace.
- `tags` is a required array with at most 10 elements. Each tag must be nonblank and 1–40 characters after trimming surrounding whitespace. An empty array is valid.
- Listing `ownerId` is required and positive for create and replace. It must identify an existing profile; an unknown owner returns 404.
- Resource IDs are expected to identify existing records; missing profiles and listings return 404.

PUT requires all editable properties. PATCH validates supplied properties and leaves omitted properties unchanged. An empty PATCH object is a valid no-op. Explicit null is rejected for required fields (`name`, `email`, `title`, and `ownerId`). An empty `tags` array clears tags. The existing service implementation allows explicit null for `bio` and `synopsis`, clearing those values.

## Pagination

Pagination applies to all five collection routes: `GET /api/profiles`, `GET /api/profiles/search`, `GET /api/listings`, `GET /api/listings/search`, and `GET /api/listings/by-owner/{ownerId}`.

Use query parameters `page` and `size`:

- `page` is zero-based, defaults to `0`, and must be at least 0.
- `size` defaults to `10` and must be between 1 and 100.
- Results are sorted by generated ID ascending. Tag filtering is applied in the database before pagination.
- An out-of-range page returns HTTP 200 with empty `content` and the actual matching totals.
- With no matching records, `content` is empty, `totalElements` and `totalPages` are 0, and `first` and `last` are true.

Example: `GET /api/listings/search?tag=documentary&page=0&size=2`

```json
{
  "content": [
    {
      "id": 1,
      "title": "Night Market",
      "synopsis": "A short documentary about an evening market",
      "tags": ["documentary"],
      "ownerId": 1
    }
  ],
  "page": 0,
  "size": 2,
  "totalElements": 1,
  "totalPages": 1,
  "first": true,
  "last": true
}
```

Every page response has exactly these properties: `content`, `page`, `size`, `totalElements`, `totalPages`, `first`, and `last`.

## Error responses

Errors use a JSON object with exactly four top-level properties: `status`, `message`, `path`, and `errors`. `errors` is an object and is `{}` when there are no field-specific details.

Example validation response (messages can vary by constraint/provider):

```json
{
  "status": 400,
  "message": "Request validation failed",
  "path": "/api/profiles",
  "errors": {
    "name": "must not be blank",
    "email": "must be a well-formed email address"
  }
}
```

- **400 Bad Request:** DTO/parameter validation, malformed or unreadable bodies, invalid parameter types, missing required parameters, or invalid service-level requests.
- **404 Not Found:** requested profile, listing, or owner does not exist.
- **409 Conflict:** profile email is already in use.
- **405 Method Not Allowed:** the route does not support the HTTP method.
- **415 Unsupported Media Type:** the request content type is unsupported.
- **500 Internal Server Error:** unexpected failures return the safe message `Internal server error`; internal exception details are logged server-side, not returned.

Framework-generated error messages may vary. The status and four-property response structure are the documented contract for errors handled by the application advice.

## Build and test

Run tests with:

```powershell
.\mvnw.cmd clean test
```

Tests use the `test` profile and an isolated in-memory H2 database. Verification on **December 25, 2026** completed with **26 Maven tests passed, 0 failures, and 0 errors**. The Postman collection completed with **161 assertions passed and 0 failed**.

## Postman

The existing collection filename is `FilmFestivalSubmissionPortal.postman_collection.json`. Import it into Postman and run requests with the Collection Runner against a running application. The collection currently uses the `baseUrl` collection variable, defaulting to `http://localhost:8080`, and creates a unique test email for the profile/duplicate-email sequence.

The Lab 03 collection contains 55 requests in five folders: Profiles (9), Listings (10), Pagination (22), Validation (9), and Errors (5). It covers the existing API operations, paginated collection responses, validation, and centralized error responses. Verification on **December 25, 2026** completed with 161 Postman assertions passed and 0 failed.
