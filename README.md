# TalentBoard

Talent acquisition management system that centralizes vacancies, applications, interviews, and candidate tracking into a single platform. Built with Java 17 and Spring Boot 3.4.1.

TalentBoard replaces disconnected spreadsheets, emails, and shared documents with a unified workflow: recruiters publish vacancies, candidates apply, interviews are scheduled, and every step is tracked with role-based visibility.

---

## Current State

The application is fully functional with two access layers running side by side:

**Web Interface (SSR):** Server-side rendered views with Thymeleaf and Bootstrap 5.3, protected by session-based authentication. Three role-specific dashboards (Admin, Recruiter, Candidate) with complete CRUD operations, form validation, and contextual navigation.

**REST API:** Stateless endpoints under `/api/**` protected by JWT (JSON Web Tokens). Documented with Swagger/OpenAPI. Both layers share the same service and repository layers, ensuring consistent business logic regardless of how the system is accessed.

**What is implemented:**

- User registration and authentication with BCrypt password hashing
- Role-based access control (Admin, Recruiter, Candidate) with URL-level protection
- Full vacancy lifecycle: Draft, Open, Closed — with publication date auto-set on opening
- Application management with database-level UNIQUE constraint preventing duplicate applications
- Interview scheduling linked to applications, with type, result, and observation tracking
- Soft delete via active boolean on users
- Salary stored as nullable min/max range
- 75+ automated tests (unit with Mockito + integration with MockMvc)
- Containerized with Docker (multi-stage build) and Docker Compose
- Database versioning with Flyway (3 migrations: schema, admin seed, test data)
- Swagger UI available at `/swagger-ui.html` for interactive API exploration

---

## Tech Stack

- Java 17
- Spring Boot 3.4.1
- Spring Security (sessions for web, JWT for API)
- Spring Data JPA / Hibernate
- PostgreSQL 17
- Flyway (database migrations)
- Thymeleaf (server-side rendering)
- Bootstrap 5.3 (responsive UI)
- Lombok
- jjwt (JWT generation and validation)
- SpringDoc OpenAPI / Swagger UI
- Docker and Docker Compose
- Maven
- JUnit 5, Mockito, MockMvc

---

## Project Structure

```
src/main/java/com/talentboard/
├── config/             # SecurityConfig, OpenAPI config
├── controller/         # 7 Thymeleaf controllers (Auth, Admin, Recruiter, Vacancy, Application, Interview, Candidate)
├── controller/api/     # REST API controllers (ApiAuth, ApiVacancy, ApiApplication, ApiInterview)
├── dto/                # RegisterRequest, VacancyRequest, InterviewRequest (Bean Validation)
├── entity/             # User, Vacancy, Application, Interview
├── enums/              # Role, VacancyStatus, WorkModality, ApplicationStatus, InterviewType, InterviewResult
├── exception/          # BusinessException, ResourceNotFoundException, GlobalExceptionHandler
├── repository/         # 4 JPA repositories with custom queries
├── security/           # CustomUserDetails, CustomUserDetailsService, JwtService, JwtAuthenticationFilter
└── service/            # 4 interfaces (IXxxService) + 4 implementations

src/main/resources/
├── db/migration/       # V1 (tables), V2 (admin seed), V3 (test data)
├── templates/          # Thymeleaf views organized by role
├── static/             # CSS and static assets
└── application.properties

src/test/java/com/talentboard/
├── service/            # Unit tests (UserService, VacancyService, ApplicationService, InterviewService)
└── controller/         # Integration tests (AuthController, recruiter vacancy lifecycle)
```

---

## Prerequisites

- Docker and Docker Compose (recommended)
- OR: Java 17, Maven 3.9+, and PostgreSQL 17 for local development

---

## Installation and Setup

### Clone the repository

```bash
git clone https://github.com/musarnt/TalentBoard.git
cd talentboard
```

### Running with Docker (recommended)

No Java, Maven, or PostgreSQL installation needed — only Docker.

```bash
docker compose up --build
```

This starts a PostgreSQL container and builds the application using a multi-stage Dockerfile (Maven build + JRE Alpine runtime). Flyway runs all migrations automatically on startup.

Access the application at: http://localhost:8080/login

To stop:

```bash
docker compose down
```

To stop and remove the database volume (fresh start):

```bash
docker compose down -v
```

### Running Locally (without Docker)

1. Create the database:

```bash
psql -U postgres -c "CREATE DATABASE talentboard;"
```

2. Configure connection (optional — defaults work with standard PostgreSQL):

```bash
export DB_URL=jdbc:postgresql://localhost:5432/talentboard
export DB_USERNAME=postgres
export DB_PASSWORD=postgres
```

3. Build and run:

```bash
mvn clean package -DskipTests
java -jar target/talentboard-0.0.1-SNAPSHOT.jar
```

Or directly with Maven:

```bash
mvn spring-boot:run
```

---

## Running Tests

```bash
mvn test
```

The test suite includes unit tests for all 4 services using Mockito (happy paths, error cases, edge cases) and integration tests with MockMvc covering full HTTP request/response cycles through Spring Security, including authentication, registration with validation, and a complete recruiter vacancy lifecycle (create, open, close).

---

## Environment Variables

| Variable      | Default                                            | Description              |
|---------------|----------------------------------------------------|--------------------------|
| SERVER_PORT   | 8080                                               | Application port         |
| DB_URL        | jdbc:postgresql://localhost:5432/talentboard        | Database connection URL  |
| DB_USERNAME   | postgres                                           | Database username        |
| DB_PASSWORD   | postgres                                           | Database password        |
| JWT_SECRET    | (auto-generated)                                   | Secret key for JWT signing |

