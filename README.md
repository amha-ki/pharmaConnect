# PharmaConnect

> A role-based medicine discovery and order-request platform connecting pharmacies with verified pharmaceutical wholesalers.

[![Backend](https://img.shields.io/badge/backend-Spring%20Boot-6DB33F?logo=springboot&logoColor=white)](backend)
[![Frontend](https://img.shields.io/badge/frontend-React%20%2B%20Vite-61DAFB?logo=react&logoColor=20232A)](frontend)
[![Database](https://img.shields.io/badge/database-MySQL-4479A1?logo=mysql&logoColor=white)](backend/src/main/resources/db/migration)
[![API](https://img.shields.io/badge/API-REST%20%2F%20OpenAPI-85EA2D?logo=swagger&logoColor=111)](http://localhost:8080/swagger-ui/index.html)

## Why PharmaConnect?

PharmaConnect provides a focused coordination workflow for the pharmaceutical supply chain:

```text
Pharmacy owner  →  discovers a medicine  →  sends an order request
Wholesaler      →  manages listings       →  accepts or rejects the request
Administrator   →  verifies wholesalers   →  keeps the marketplace trusted
```

The platform deliberately stops at coordination. It does not process payments, reserve stock, arrange delivery, or provide built-in messaging.

## Features

- Secure registration, login, logout, and session-based authentication
- Separate administrator, wholesaler, and pharmacy-owner workspaces
- Administrator approval, rejection, suspension, blocking, and restoration
- Auditable wholesaler verification decisions
- Medicine listing creation, editing, availability control, search, filtering, and pagination
- Pharmacy order requests with accept, reject, and cancel workflows
- Order-time snapshots for medicine, quantity, unit, currency, and indicative price
- Contact details revealed only after an order is accepted
- Server-side validation, role-based access control, ownership checks, and safe JSON errors
- Flyway database migrations and interactive Swagger/OpenAPI documentation
- Responsive React interface for desktop and mobile browsers

## Technology

| Layer | Technology |
|---|---|
| Frontend | React, Vite, CSS |
| Backend | Java, Spring Boot, Spring MVC, Spring Security |
| Persistence | JPA / Hibernate, MySQL, Flyway |
| API | REST at `/api/v1`, OpenAPI 3 |
| Testing | Maven, JUnit, Mockito, MockMvc |

## Local setup

Docker is optional. The normal local setup uses an installed MySQL server.

### 1. Prepare MySQL

Create a database named `Pharma`. Flyway applies the schema automatically when the backend starts.

Keep local credentials in the ignored file `backend/application-local.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/Pharma?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=your-local-mysql-password
app.bootstrap-admin.email=admin@example.com
app.bootstrap-admin.password=your-admin-password
app.bootstrap-admin.full-name=PharmaConnect Administrator
```

Never commit this file or any real password.

### 2. Start the backend

From the project root:

```powershell
Set-Location backend
& 'C:\Tools\apache-maven-3.9.11\bin\mvn.cmd' spring-boot:run
```

The API runs at `http://localhost:8080`.

### 3. Start the frontend

Open a second PowerShell window:

```powershell
Set-Location frontend
npm install
npm run dev
```

Open `http://localhost:5173` in your browser. Vite proxies `/api` requests to the backend so session cookies work locally.

## Verification

Run backend tests:

```powershell
Set-Location backend
& 'C:\Tools\apache-maven-3.9.11\bin\mvn.cmd' test
```

Build the frontend:

```powershell
Set-Location frontend
npm run build
```

Recommended manual workflow:

1. Register a wholesaler and a pharmacy owner.
2. Log in as administrator and approve the wholesaler.
3. Create a medicine listing as the wholesaler.
4. Find the listing as the pharmacy owner and submit an order request.
5. Accept or reject the request as the wholesaler.
6. Confirm contact details are available after acceptance.

See [DEMO_GUIDE.md](DEMO_GUIDE.md) for the presentation walkthrough.

## API documentation

With the backend running:

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- OpenAPI YAML: `http://localhost:8080/v3/api-docs.yaml`
- Health check: `http://localhost:8080/api/v1/health`

Protected endpoints use the browser session cookie and enforce the appropriate role on the server.

## Optional container setup

Docker Compose can run MySQL, the Spring API, and the production React site together. This is optional and does not replace the local setup above.

```powershell
Copy-Item .env.example .env
# Edit .env and replace every example password.
docker compose up --build
```

The containerized application opens at `http://localhost:8081`. Keep `.env` private. For a public deployment, use HTTPS, secure production secrets, firewall rules, and regular database backups.

## Project structure

```text
backend/
  src/main/java/       API, security, services, entities, repositories
  src/main/resources/  application settings and Flyway migrations
  src/test/             backend tests
frontend/
  src/app/              application shell and views
  src/components/       reusable React components
  src/api/              HTTP client
  src/styles/           global styles
document/                proposal and implementation scope
```

## Scope and documentation

- [Requirements](REQUIREMENTS.md)
- [System design](DESIGN.md)
- [Implemented scope](document/IMPLEMENTED_SCOPE.md)
- [Demo guide](DEMO_GUIDE.md)

## License

This project is currently intended for academic and demonstration use.
