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
pharmacy owners with pharmaceutical wholesalers, but it does not process orders,
payments, delivery, reservations, or stock transactions.

## Included in the MVP

- Registration and login for wholesalers and pharmacy owners
- Administrator login and basic account management
- Wholesaler profile and verification submission
- Manual administrator approval, rejection, and suspension
- Medicine listing creation, editing, deactivation, and deletion
- Public or authenticated browsing, search, filtering, and pagination
- Listing and wholesaler contact details
- REST API, MySQL persistence, validation, and role-based access control

## Explicitly Excluded

- Shopping cart, checkout, purchase orders, and invoicing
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

### Wholesaler

- Maintains company profile and verification information
- Creates and manages only its own listings
- Cannot publish until approved

### Pharmacy Owner

- Browses and searches active listings
- Views listing and wholesaler contact information
- Contacts suppliers outside the platform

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

## Functional Requirements

- Users can register as wholesalers or pharmacy owners.
- Users can authenticate and end authenticated sessions.
- Protected endpoints enforce role-based access.
- Only approved wholesalers can publish listings.
- Wholesalers can create, update, deactivate, and delete their own listings.
- Pharmacy owners can search by medicine name and filter results.
- The API supports pagination and consistent JSON responses.
- The system validates input and returns meaningful error responses.
- The API exposes documented versioned endpoints.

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

## Confirmed MVP API Base

The REST API uses `/api/v1` and begins with:

- `POST /auth/register`
- `POST /auth/login`
- `POST /auth/logout`
- `GET /users/me`
- `GET /wholesalers`
- `GET /wholesalers/{id}`
- `POST /listings`
- `GET /listings`
- `GET /listings/{id}`
- `PUT /listings/{id}`
- `PATCH /listings/{id}/status`
- `DELETE /listings/{id}`
- `GET /admin/wholesalers/pending`
- `PATCH /admin/wholesalers/{id}/verification`

## Phase 1 Completion Criteria

- Scope is frozen for an MVP discovery platform.
- Java/JAX-RS, Payara, and MySQL are confirmed.
- The requested roles, states, included features, and exclusions are recorded.
- Implementation proceeds to design artifacts before database or application code.
