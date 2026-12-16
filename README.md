# PharmaConnect

## Technology

- Backend: Java, Spring Boot, Spring MVC, Spring Security
- Database: MySQL
- Frontend: React with Vite
- API base: `/api/v1`

## Current progress

Phase 1 requirements and Phase 2 design are complete. Phase 3 currently provides
the backend project skeleton, core MySQL migration, health endpoint, and React
foundation.

## Backend

The backend is a Maven WAR project:

```powershell
cd backend
mvn package
```

Run the Spring Boot application with Maven:

```powershell
cd backend
mvn spring-boot:run
```

The initial health endpoint is:

```text
GET /api/v1/health
```

## Database

Create a MySQL database named `pharmacaconnect`, then apply:

```text
backend/src/main/resources/db/migration/V1__create_core_schema.sql
```

Set `MYSQL_USERNAME` and `MYSQL_PASSWORD` environment variables when needed.

## Frontend

```powershell
cd frontend
npm install
npm run dev
```

The frontend runs at `http://localhost:5173` by default. Set `VITE_API_URL` to
override the API base URL.
# pharmaConnect
