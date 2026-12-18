# DevConnect

A REST API for connecting developers with projects. Developers publish a profile with their skills, projects list the tech stack they need, and both can be searched by skill.

Built with Spring Boot, Spring Data JPA, and PostgreSQL.

## Features

- Create, read, and update developer profiles and projects
- Case-insensitive search for developers and projects by skill
- List every project a developer owns or is a member of
- Skills shared between developers and projects, and created automatically on first use
- Duplicate detection for developer email and phone number, and for project titles under the same owner

## Tech stack

| Component | Technology |
|---|---|
| Language | Java 25 |
| Framework | Spring Boot 4.1 (Web MVC, Validation) |
| Persistence | Spring Data JPA, Hibernate |
| Database | PostgreSQL |
| Build | Maven (wrapper included) |

## Getting started

### Prerequisites

- JDK 25
- PostgreSQL running locally

### 1. Clone the repository

```bash
git clone https://github.com/raghav-shell/DevConnect.git
cd DevConnect
```

### 2. Create the database

```sql
CREATE DATABASE "DevConnect";
```

Hibernate creates and updates the tables on startup (`ddl-auto=update`).

### 3. Set the database credentials

| Variable | Default |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/DevConnect` |
| `DB_USERNAME` | `postgres` |
| `DB_PASSWORD` | empty |

macOS / Linux:

```bash
export DB_PASSWORD="your_postgres_password"
```

Windows PowerShell:

```powershell
$env:DB_PASSWORD="your_postgres_password"
```

### 4. Run the application

macOS / Linux:

```bash
sh mvnw spring-boot:run
```

Windows:

```powershell
./mvnw.cmd spring-boot:run
```

The API runs at `http://localhost:8080`. To check that it is up:

```bash
curl http://localhost:8080/health
```

## API reference

### Developers

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/v1/developers` | Create a developer |
| `GET` | `/api/v1/developers` | List all developers |
| `GET` | `/api/v1/developers/{id}` | Get a developer by ID |
| `PUT` | `/api/v1/developers/{id}` | Replace a developer's details |
| `PATCH` | `/api/v1/developers/{id}` | Update selected fields |
| `GET` | `/api/v1/developers/search?skill=Java` | Find developers by skill |

### Projects

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/v1/projects` | Create a project |
| `GET` | `/api/v1/projects` | List all projects |
| `GET` | `/api/v1/projects/{id}` | Get a project by ID |
| `PUT` | `/api/v1/projects/{id}` | Replace a project's details |
| `PATCH` | `/api/v1/projects/{id}` | Update selected fields |
| `GET` | `/api/v1/projects/search?skill=Java` | Find projects by skill |
| `GET` | `/api/v1/projects/developers/{id}` | List projects a developer owns or belongs to |

### Health

| Method | Path | Description |
|---|---|---|
| `GET` | `/health` | Plain-text health message |
| `GET` | `/api/v1/status` | Application status as JSON |

### PUT and PATCH

- `PUT` replaces all editable fields. Optional fields you leave out are cleared.
- `PATCH` changes only the fields you send. Missing or `null` fields keep their current values.

### Status codes

| Code | Meaning |
|---|---|
| `200 OK` | Request succeeded |
| `201 Created` | Developer or project created |
| `400 Bad Request` | A required field is missing or invalid |
| `404 Not Found` | The developer, project, or project owner does not exist |
| `409 Conflict` | Duplicate email, phone number, or project title for the same owner |

## Example requests

Create a developer (`phoneNumber` must be in international format, such as `+919876543210`):

```bash
curl -X POST http://localhost:8080/api/v1/developers \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Asha Verma",
    "email": "asha@example.com",
    "phoneNumber": "+919876543210",
    "bio": "Backend developer interested in distributed systems",
    "githubUrl": "https://github.com/example",
    "yearsOfExperience": 2,
    "skills": ["Java", "Spring Boot"]
  }'
```

Create a project, using the `id` returned above as `ownerId`:

```bash
curl -X POST http://localhost:8080/api/v1/projects \
  -H "Content-Type: application/json" \
  -d '{
    "projectTitle": "Task Tracker",
    "description": "A collaborative task management app",
    "ownerId": 1,
    "techStack": ["Java", "PostgreSQL"]
  }'
```

You can also import [`DevConnect.postman_collection.json`](DevConnect.postman_collection.json) into Postman.

## Project structure

```text
src/main/java/com/devconnect/DevConnect/
├── controller/   REST endpoints
├── dto/          Request and response objects
├── model/        JPA entities
├── repository/   Spring Data repositories
└── service/      Business logic
```

## Running the tests

The test starts the full application context, so PostgreSQL must be running and the credentials set.

```bash
sh mvnw test
```
