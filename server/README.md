# PINMARKET Java API

The API is Java 17 / Spring Boot 3 with REST controllers, validated DTOs, services, Spring Data JPA repositories, Spring Security, JWT, Flyway, MySQL 8, and MinIO. The implementation uses forward-only SQL migrations; Hibernate runs with `ddl-auto=validate`.

## API surface

- `POST /api/auth/register`, `POST /api/auth/login`, `GET /api/auth/me`
- `PUT /api/profile`
- `GET /api/categories`; admin-only category create/delete
- `GET /api/products?q=&category=&page=&limit=`, `GET /api/products/:id`
- `POST /api/products`, `PATCH /api/products/:id`, `DELETE /api/products/:id`
- `GET /api/seller/products`
- `POST /api/uploads`, `GET /api/uploads/:id`, authorized `DELETE /api/uploads/:id`
- Customer-only `GET /api/saved`, `POST/DELETE /api/saved/:productId`
- Customer-only `GET /api/notifications`, `GET /api/notifications/unread-count`, `PATCH /api/notifications/:id/read`, `PATCH /api/notifications/read-all`
- Admin-only `GET /api/admin/dashboard`, `GET /api/admin/users`
- `GET /api/health`, plus Spring Actuator health probes

JWTs contain only a user identifier. Authorities are loaded from MySQL for authenticated requests. Public registration assigns CUSTOMER by default or SELLER when seller onboarding fields are supplied; it never accepts an ADMIN role. Seller writes are ownership checked in the service layer. Customer-only saved-product and notification routes also enforce roles at the server.

## Product publication notifications

On the unpublished-to-published transition initiated by an administrator, the product update, a publication event, and a MySQL `INSERT … SELECT` fan-out to CUSTOMER accounts run in one transaction. The database has a unique product/event number and a unique customer/event constraint. A republish after an unpublish receives a new event number. Existing published-product edits do not generate an event. Sellers and administrators are excluded by joining only the CUSTOMER role. SMTP delivery is optional, asynchronous, and runs after commit; a mail failure does not roll back in-app notifications.

## Images

Uploads are limited to 5 MiB and validated by JPEG, PNG, or WebP file signatures. Each object receives a random server-side key. Browsers retrieve images through the authenticated API service’s public image route; MinIO credentials are server-only. The configured bucket is created if missing. Product image IDs are linked by the API and deletions are owner/admin checked.

## Configuration and migrations

Set the variables from the root `.env.example`. Do not commit `.env`; use deployment secret management for production. `DATABASE_URL`, username and password point to the dedicated `pinmarket` schema. `JWT_SECRET` must contain at least 32 bytes. MinIO endpoint, keys, bucket and public URL are independent PinMarket settings. `MAIL_*` values are optional and should be obtained from the chosen SMTP provider; never copy credentials from another project.

Flyway applies `src/main/resources/db/migration` at startup. No automatic schema update or destructive migration is enabled. Testcontainers integration tests require Docker and use an isolated disposable MySQL container.
