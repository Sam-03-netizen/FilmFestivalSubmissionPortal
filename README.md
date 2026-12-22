# Film Festival Submission Portal

A Spring Boot REST API for the Film Festival Submission Portal Lab 02 assignment. It provides filmmaker profiles and film listings with DTO-based endpoints, JPA persistence, validation, and tag searches.

## Technologies

- Java 24 runtime; Java 17 compilation target
- Spring Boot 4.1.2, Spring MVC, Spring Data JPA, Hibernate, and Bean Validation
- PostgreSQL 17 for local application runs
- H2 in-memory database for automated tests
- Maven Wrapper 3.10.0

## Project structure

```text
src/main/java/edu/sst/filmfestivalsubmissionportal/
├── controller/  REST endpoints
├── dto/         Validated request and response objects
├── entity/      JPA entities
├── repository/  Spring Data repositories and tag queries
└── service/     Transactions, validation rules, and DTO mapping
src/test/java/   Context, repository, and MockMvc integration tests
src/test/resources/application-test.properties  Isolated H2 settings
```

## Database and local setup

Create the `filmfestival` database in PostgreSQL if it does not already exist. The configured connection uses `localhost:5432`, database `filmfestival`, and username `postgres`. Hibernate uses `ddl-auto=update` to maintain the mapped tables. No database password is stored in this project.

Open this folder in VS Code, then use PowerShell:

```powershell
cd D:\SpringBoot\FilmFestivalSubmissionPortal
$env:DB_PASSWORD = Read-Host "Enter your PostgreSQL password"
.\mvnw.cmd spring-boot:run
```

The server listens on port 8080. Stop it with Ctrl+C, then clear the variable:

```powershell
Remove-Item Env:DB_PASSWORD
```

## Build and test

```powershell
.\mvnw.cmd clean test
```

The `test` profile connects to in-memory H2 and does not change PostgreSQL data. Last automated Java result: **12 tests passed, 0 failures, 0 errors** (4 MockMvc integration tests, 7 repository tests, and 1 context test; run 2026-12-22). Manual Postman result reported for this project: **37 assertions passed**.

## API endpoints

All endpoints return JSON. Create returns 201. Successful reads and updates return 200. Invalid input returns 400, missing records or owners return 404, and a conflicting email returns 409. Lists and searches with no results return `[]`.

| Method | Path | Java method |
|---|---|---|
| POST | `/api/profiles` | `create` |
| GET | `/api/profiles` | `findAll` |
| GET | `/api/profiles/{id}` | `findById` |
| PUT | `/api/profiles/{id}` | `replace` |
| PATCH | `/api/profiles/{id}` | `patch` |
| GET | `/api/profiles/search?tag=documentary` | `searchByTag` |
| POST | `/api/listings` | `create` |
| GET | `/api/listings` | `findAll` |
| GET | `/api/listings/{id}` | `findById` |
| PUT | `/api/listings/{id}` | `replace` |
| PATCH | `/api/listings/{id}` | `patch` |
| GET | `/api/listings/search?tag=short-film` | `searchByTag` |
| GET | `/api/listings/by-owner/{ownerId}` | `findByOwnerId` |

### Example JSON

Create a filmmaker profile:

```json
{
  "name": "Mira Sen",
  "email": "mira@example.test",
  "bio": "Independent documentary filmmaker",
  "tags": ["documentary"]
}
```

Create a film using the profile ID returned above:

```json
{
  "title": "Night Market",
  "synopsis": "Short documentary about an evening market",
  "tags": ["short-film"],
  "ownerId": 1
}
```

Profile responses include `id`, `name`, `email`, `bio`, and `tags`. Film responses include `id`, `title`, `synopsis`, `tags`, and `ownerId`. The controllers do not return entities directly.

## Data model and validation

A filmmaker profile can own multiple film entries. Every film entry has one required owner, stored through the `owner_id` foreign key. Tags use separate JPA element-collection tables. Filmmaker emails are trimmed and lowercased before saving and have a database uniqueness constraint, so case-only duplicates conflict.

Names and titles must not be blank. Emails must use a valid email format. Request tags must be present for create/PUT and cannot contain blank values. The owner ID must be positive and refer to an existing profile. Bio and synopsis are optional (maximum 2000 and 4000 characters). The API uses `ResponseStatusException`; there is no global exception handler.

PUT replaces all editable fields and requires the complete request body. PATCH changes only supplied properties and preserves omitted properties. Explicit `null` is rejected for `name`, `email`, `title`, and `ownerId`. For optional `bio`, `synopsis`, and `tags`, explicit `null` clears the text or sets tags to an empty list. Updating a profile with its current email is allowed.

Tag searches match a complete tag, ignore letter case, and return distinct results. Owner lookup verifies the filmmaker exists before returning the owner's film list.

## Postman

Import `FilmFestivalSubmissionPortal.postman_collection.json` into Postman. Start the application first, then run the collection in order with the Collection Runner. The first request creates a fresh unique email for that run and captures `profileId`; successful film creation captures `filmId`. The next request reuses the same email to check the duplicate-email 409 response. The collection includes all 13 routes plus validation, missing-record, unknown-owner, duplicate-email, and empty-search checks. Its `baseUrl` collection variable defaults to `http://localhost:8080`.

## Submission checklist

The Lab 02 implementation and local test evidence are included here. Before submission, run the test command above and manually run the Postman collection against your local application. The assignment's final project brief also asks for later workflow/security features, Docker/CI, GitHub repository access, and final submission details; those are outside this Lab 02 implementation and have not been claimed as complete.


