# PharmaConnect Demo Guide

## Start the application

Start MySQL and make sure the `Pharma` database credentials are configured in
`backend/application-local.properties` or in the process environment. Flyway
applies pending migrations when the backend starts.

In a backend terminal:

```powershell
Set-Location backend
& 'C:\Tools\apache-maven-3.9.11\bin\mvn.cmd' spring-boot:run
```

In a second terminal:

```powershell
Set-Location frontend
npm run dev
```

Open the frontend at `http://localhost:5173`. API documentation is at
`http://localhost:8080/swagger-ui/index.html`.

## Demo sequence

Use separate browser profiles or private windows for the administrator,
wholesaler, and pharmacy owner so their session cookies do not replace one
another.

1. **Administrator:** sign in, review a pending wholesaler application, and
   approve it. Show the supplier account list, then block a
   non-administrator account with a reason and restore it.
2. **Wholesaler:** sign in to the approved account, publish a medicine listing,
   and show it in the wholesaler dashboard.
3. **Pharmacy owner:** find the listing, open its details, and submit an order
   request for a quantity that does not exceed the displayed amount.
4. **Wholesaler:** open incoming requests and accept the pharmacy's request.
5. **Both parties:** open the accepted request and show the contact details.
   Email is revealed as plain text on demand; phone is available as a call
   action.
6. **API:** in Swagger UI, sign in first, then demonstrate the documented
   listing, order, and administrator routes. Show that role-restricted requests
   return an authorization error when called by the wrong account.

Order requests do not collect payment, reserve stock, or arrange delivery.

## Verification already completed

- Backend: `mvn test` - 21 tests passed.
- Frontend: `npm run build` - production build succeeded.
- Local backend startup succeeded against MySQL.
- Swagger UI, OpenAPI JSON, and OpenAPI YAML each returned HTTP 200.
