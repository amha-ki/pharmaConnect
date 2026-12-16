# PharmaConnect

## Technology

- Backend: Java, Spring Boot, Spring MVC, Spring Security
- Database: MySQL
- Frontend: React with Vite
- API base: `/api/v1`

## Current progress

Requirements, design, backend authentication/listing APIs, and React integration
are implemented. MySQL is configured with the `Pharma` database, and Flyway
applies the core schema automatically. Functional testing is ongoing.

## Backend

The backend is a Spring Boot Maven project:

```powershell
Set-Location backend
& 'C:\Tools\apache-maven-3.9.11\bin\mvn.cmd' package
```

Run the Spring Boot application with Maven:

```powershell
Set-Location backend
& 'C:\Tools\apache-maven-3.9.11\bin\mvn.cmd' spring-boot:run
```

The initial health endpoint is:

```text
GET /api/v1/health
```

## Database

Create a MySQL database named `Pharma`. Flyway applies the schema migration in
`backend/src/main/resources/db/migration` on startup.

Store local credentials in the ignored file `backend/application-local.properties`:

```properties
spring.datasource.username=root
spring.datasource.password=your-local-mysql-password
```

Do not commit this file. Alternatively, set `MYSQL_DATABASE`, `MYSQL_USERNAME`,
and `MYSQL_PASSWORD` in the process environment.

## Frontend

```powershell
cd frontend
npm install
npm run dev
```

The frontend runs at `http://localhost:5173` by default. Set `VITE_API_URL` to
override the API base URL.
# pharmaConnect
