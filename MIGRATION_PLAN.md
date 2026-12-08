# PinMarket migration plan — 2026-12-07

## Starting point

- Preserve the existing React/Vite marketplace UI and in-app navigation.
- Replace the Express/Prisma/PostgreSQL API with a Java 17+ Spring Boot REST API using Spring Security, Spring Data JPA, Bean Validation, JWT, MySQL 8, and Flyway.
- Use E-Collector only as a technical reference for Spring Boot 3 / Java 17, Maven dependency patterns, property-driven configuration, and ordered Flyway migrations. No E-Collector credentials, data, or schema will be reused.
- Keep the application identity PINMARKET and preserve current buyer/seller/admin workflows while introducing CUSTOMER, SELLER, and ADMIN roles.

## Implementation sequence

1. Back up the existing source tree and record the migration plan before making functional changes.
2. Establish the Maven backend structure, independent environment placeholders, non-destructive Flyway schema, Dockerfile, and local MySQL/MinIO Compose setup.
3. Implement the persistence model, repositories, DTO validation, services, REST controllers, JWT security, role bootstrap, profile/product/category/admin APIs, MinIO storage, and health endpoint.
4. Implement durable publication event notifications with an idempotent publication event record, batched customer notification writes, read/count endpoints, and optional asynchronous SMTP delivery.
5. Adapt the current React app to the Java API contracts, PINMARKET branding, multiple product images where practical, and customer-only notification UI.
6. Add backend unit/integration tests and frontend checks, run all feasible checks, and document external requirements or checks blocked by unavailable services.
7. Remove the obsolete Express/Prisma runtime after preserving a timestamped archive and placing the Java replacement in the same backend location. Maven execution remains a required verification step and is currently blocked by unavailable Maven Central DNS.

## Migration safety

- Migrations are additive/forward-only; do not configure Hibernate schema auto-update or destructive SQL.
- Do not copy any E-Collector database schema, production configuration, credential, token, or personal data.
- Administrator account creation is controlled by a server-side bootstrap configuration and cannot be selected in public registration.
- Publication notifications are transactional and unique per publication event/customer; republishing after an unpublish is a new event.
- Local Docker services use placeholder credentials and isolated PinMarket database/bucket names.

## Verification plan

- Maven compile and automated tests, including MySQL-backed persistence and notification behavior where Docker/test database is available.
- Frontend lint/build plus targeted API contract and interaction checks.
- Docker Compose configuration validation and service smoke tests where Docker daemon access is available.
- Never claim integration or deployment checks that could not actually run.
