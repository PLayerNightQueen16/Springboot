# DevConnect API — Spring Boot Lab 01 (Group C)

Backend REST API for **DevConnect** built with Spring Boot `4.1.2`, Spring Data JPA, Hibernate, and PostgreSQL (`17.12`).

- **Group**: Group C
- **Starter Repository (`upstream`)**: `https://github.com/ayushsharmasst/DevConnectGroupC.git`
- **Submission Repository (`origin`)**: `https://github.com/PLayerNightQueen16/Springboot.git`
- **Postman Collection**: [`DevConnect_Lab01.postman_collection.json`](./DevConnect_Lab01.postman_collection.json)

---

## 1. Local Setup & Database Configuration

1. **Prerequisites**: Java 17+ (tested on Java 25), PostgreSQL 17 running on `localhost:5432`.
2. **Initialize PostgreSQL database & role**:
   ```sql
   CREATE ROLE devconnect WITH LOGIN PASSWORD '<your_password>';
   CREATE DATABASE devconnect OWNER devconnect;
   ```
3. **Configure credentials (never committed to Git)**:
   - Option A: Copy `src/main/resources/application-local.properties.example` to `src/main/resources/application-local.properties` (gitignored) and set `spring.datasource.username` and `spring.datasource.password`.
   - Option B: Set environment variables `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`.
4. **Build & Run**:
   ```bash
   ./mvnw test
   ./mvnw clean package
   java -jar target/DevConnect-0.0.1-SNAPSHOT.jar
   ```

---

## 2. API Endpoints Overview

### Health / Status
| Method | Path | Description |
|---|---|---|
| `GET` | `/health` | Basic liveness message (`200 OK`) |
| `GET` | `/api/v1/status` | Service metadata JSON (`200 OK`) |

### Authentication Module (`/api/v1/auth`)
| Method | Path | Request DTO | Response DTO | Status Codes |
|---|---|---|---|---|
| `POST` | `/api/v1/auth/register` | `RegisterRequestDTO` | `AuthResponseDTO` | `201 Created`, `400 Bad Request`, `409 Conflict` |
| `POST` | `/api/v1/auth/login` | `LoginRequestDTO` | `AuthResponseDTO` | `200 OK`, `400 Bad Request`, `401 Unauthorized` |

### Developer Module (`/api/v1/developers`)
| Method | Path | Request DTO | Response DTO | Status Codes |
|---|---|---|---|---|
| `POST` | `/api/v1/developers` | `CreateDeveloperRequest` | `DeveloperResponse` | `201 Created`, `400 Bad Request`, `409 Conflict` |
| `GET` | `/api/v1/developers` | — | `PageResponseDTO<DeveloperResponse>` (`page`, `size`, `sort`, `order`) | `200 OK` |
| `GET` | `/api/v1/developers/{id}` | — | `DeveloperResponse` | `200 OK`, `404 Not Found` |
| `GET` | `/api/v1/developers/search?skill=...` | — | `PageResponseDTO<DeveloperResponse>` (`page`, `size`, `sort`, `order`) | `200 OK` |
| `PUT` | `/api/v1/developers/{id}` | `ReplaceDeveloperRequest` | `DeveloperResponse` | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/v1/developers/{id}` | `PatchDeveloperRequest` | `DeveloperResponse` | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |

### Project Module (`/api/v1/projects`)
| Method | Path | Request DTO | Response DTO | Status Codes |
|---|---|---|---|---|
| `POST` | `/api/v1/projects` | `CreateProjectRequest` | `ProjectResponse` | `201 Created`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `GET` | `/api/v1/projects` | — | `List<ProjectResponse>` | `200 OK` |
| `GET` | `/api/v1/projects/{projectId}` | — | `ProjectResponse` | `200 OK`, `404 Not Found` |
| `GET` | `/api/v1/projects/search?skill=...` | — | `List<ProjectResponse>` | `200 OK` |
| `GET` | `/api/v1/projects/developer/{developerId}` | — | `List<ProjectResponse>` | `200 OK`, `404 Not Found` |
| `PUT` | `/api/v1/projects/{projectId}` | `ReplaceProjectRequest` | `ProjectResponse` | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/v1/projects/{projectId}` | `PatchProjectRequest` | `ProjectResponse` | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `POST` | `/api/v1/projects/{projectId}/members` | `AddProjectMemberRequest` | `ProjectMemberResponse` | `201 Created`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |

---

## 3. Request & Response DTO Contracts

### Developer DTOs
- **`CreateDeveloperRequest` / `ReplaceDeveloperRequest`**:
  - `name` (`String`, required, 2–100 chars)
  - `email` (`String`, required, valid email, unique)
  - `phoneNumber` (`String`, required, format `+<CountryCode>-<Number>` e.g. `+91-9876543210`, unique)
  - `bio` (`String`, required, max 2000 chars)
  - `city` (`String`, optional, max 100 chars)
  - `yearsOfExperience` (`Double`, required, `0.0`–`60.0`)
  - `githubUrl` (`String`, optional, max 255 chars)
  - `linkedInUrl` (`String`, optional, max 255 chars)
  - `skills` (`List<SkillDto>`, optional; each item has `id` optional, `name`, `category`)
