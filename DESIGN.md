# PharmaConnect System Design

## 1. Architecture

```mermaid
flowchart LR
    Browser["React client"] -->|HTTP REST / JSON| Api["Spring Boot REST API"]
    Api --> Services["Service and authorization layer"]
    Services --> Repositories["JPA repositories"]
    Repositories --> MySQL[("MySQL")]
```

The React application is a presentation client. Authentication, role checks,
ownership checks, validation, and state transitions remain in the Spring backend.
Springdoc generates the OpenAPI 3 specification and Swagger UI from the REST
controllers and DTO validation constraints.

## 2. Use Cases

```mermaid
flowchart TB
    Visitor["Visitor"]
    Pharmacy["Pharmacy owner"]
    Wholesaler["Wholesaler"]
    Admin["Administrator"]

    Visitor --> Browse["Browse active listings"]
    Visitor --> Search["Search and filter listings"]
    Visitor --> Register["Register account"]

    Pharmacy --> Login["Log in"]
    Pharmacy --> Browse
    Pharmacy --> Search
    Pharmacy --> View["View listing and supplier contact"]
    Pharmacy --> Order["Send order request and track response"]

    Wholesaler --> Login
    Wholesaler --> Profile["Submit company profile"]
    Wholesaler --> Listing["Create or manage own listings"]
    Wholesaler --> OrderReview["Accept or reject order requests"]

    Admin --> Login
    Admin --> Review["Review wholesaler applications"]
    Admin --> Verify["Approve, reject, or suspend wholesalers"]
```

## 3. Entity Relationship Diagram

```mermaid
erDiagram
    USERS ||--o| WHOLESALERS : "has"
    USERS ||--o| PHARMACIES : "has"
    USERS ||--o{ WHOLESALER_VERIFICATION_EVENTS : "records"
    WHOLESALERS ||--o{ MEDICINE_LISTINGS : "owns"
    PHARMACIES ||--o{ PHARMACY_ORDERS : "requests"
    MEDICINE_LISTINGS ||--o{ PHARMACY_ORDERS : "requested in"
    WHOLESALERS ||--o{ WHOLESALER_VERIFICATION_EVENTS : "has decisions"
    MEDICINES ||--o{ MEDICINE_LISTINGS : "referenced by"

    USERS {
        bigint id PK
        varchar full_name
        varchar email UK
        varchar phone
        varchar password_hash
        varchar role
        varchar status
        timestamp created_at
    }

    WHOLESALERS {
        bigint id PK
        bigint user_id FK
        varchar company_name
        varchar address
        varchar license_number
        varchar verification_status
        text verification_notes
    }

    PHARMACIES {
        bigint id PK
        bigint user_id FK
        varchar pharmacy_name
        varchar address
        varchar license_number
    }

    MEDICINES {
        bigint id PK
        varchar generic_name
        varchar brand_name
        varchar strength
        varchar dosage_form
        varchar manufacturer
    }

    MEDICINE_LISTINGS {
        bigint id PK
        bigint wholesaler_id FK
        bigint medicine_id FK
        decimal quantity
        varchar unit
        decimal price
        varchar currency
        date expiry_date
        text description
        varchar status
        timestamp updated_at
    }

    WHOLESALER_VERIFICATION_EVENTS {
        bigint id PK
        bigint wholesaler_id FK
        bigint administrator_id FK
        varchar previous_status
        varchar new_status
        text notes
        timestamp created_at
    }

    PHARMACY_ORDERS {
        bigint id PK
        bigint pharmacy_id FK
        bigint listing_id FK
        varchar generic_name
        varchar brand_name
        varchar strength
        decimal quantity
        varchar unit
        decimal unit_price
        varchar currency
        varchar status
        timestamp created_at
        timestamp updated_at
    }
```

## 4. Core Java Package Structure

```text
src/main/java/com/pharmacaconnect/
  config/
  controller/
  service/
  repository/
  entity/
  dto/
  security/
  exception/
  validation/
src/main/resources/
  application.properties
  db/migration/
```

The React project will remain separate from the Spring backend and communicate
only through `/api/v1`.

## 5. REST API Specification

All protected endpoints require an authenticated user and applicable role.
List responses use pagination metadata. Errors use a consistent JSON shape.

