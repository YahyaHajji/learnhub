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
