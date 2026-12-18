# Implemented Scope Update

This note supplements `PharmaConnect_Implementation_Plan (1).docx`, which was
written before the implementation scope expanded. Its original project purpose
and exclusions should be read with the following implemented decisions.

## Included in the implemented MVP

- Account registration and session login for pharmacy owners and wholesalers.
- Administrator wholesaler review, including approval, rejection, and
  suspension with recorded decision notes.
- Administrator user management for pharmacy owners and wholesalers, excluding
  administrator accounts; administrators can block and restore user accounts.
- Wholesaler medicine listing creation and management, with search, filters,
  pagination, and listing details for pharmacy owners.
- Pharmacy order requests. Wholesalers can accept or reject requests; pharmacy
  owners can cancel requests while pending.
- Request-time medicine, quantity, and indicative price snapshots. Contact
  details are made available to both parties after acceptance.
- Interactive Swagger UI and generated OpenAPI JSON/YAML documentation.

## Still excluded

The application does not process payments, reserve or decrement listing stock,
arrange delivery, or provide built-in messaging. Order requests are coordination
requests and do not confirm a sale.

## Technology and verification

The implemented stack is Spring Boot 3.4.1, React with Vite, JPA, and MySQL with
Flyway migrations. The backend test suite has 21 passing tests. The frontend
production build and local Swagger endpoints have been verified.
