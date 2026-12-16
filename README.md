# PharmaConnect

## Technology

- Backend: Java, Spring Boot, Spring MVC, Spring Security
- Database: MySQL
- Frontend: React with Vite
- API base: `/api/v1`

## Current progress

Requirements, design, backend authentication, listing discovery and management,
wholesaler approval, and React integration are implemented. MySQL uses the
`Pharma` database, with schema changes applied by Flyway. Automated and live
authorization tests are in progress.

## Backend

The backend is a Spring Boot Maven project:

```powershell
Set-Location backend
& 'C:\Tools\apache-maven-3.9.11\bin\mvn.cmd' package
```

Run backend tests:

```powershell
Set-Location backend
& 'C:\Tools\apache-maven-3.9.11\bin\mvn.cmd' test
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

To create the first administrator, set `BOOTSTRAP_ADMIN_EMAIL` and
`BOOTSTRAP_ADMIN_PASSWORD` in the environment before starting the backend. The
bootstrap creates an administrator only when that email does not already exist;
it never promotes an existing non-administrator account. Keep these values
private and rotate the password after initial setup.

The administrator review endpoints are:

- `GET /api/v1/admin/wholesalers/pending`
- `PATCH /api/v1/admin/wholesalers/{id}/verification`

The update body accepts `APPROVED`, `REJECTED`, or `SUSPENDED`. Rejection and
suspension require a reason; every decision is recorded in the verification
audit table. Administrator and wholesaler routes require an authenticated
session with the matching role. Public listing search and details remain open.

## Frontend

```powershell
Set-Location frontend
npm install
npm run dev
```

The frontend runs at `http://localhost:5173` by default. Set `VITE_API_URL` to
override the API base URL.
# pharmaConnect
