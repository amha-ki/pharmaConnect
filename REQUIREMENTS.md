# PharmaConnect MVP Requirements

## Technology Decisions

- Backend: Spring Boot REST with Spring MVC
- Application server: Spring Boot embedded server
- Database: MySQL (`Pharma` schema)
- Frontend: React
- API style: REST at `/api/v1`
- API testing: Postman
- Version control: Git and GitHub
- Persistence: JPA

## Product Scope

PharmaConnect is a medicine listing and wholesaler discovery platform. It connects
pharmacy owners with pharmaceutical wholesalers. Pharmacy owners can submit
order requests and wholesalers can accept or reject them. The app does not
collect payment, arrange delivery, reserve stock, or change listing quantities.

## Included in the MVP

- Registration and login for wholesalers and pharmacy owners
- Administrator login and basic account management
- Wholesaler profile and verification submission
- Manual administrator approval, rejection, and suspension
- Administrator can review supplier account status and restore approved access
- Medicine listing creation, editing, deactivation, and deletion
- Public or authenticated browsing, search, filtering, and pagination
- Listing and wholesaler contact details
- Pharmacy order requests with wholesaler responses
- Shared account settings for all authenticated roles
- REST API, MySQL persistence, validation, and role-based access control

## Explicitly Excluded

- Shopping cart, checkout, invoicing, and purchase accounting
- Payment, accounting, and financial reporting
- Delivery assignment and shipment tracking
- Built-in chat or real-time messaging
- Pharmacy branch and inventory management
- External ERP or inventory synchronization
- Automated medicine safety or regulatory approval

## User Roles

### Administrator

- Reviews wholesaler applications
- Approves, rejects, or suspends wholesaler accounts
- Records verification decisions
- Maintains account contact settings

### Wholesaler

- Maintains company profile and verification information
- Creates and manages only its own listings
- Cannot publish until approved
- Reviews incoming pharmacy order requests and accepts or rejects them
- Maintains account contact settings

### Pharmacy Owner

- Browses and searches active listings
- Views listing and wholesaler contact information
- Contacts suppliers outside the platform
- Sends order requests and tracks supplier responses
- Cancels pending order requests
- Maintains account contact settings

## Account and Listing States

Wholesaler account states:

- `PENDING`
- `APPROVED`
- `REJECTED`
- `SUSPENDED`

Listing states:

- `ACTIVE`
- `UNAVAILABLE`
- `REMOVED`

Order request states:

- `PENDING`
- `ACCEPTED`
- `REJECTED`
- `CANCELLED`

## Functional Requirements

- Users can register as wholesalers or pharmacy owners.
- Users can authenticate and end authenticated sessions.
- Protected endpoints enforce role-based access.
- Only approved wholesalers can publish listings.
- Wholesalers can create, update, deactivate, and delete their own listings.
- Pharmacy owners can search by medicine name and filter results.
- Pharmacy owners can send order requests and cancel requests while pending.
- Wholesalers can accept or reject incoming pending order requests.
- Order records keep a snapshot of the medicine and indicative unit price; they do not reserve stock.
- All roles can update their profile name and phone number.
- The API supports pagination and consistent JSON responses.
- The system validates input and returns meaningful error responses.
- The API exposes documented versioned endpoints.
- The API has interactive Swagger UI and a generated OpenAPI specification.

## Non-Functional Requirements

- Passwords are stored only as secure password hashes.
- Server-side validation is mandatory.
- Listing ownership is checked on every update, status change, and delete.
- Search results are paginated.
- Internal database and implementation details are not exposed in errors.
- Key administrator decisions are auditably recorded.
- The interface is responsive and usable on desktop and mobile browsers.
- A deployed environment uses HTTPS.

## Core Data

- `users`: shared authentication and account information
- `wholesalers`: company and verification information
- `pharmacies`: pharmacy owner profile information
- `medicines`: reusable medicine catalogue records
- `medicine_listings`: wholesaler-specific medicine availability records
- `pharmacy_orders`: pharmacy request, response status, quantity, and order-time price snapshot

## Confirmed MVP API Base

The REST API uses `/api/v1` and begins with:

- `POST /auth/register`
- `POST /auth/login`
- `POST /auth/logout`
- `GET /users/me`
- `PUT /users/me`
- `GET /wholesalers`
- `GET /wholesalers/{id}`
- `POST /listings`
- `GET /listings`
- `GET /listings/{id}`
- `PUT /listings/{id}`
- `PATCH /listings/{id}/status`
- `DELETE /listings/{id}`
- `POST /orders`
- `GET /orders/mine`
- `PATCH /orders/{id}/status`
- `PATCH /orders/{id}/cancel`
- `GET /admin/wholesalers/pending`
- `GET /admin/wholesalers`
- `PATCH /admin/wholesalers/{id}/verification`
- `GET /admin/users` for pharmacy owner and wholesaler accounts, excluding administrators
- `PATCH /admin/users/{id}/status` to block or restore a user account

## Phase 1 Completion Criteria

- Scope is frozen for an MVP discovery platform.
- Java/Spring Boot, its embedded application server, and MySQL are confirmed for this implementation.
- The requested roles, states, included features, and exclusions are recorded.
- Implementation proceeds to design artifacts before database or application code.
