# LearnHub

Online course platform. DevOps final project, Info5 UPF 2026-2027.
## change from mouad
## change from yahya
## Run it on your computer

You need Java 21, Maven and Docker. These commands are for Windows PowerShell.

```powershell
docker run -d --name learnhub-db -e POSTGRES_DB=learnhub -e POSTGRES_USER=learnhub -e POSTGRES_PASSWORD=choose-a-password -p 5432:5432 postgres:16
$env:DB_PASSWORD="choose-a-password"
mvn spring-boot:run
```

Health check: http://localhost:8080/actuator/health

Swagger: http://localhost:8080/swagger-ui.html

## LH-7 — Integration tests

LH-7 verifies the LearnHub REST API with Spring Boot, MockMvc, JUnit 5 and a real PostgreSQL 16 database managed by Testcontainers. Docker Desktop must be running.

- `CourseIntegrationTest` covers course CRUD, search and HTTP errors.
- `CategoryIntegrationTest` covers category CRUD and conflicts.
- `LearnerIntegrationTest` covers learner CRUD and email uniqueness.
- `EnrollmentIntegrationTest` covers enrollment, prerequisites and progress.
- Service unit tests use Mockito to check business rules.

Run the integration tests from the project root.

```powershell
mvn "-Dtest=*IntegrationTest" test
```

## LH-8 — Quality gate

LH-8 focuses on automated quality checks and API verification.

- JaCoCo checks a minimum of 70% line coverage for `ma.upf.learnhub.service`.
- Checkstyle checks Java code during Maven verification.
- The Postman collection covers category creation and course create, read, update, search and delete.
- Newman runs the collection in GitHub Actions after PostgreSQL and the application are ready.
- The CI job is named `build`.

Run the full Maven quality checks and open the coverage report.

```powershell
mvn clean verify
Start-Process target/site/jacoco/index.html
```

With PostgreSQL and Spring Boot running, execute the collection using Newman.

```powershell
newman run postman/learnhub.postman_collection.json
```

## Testing evidence

Save the actual screenshots in `docs/proofs/` using the following paths. The images appear once the files have been added.

### JaCoCo — Service coverage

![JaCoCo service coverage](docs/proofs/jacoco-report.png)

### Postman — Category created

![Category created](docs/proofs/category-created.png)

### Postman — Course created

![Course created](docs/proofs/course-created.png)

### Postman — Course found

![Course found](docs/proofs/course-found.png)

## Test

```powershell
mvn clean verify
```

Coverage report: `target/site/jacoco/index.html`

## API

| Method | URL |
| --- | --- |
| GET, POST | /api/categories |
| GET, PUT, DELETE | /api/categories/{id} |
| GET, POST | /api/courses |
| GET, PUT, DELETE | /api/courses/{id} |
| GET, POST | /api/learners |
| GET, PUT, DELETE | /api/learners/{id} |
| GET, POST | /api/enrollments |
| GET, DELETE | /api/enrollments/{id} |
| PATCH | /api/enrollments/{id}/progress |

Search courses (each filter is optional): `GET /api/courses?title=docker&level=BEGINNER&categoryId=1`

Errors (400, 404, 409, 500) always have the same shape:

```json
{ "timestamp": "2026-12-28T17:00:00Z", "status": 404, "error": "Not Found", "message": "Learner not found: 9", "path": "/api/learners/9" }
```

Example bodies:

```json
{ "name": "DevOps" }
```

```json
{ "title": "Docker", "level": "BEGINNER", "categoryId": 1, "prerequisiteIds": [] }
```

```json
{ "firstName": "Sara", "lastName": "Alami", "email": "sara@example.com" }
```

```json
{ "learnerId": 1, "courseId": 1 }
```

```json
{ "progress": 50 }
```
