# DevConnect API (Lab 01 - Group A)

Completed **Developer** and **Project** modules with DTO boundaries, service-layer entity mapping, and Spring Data JPA queries (derived methods + custom JPQL).

## Local Setup & Database Configuration

1. Ensure PostgreSQL is running locally and create the database:
   ```sql
   CREATE DATABASE "DevConnect";
   ```
2. Set database credentials via environment variables (no passwords are committed in `application.properties`):
   ```powershell
   $env:DB_URL="jdbc:postgresql://localhost:5432/DevConnect"
   $env:DB_USERNAME="postgres"
   $env:DB_PASSWORD="your_postgres_password"
   ```
3. Run the application:
   ```powershell
   ./mvnw.cmd spring-boot:run
   ```

## Endpoints

### Developer Module (`/api/v1/developers`)
| Method | Path | Description | Status Codes |
|---|---|---|---|
| `POST` | `/api/v1/developers` | Create a developer | `201 Created`, `400 Bad Request`, `409 Conflict` |
| `GET` | `/api/v1/developers` | List all developers | `200 OK` |
| `GET` | `/api/v1/developers/{id}` | Retrieve developer by ID | `200 OK`, `404 Not Found` |
| `PUT` | `/api/v1/developers/{id}` | Full update of developer | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/v1/developers/{id}` | Partial update of developer | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `GET` | `/api/v1/developers/search?skill=...` | Search developers by skill (case-insensitive) | `200 OK` |

### Project Module (`/api/v1/projects`)
| Method | Path | Description | Status Codes |
|---|---|---|---|
| `POST` | `/api/v1/projects` | Create a project | `201 Created`, `400 Bad Request`, `404 Not Found` (missing owner), `409 Conflict` |
| `GET` | `/api/v1/projects` | List all projects | `200 OK` |
| `GET` | `/api/v1/projects/{id}` | Retrieve project by ID | `200 OK`, `404 Not Found` |
| `PUT` | `/api/v1/projects/{id}` | Full update of project | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/v1/projects/{id}` | Partial update of project | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `GET` | `/api/v1/projects/search?skill=...` | Search projects by tech-stack skill | `200 OK` |
| `GET` | `/api/v1/projects/developers/{id}` | List projects owned by or enrolled by developer ID | `200 OK`, `404 Not Found` (unknown developer) |

## DTO Contracts & Update Semantics

- **Server-controlled fields**: `id`, `createdAt`, `updatedAt`, `activeProjectCount`, and `memberCount` are excluded from request DTOs and managed on the server.
- **Developer Request DTOs** (`CreateDeveloperRequestDTO`, `UpdateDeveloperRequestDTO`, `PatchDeveloperRequestDTO`): `name`, `email`, `phoneNumber`, `bio`, `githubUrl`, `linkedInUrl`, `yearsOfExperience`, `skills` (`List<String>`).
- **Developer Response DTO** (`DeveloperResponseDTO`): `id`, `name`, `email`, `bio`, `yearsOfExperience`, `githubUrl`, `linkedinUrl`, `skills`, `activeProjectCount`, `createdAt`, `updatedAt`.
- **Project Request DTOs** (`CreateProjectRequestDTO`, `UpdateProjectRequestDTO`, `PatchProjectRequestDTO`): `projectTitle`, `description`, `ownerId` (`Long`), `githubUrl`, `techStack` (`List<String>`).
- **Project Response DTO** (`ProjectResponseDTO`): `id`, `projectTitle`, `description`, `githubUrl`, `techStack`, `owner` (`DeveloperSummaryDTO` with `id`, `name`, `email`), `memberCount`, `createdAt`.
- **PUT vs PATCH**:
  - `PUT` replaces all client-editable fields on the existing entity while preserving `id` and `createdAt`.
  - `PATCH` updates only non-null fields. Omitted or explicit `null` fields leave the existing entity values unchanged.

## Verification Checklist
- Import `DevConnect.postman_collection.json` into Postman to test:
  - Create & retrieve Developer and Project
  - List all records
  - `PUT` full update and `PATCH` partial update (verifying untouched fields remain unchanged)
  - Skill-based search with matching and non-matching skills
  - Projects by developer ID
  - Unknown ID (`404`) and duplicate email/phone or duplicate `(projectTitle, ownerId)` (`409`)
  - Persistence across application restart
- **Build check**: `./mvnw.cmd test-compile` passed (27 source files compiled). Runtime Postman checks against your local PostgreSQL instance should be run after setting `DB_PASSWORD`.