- **`PatchDeveloperRequest`**:
  - Same mutable fields, all optional.
  - **PATCH & Null Semantics**: Because standard DTO fields default to `null` when omitted in JSON, both **omitted fields** and **explicit `null` values** leave the corresponding persisted field unchanged. Providing a non-null `skills` array replaces the developer's skill associations.
- **`DeveloperResponse`**:
  - `id`, `name`, `email`, `phoneNumber`, `bio`, `city`, `skills` (`List<SkillDto>`), `githubUrl`, `linkedInUrl`, `yearsOfExperience`, `createdAt`, `updatedAt`.
- **`PageResponseDTO<T>`** & **`ErrorResponseDTO`**:
  - Paginated responses wrap `content`, `page`, `size`, `totalElements`, `first`, `last`.
  - Global error responses handled by `GlobalExceptionHandler` return `status`, `statusErrorMessage`, `message`, `path`, `timestamp`, and optional `errors` map (`400`, `403`, `404`, `409`, `500`).

### Project DTOs
- **`CreateProjectRequest` / `ReplaceProjectRequest`**:
  - `projectTitle` (`String`, required, unique per `projectOwnerId`)
  - `projectDescription` (`String`, required)
  - `projectOwnerId` (`Long`, required — resolved via `DeveloperRepository`)
  - `status` (`ProjectStatus` enum: `PLANNING`, `IN_PROGRESS`, `COMPLETED`, `ON_HOLD`, `ARCHIVED`; defaults to `PLANNING` on create, required on `PUT`)
  - `gitHubUrl` (`String`, optional)
  - `skills` (`List<String>`, optional)
  - `techStack` (`List<SkillDto>`, optional — resolved via `SkillRepository`)
  - `memberIds` (`List<Long>`, optional — resolved via `DeveloperRepository` and stored in `project_members`)
- **`PatchProjectRequest`**:
  - Same mutable fields, all optional.
  - **PATCH & Null Semantics**: Omitted or explicit `null` fields preserve the existing stored values; non-null fields update only the supplied attributes.
- **`AddProjectMemberRequest`**:
  - `developerId` (`Long`, required), `role` (`ProjectMemberRole` enum: `ADMIN`, `MENTOR`, `MEMBER`; defaults to `MEMBER`).
- **`ProjectResponse`**:
  - `projectId`, `projectTitle`, `projectDescription`, `projectOwner` (`DeveloperSummaryResponse`: `id`, `name`, `email`), `status`, `gitHubUrl`, `skills`, `techStack` (`List<SkillDto>`), `members` (`List<ProjectMemberResponse>`: `id`, `developerId`, `developerName`, `role`, `joinedAt`), `projectCreatedAt`.

---

## 4. Verification Checklist (API & Persistence)

Import [`DevConnect_Lab01.postman_collection.json`](./DevConnect_Lab01.postman_collection.json) in Postman or run through these checks:

1. **Developer CRUD & Validation**:
   - `POST /api/v1/developers` creates developer (`201`), duplicate email/phone returns `409 Conflict`.
   - `GET /api/v1/developers` lists all developers (`200`).
   - `GET /api/v1/developers/{id}` returns `200` for valid ID and `404` for unknown ID.
   - `PUT /api/v1/developers/{id}` replaces all mutable fields (`200`).
   - `PATCH /api/v1/developers/{id}` updates supplied fields while leaving omitted fields intact (`200`).
   - `GET /api/v1/developers/search?skill=postgresql` matches case-insensitively (`200`); unknown skill returns `[]` (`200`).
2. **Project CRUD, Members & Lookups**:
   - `POST /api/v1/projects` creates project with `projectOwnerId`, `techStack`, and `memberIds` (`201`); duplicate `(projectTitle, projectOwnerId)` returns `409`; unknown owner returns `404`.
   - `GET /api/v1/projects` and `GET /api/v1/projects/{projectId}` return `ProjectResponse` DTOs with bounded `DeveloperSummaryResponse` owner (`200`, or `404` on unknown ID).
   - `POST /api/v1/projects/{projectId}/members` adds a `ProjectMember` with role (`201`, duplicate returns `409`).
   - `GET /api/v1/projects/search?skill=spring boot` searches both `skills` and `techStack.name` case-insensitively (`200`).
   - `GET /api/v1/projects/developer/{developerId}` returns projects owned by or joined by the developer (`200`, or `404` if developer does not exist).
   - `PUT` and `PATCH` on `/api/v1/projects/{projectId}` verify full replacement vs partial update preservation.
3. **Database Persistence Across Restarts**:
   - Verified automated tests (`./mvnw test`: 4 tests passing) and clean package build (`./mvnw clean package`).
   - Verified via live `java -jar` execution: created Developer & Project via HTTP, stopped and restarted the application, and confirmed `GET` returned the persisted records from PostgreSQL.
