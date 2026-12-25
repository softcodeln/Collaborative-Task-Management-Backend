# Collaborative Task Management Tool: Backend

A **Spring Boot** REST backend for a collaborative task management tool. Users **register and log in with JWT**, create **projects**, and create, assign and track **tasks**. Access is controlled by role with **Spring Security**, and data is stored in **PostgreSQL**.

> This is the first version of the backend. The project continues in [Collaborative-Task-Management-System](https://github.com/softcodeln/Collaborative-Task-Management-System), which adds a frontend.

---

## ✨ Features

- **Authentication:** register, and log in with a username or email. Passwords are hashed with **BCrypt**, and a successful login returns a signed **JWT**.
- **Stateless security:** a `JwtAuthenticationFilter` checks the `Authorization: Bearer <token>` header on every request.
- **Role-based access control:**
  | Path | Access |
  |------|--------|
  | `/api/auth/**` | Public |
  | `/api/users/**` | `ADMIN` |
  | `/api/projects/**`, `/api/tasks/**` | `USER` or `ADMIN` |
- **Projects:** create, list and get by ID.
- **Tasks:** full CRUD. Each task has a creator, an assignee, a project, a due date and a status (`TODO`, `IN_PROGRESS`, `DONE`, `CANCELLED`).
- **Schema migrations** with **Flyway** (`db/migration/V1__create_user_and_project_tables.sql`).
- **Unit tests** for `AuthService`, `ProjectService` and `UserService`.

---

## ⚙️ Tech Stack

- Java 21
- Spring Boot 3.4.5: Web, Data JPA, Security
- JJWT 0.11.5
- PostgreSQL, Flyway 10
- Lombok
- JUnit 5, Mockito, Spring Security Test
- Docker Compose (for PostgreSQL)
- Maven (the Maven wrapper is included)

---

## 🏛️ Architecture

The design is a **layered / Clean Architecture modular monolith** (see [`ArchitectureFlow`](ArchitectureFlow)):

```
+---------------------+       +---------------------+
|   Presentation /    |       |  External Services  |
|      API Layer      | ----> |     (Optional)      |
| (Controllers, DTOs) |       |                     |
+---------------------+       +---------------------+
          |
          v
+---------------------+       +---------------------+
|  Application Layer  | ----> |   Infrastructure    |
| (Services, Use      |       | (Repositories, DB   |
|  Cases)             |       |  Config, Security)  |
+---------------------+       +---------------------+
          |
          v
+---------------------+
|    Domain Layer     |
| (Entities, Enums)   |
+---------------------+
```

The full planned feature set and design decisions are in [`TaskManagement_FeatureSet_and_Architecture.docx`](TaskManagement_FeatureSet_and_Architecture.docx) and [`TaskManagement_Project_Details.docx`](TaskManagement_Project_Details.docx).

### Package layout (`com.collaborativeapp.task_management_backend`)

```
controller/      AuthController, ProjectController, TaskController, UserController
service/         AuthService, ProjectService, TaskService, UserService, CustomUserDetailsService
repository/      UserRepository, ProjectRepository, TaskRepository (Spring Data JPA)
model/           User, Project, Task, TaskStatus
dto/             UserRegistrationRequest, LoginRequest, TaskCreateRequest, TaskUpdateRequest
security/        CustomUserDetails, SecretKeyGenerator, jwt/JwtUtil, jwt/JwtAuthenticationFilter
config/          SecurityConfiguration, FlywayConfiguration
```

---

## 📡 API Endpoints

| Method | Endpoint | Body | Access | Description |
|--------|----------|------|--------|-------------|
| `POST` | `/api/auth/register` | `{ username, password, email }` | Public | Register a user (gets `ROLE_USER`) |
| `POST` | `/api/auth/login` | `{ usernameOrEmail, password }` | Public | Returns a JWT |
| `GET` | `/api/projects` | none | USER, ADMIN | List projects |
| `GET` | `/api/projects/{id}` | none | USER, ADMIN | Get a project |
| `POST` | `/api/projects` | `{ name, description }` | USER, ADMIN | Create a project |
| `GET` | `/api/tasks` | none | USER, ADMIN | List tasks |
| `GET` | `/api/tasks/{id}` | none | USER, ADMIN | Get a task |
| `POST` | `/api/tasks` | `{ title, description, dueDate, creatorId, projectId }` | USER, ADMIN | Create a task |
| `PUT` | `/api/tasks/{id}` | `{ title, description, status, dueDate, assigneeId, projectId }` | USER, ADMIN | Update or assign a task |
| `DELETE` | `/api/tasks/{id}` | none | USER, ADMIN | Delete a task |
| `GET` | `/api/users` | none | ADMIN | List users |
| `GET` | `/api/users/{id}` | none | ADMIN | Get a user |
| `POST` | `/api/users` | `User` | ADMIN | Create a user |

### Example

```bash
# Register
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"lucky","password":"pass123","email":"lucky@example.com"}'

# Log in → JWT
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"usernameOrEmail":"lucky","password":"pass123"}')

# Create a project
curl -X POST http://localhost:8080/api/projects \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"name":"Website Revamp","description":"Q3 redesign"}'
```

---

## 🚀 Running Locally

**Prerequisites:** JDK 21 and Docker.

```bash
cd task-management-backend

# 1. Start PostgreSQL (database: taskmanagerdb)
docker compose up -d

# 2. Start the API (http://localhost:8080)
./mvnw spring-boot:run

# 3. Run the tests
./mvnw test
```

The database settings and the JWT settings (`app.jwt.secret`, and `app.jwt.expiration-ms` for a 1-hour expiry) are in `src/main/resources/application.yml`. To create a new signing key, run `security/SecretKeyGenerator`.

---

## 📝 Notes

- The JWT signing secret and database password are committed in `application.yml` and `docker-compose.yml`. They are fine for local development, but in any real deployment they should come from environment variables and the secret should be replaced.
- `task-management-backend.zip` is an archived copy of the project folder.
- Still to come, from the design docs: comments, project members, Redis caching, notifications through a message queue, and CI/CD.