In docker-compose.yml, these are pre-configured. For production environments, use a `.env` file or inject variables through your deployment platform.

---

## Testing the Application

Seed data is loaded automatically via Flyway migration V3__seed_test_data.sql. The following credentials are available for testing:

### Test Credentials

| Role       | Email                              | Password       |
|------------|------------------------------------|----------------|
| Admin      | admin@talentboard.com              | Admin123!      |
| Recruiter  | laura.martinez@talentboard.com     | Recruiter123!  |
| Recruiter  | carlos.restrepo@talentboard.com    | Recruiter123!  |
| Candidate  | ana.lopez@email.com                | Candidate123!  |
| Candidate  | miguel.torres@email.com            | Candidate123!  |
| Candidate  | sofia.hernandez@email.com          | Candidate123!  |

### Pre-loaded Data

The seed migration creates a realistic scenario to explore every feature without manual setup:

- 5 vacancies: 3 open, 1 draft, 1 closed — across Engineering, Design, Data, Marketing, and Finance categories with different work modalities (Remote, Hybrid, On-site)
- 6 applications: distributed across candidates and vacancies in various statuses (Received, In Review, Interview, Accepted, Rejected)
- 3 interviews: 2 pending (Technical, HR) and 1 approved, linked to applications in interview stage

### Testing the Web Interface

1. Open http://localhost:8080/login
2. Log in with any of the credentials above
3. Each role has a dedicated dashboard:
    - Admin: manage all users (activate/deactivate, view details)
    - Recruiter: manage vacancies (create, edit, change status), view applications per vacancy, schedule interviews
    - Candidate: browse open vacancies, apply, track application status, view scheduled interviews

### Testing the REST API

**Option 1 — Swagger UI (recommended):**

Open http://localhost:8080/swagger-ui.html in your browser. All endpoints are documented with request/response schemas. Click "Authorize", paste a JWT token, and test endpoints interactively.

**Option 2 — Postman or cURL:**

1. Get a token:

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"laura.martinez@talentboard.com","password":"Recruiter123!"}'
```

2. Use the token in subsequent requests:

```bash
curl http://localhost:8080/api/vacancies \
  -H "Authorization: Bearer <your-token>"
```

### Key Business Rules to Verify

- A candidate cannot apply twice to the same vacancy (database UNIQUE constraint)
- Applications are rejected for closed vacancies
- Interviews cannot be scheduled in the past
- Candidates can only see their own applications
- Each role can only access its authorized endpoints and views

---

## Architecture and Technical Decisions

**Package by Layer (MVC):** The project follows Controller → Service → Repository → Database organization. Service interfaces (IUserService, IVacancyService, IApplicationService, IInterviewService) decouple the contract from the implementation, allowing future changes without modifying controllers.

**Dual Security Strategy:** Thymeleaf routes use session-based authentication (natural for server-rendered forms with CSRF protection). REST API routes under `/api/**` use stateless JWT authentication. Both strategies coexist in a single SecurityConfig with separate filter chains, sharing the same service layer underneath.

**Flyway over DataInitializer:** Database schema and seed data are version-controlled SQL migrations. This ensures reproducible environments across development, testing, and containerized deployments — the database state is always predictable.

**Single users table with Role enum:** Instead of separate tables per role or a join table for roles, a single `role` column with an enum keeps the model simple for the current scope while remaining easy to extend to a many-to-many relationship if multi-role support is needed later.

**Interviews linked to Application, not Vacancy:** An interview makes sense in the context of a specific candidate's application process, not just a vacancy. This design supports tracking individual candidate journeys.

**Soft delete:** Users have an `active` boolean instead of being physically deleted, preserving referential integrity and historical data.

---

## Project Roadmap

### Current Phase — MVP (complete)

The application covers the full recruitment cycle: vacancy publication, candidate applications, interview scheduling, and status tracking. Both web and API access layers are functional, tested, and containerized.

### Near-Term Improvements

- Email notifications on application status changes and interview scheduling
- File upload support for candidate resumes (PDF/DOCX stored in cloud storage)
- Pagination and search filters on vacancy listings and application tables
- Dashboard analytics for recruiters: applications per vacancy, time-to-hire metrics, conversion funnel
- Password recovery flow with email verification

### Future Implementations

- Migration to Package by Feature architecture for better modularity as the codebase grows
- Response DTOs to separate internal entities from API contracts (currently entities are returned directly in some API responses)
- Caching layer (Redis) for frequently accessed vacancy listings
- Calendar integration for interview scheduling (Google Calendar, Outlook)
- Webhook support for external ATS (Applicant Tracking System) integrations
- Multi-language support (i18n) for the web interface
- Audit log tracking who changed what and when across all entities
- CI/CD pipeline with GitHub Actions (build, test, deploy)
- Cloud deployment (AWS ECS or Railway) with environment-specific configuration profiles

### Expected Final Product

TalentBoard is designed to evolve from a monolithic MVC application into a modular, API-first platform. The long-term vision is a system where the web interface is one of many consumers of the REST API — alongside mobile apps, third-party integrations, and automated workflows. The service interface layer already supports this transition: swapping implementations for caching, external APIs, or event-driven processing requires no changes to the controllers or API layer.

---

*Built with Java 17 + Spring Boot 3.4.1 as part of the Module 6 Performance Test at Riwi.*