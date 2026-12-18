# PharmaConnect

## Technology

- Backend: Java, Spring Boot, Spring MVC, Spring Security
- Database: MySQL
- Frontend: React with Vite
- API base: `/api/v1`

## Current progress

Requirements, design, backend authentication, listing discovery and management,
wholesaler verification, pharmacy order requests, administrator user management,
and React integration are implemented. MySQL uses the `Pharma` database, with
schema changes applied by Flyway. The backend suite has 21 passing tests, and
the Swagger UI and OpenAPI endpoints have been verified locally.

For the presentation workflow, see [DEMO_GUIDE.md](DEMO_GUIDE.md). The original
proposal is supplemented by [IMPLEMENTED_SCOPE.md](document/IMPLEMENTED_SCOPE.md)
to record the approved additions made during implementation.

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

## API documentation

The backend generates an OpenAPI 3 specification and serves an interactive
Swagger UI. Start the backend, then open:

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- OpenAPI YAML: `http://localhost:8080/v3/api-docs.yaml`

In Swagger UI, call `POST /api/v1/auth/login` first. The API uses a browser
session cookie, which the browser reuses for subsequent calls. Protected routes
still enforce their administrator, wholesaler, or pharmacy-owner roles.

## Containerized deployment

Docker Compose can run MySQL, the Spring API, and the production React site
together. Copy `.env.example` to `.env`, replace every example password and set
the initial administrator details, then run:

```powershell
Copy-Item .env.example .env
docker compose up --build
```

Open the application at `http://localhost:8081`. Swagger UI is available at
`http://localhost:8081/swagger-ui/index.html`; the frontend proxy forwards API
and OpenAPI requests to the backend while keeping session cookies same-origin.
The MySQL data is kept in the `pharma_data` named volume across container
restarts. For an internet-facing host, put the stack behind an HTTPS reverse
proxy that forwards `X-Forwarded-Proto`, and keep `.env` private.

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
- `GET /api/v1/admin/wholesalers`
- `PATCH /api/v1/admin/wholesalers/{id}/verification`
- `GET /api/v1/admin/users` (pharmacy owners and wholesalers; excludes administrators)
- `PATCH /api/v1/admin/users/{id}/status` (block or restore an account)

The update body accepts `APPROVED`, `REJECTED`, or `SUSPENDED`. Rejection and
suspension require a reason; every decision is recorded in the verification
audit table. Administrator and wholesaler routes require an authenticated
session with the matching role. Public listing search and details remain open.

Pharmacy owners can send order requests for active listings with
`POST /api/v1/orders`, then review them with `GET /api/v1/orders/mine`. The
requesting pharmacy can cancel a pending request. The wholesaler that owns the
listing can accept or reject it with `PATCH /api/v1/orders/{id}/status`.
Requests save the order-time medicine and indicative unit price; they do not
reserve or decrement advertised quantity and do not involve payment or delivery.
All signed-in roles can update their name and phone with `PUT /api/v1/users/me`.
Each party can see the other party's name on a request. Phone and email are
returned by the API only after the wholesaler accepts that request.
Listing removal is soft when an order references that listing, preserving order
history while hiding the listing from public discovery.

### JSON request and response handling

Spring Boot uses Jackson to deserialize JSON request bodies into validated DTOs
and serialize response DTOs as JSON. Dates use ISO-8601 formats (`yyyy-MM-dd`
for expiry dates and ISO timestamps for update times). Malformed JSON and invalid
enum/date values return HTTP 400 with a safe JSON error response. Validation
failures include an `errors` array with field-level messages.

Order responses include pharmacy and wholesaler phone/email only after acceptance.
The interface reveals email addresses on demand as plain text; phone numbers
remain tap-to-call. Listing search is paginated with `page`
(1-based) and `size` (maximum 100), and accepts `search`, `genericName`,
`brandName`, `strength`, `dosageForm`, and `location` filters.

## Frontend

```powershell
Set-Location frontend
npm install
npm run dev
```

The frontend runs at `http://localhost:5173` by default. Set `VITE_API_URL` to
override the API base URL. During local development, Vite proxies `/api` to
`http://localhost:8080` so browser session cookies stay on the frontend origin.
Set `BACKEND_URL` if the backend runs elsewhere, then restart the Vite server.

Frontend source is grouped by responsibility: `src/app` contains the app shell,
`src/components` contains reusable UI pieces, `src/api` contains the HTTP client,
and `src/styles` contains global styles. Static assets such as the favicon live
in `public`.
# pharmaConnect