### Authentication and users

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| POST | `/api/v1/auth/register` | Public | Register pharmacy owner or wholesaler |
| POST | `/api/v1/auth/login` | Public | Authenticate |
| POST | `/api/v1/auth/logout` | Authenticated | End session |
| GET | `/api/v1/users/me` | Public session check | Get current profile, or `data: null` when signed out |
| PUT | `/api/v1/users/me` | Authenticated | Update profile name and phone |

### Wholesalers

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| GET | `/api/v1/wholesalers` | Public | Browse approved wholesalers |
| GET | `/api/v1/wholesalers/{id}` | Public | View approved profile |
| GET | `/api/v1/admin/wholesalers/pending` | Administrator | List pending applications |
| GET | `/api/v1/admin/wholesalers` | Administrator | Review all supplier account statuses |
| PATCH | `/api/v1/admin/wholesalers/{id}/verification` | Administrator | Approve, reject, or suspend |
| GET | `/api/v1/admin/users` | Administrator | List pharmacy owners and wholesalers, excluding administrators |
| PATCH | `/api/v1/admin/users/{id}/status` | Administrator | Block or restore a non-admin account |

### Listings

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| POST | `/api/v1/listings` | Approved wholesaler | Create listing |
| GET | `/api/v1/listings` | Public | Search, filter, and paginate active listings |
| GET | `/api/v1/listings/{id}` | Public | View listing details |
| PUT | `/api/v1/listings/{id}` | Owning wholesaler | Update listing |
| PATCH | `/api/v1/listings/{id}/status` | Owning wholesaler | Change listing status |
| DELETE | `/api/v1/listings/{id}` | Owning wholesaler | Remove listing |

### Order requests

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| POST | `/api/v1/orders` | Pharmacy owner | Request a quantity from an active listing |
| GET | `/api/v1/orders/mine` | Pharmacy owner or wholesaler | View own requests or incoming requests |
| PATCH | `/api/v1/orders/{id}/status` | Owning wholesaler | Accept or reject a pending request |
| PATCH | `/api/v1/orders/{id}/cancel` | Requesting pharmacy | Cancel a pending request |

Order request states are `PENDING`, `ACCEPTED`, `REJECTED`, and `CANCELLED`.
Requests keep the medicine, requested quantity, and indicative unit price as a
snapshot. They do not reserve or decrement stock or process payment or delivery.
The pharmacy and wholesaler can see each other's names while a request is
pending; phone and email contact details are returned only after acceptance.

## 6. Response Conventions

Success response:

```json
{
  "success": true,
  "message": "Listings retrieved successfully",
  "data": {},
  "meta": {
    "page": 1,
    "size": 20,
    "totalElements": 0,
    "totalPages": 0
  }
}
```

Error response:

```json
{
  "success": false,
  "message": "Validation failed",
  "errors": [
    {
      "field": "quantity",
      "message": "Quantity must be greater than zero"
    }
  ]
}
```

## 7. Search and Pagination

Supported query parameters:

- `search`: medicine name or brand
- `genericName`
- `brandName`
- `strength`
- `dosageForm`
- `location`
- `page`, starting at `1`
- `size`, default `20`
- `sort`, for example `updatedAt,desc`

Expired listings and listings not in `ACTIVE` state must never appear in public
browsing results.

## 8. React Screen Map

| Screen | Required behaviour |
|---|---|
| Discovery | Search, filters, paginated active listings, register/login links |
| Registration | Account role, validation, clear server errors |
| Login | Credentials, authentication result, role redirect |
| Pharmacy workspace | Medicine discovery, order requests, order history, and account settings |
| Wholesaler workspace | Verification status, owned listings, incoming order requests, and account settings |
| Create/edit listing | Medicine fields, quantity/unit, price/currency, expiry |
| Listing details | Medicine data, availability disclaimer, wholesaler contact links |
| Administrator workspace | Pending applications, review actions, and account settings |

React routing will separate public and protected views. The frontend will hide
restricted controls, while the backend remains the authority for all access.

## 9. Data Rules

- Email addresses are unique.
- Passwords are never stored as plain text.
- Quantity is positive and includes a unit.
- Price is non-negative and includes an ISO-style currency code.
- Expiry date is valid and in the future for active listings.
- A listing belongs to exactly one wholesaler.
- Listing updates require ownership checks.
- Verification decisions are recorded with an actor and timestamp.

## 10. Phase 2 Completion Criteria

- Use-case model defines all three roles.
- Architecture separates React, Spring Boot REST, JPA, and MySQL.
- ERD covers users, role profiles, medicines, and listings.
- REST resources and common JSON conventions are documented.
- React screen responsibilities are mapped.
