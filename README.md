# PINMARKET

PINMARKET is a React 19 and Vite marketplace backed by a Java 17 Spring Boot REST API, MySQL 8, Flyway, and MinIO. Customers browse and save products, sellers manage their own shops and inventory, and administrators manage the marketplace. Buyers contact sellers directly through WhatsApp.

## Local development

1. Install Node.js 22+, Java 17+, Maven 3.9+, and Docker Compose.
2. Copy `.env.example` to `.env` and replace every `REPLACE_*` value. Use independent local-only credentials. Never commit `.env`.
3. Start MySQL, MinIO, and the API:

   ```sh
   docker compose up --build -d
   ```

   Flyway applies forward-only migrations at API startup. Hibernate validates the schema and is not configured to alter it.
4. In another terminal, install and start the existing frontend:

   ```sh
   npm ci
   npm run dev
   ```

   Vite proxies `/api` to `http://127.0.0.1:4000`. The local MinIO console is at `http://localhost:9001`. To serve the frontend container on port 8080 as well, run `docker compose --profile fullstack up --build -d`.

## Administrator bootstrap

Public registration never assigns `ADMIN`. Set `ADMIN_EMAIL` to `klinstoneolamide19@gmail.com` and `ADMIN_BOOTSTRAP_PASSWORD` to a temporary password of at least 16 characters in the private local environment. Stop the normal API, then run the one-time bootstrap profile:

```sh
docker compose run --rm --no-deps -e SPRING_PROFILES_ACTIVE=bootstrap-admin api
```

Wait for the one-time bootstrap confirmation in its logs, then stop the command with Ctrl+C. The container shuts down and the normal API remains unchanged.

After the bootstrap completes, remove the temporary password and restart the API with `SPRING_PROFILES_ACTIVE=local`. Bootstrap resets the configured administrator password and role, so use it only when intentionally provisioning that account.

## Configuration

The root `.env.example` lists frontend, database, JWT, MinIO, admin, SMTP, CORS, and frontend URL settings. Set real values only in an untracked `.env` or deployment secret store. For SMTP, configure the provider host, port, username, password, and verified sender separately. SMTP is optional; in-app notifications remain persisted if email is not configured or delivery fails.

Production frontend builds need `VITE_API_URL` set to the public HTTPS API base ending in `/api`. The GitHub Pages workflow requires that repository variable. The backend needs a public HTTPS origin in `CORS_ALLOWED_ORIGINS`, a strong random `JWT_SECRET` (at least 32 bytes), a persistent MySQL database, and private MinIO credentials. The MinIO bucket is created at API startup when absent; its credentials are never sent to the browser.

## Verification

```sh
npm ci
npm run lint
npm run build
mvn -f server/pom.xml test
docker compose --env-file .env config -q
```

The integration suite uses Testcontainers and requires Docker. If Docker is unavailable, Docker-backed MySQL and MinIO behavior remains unverified. See [server/README.md](server/README.md) and [MIGRATION_PLAN.md](MIGRATION_PLAN.md) for backend and migration details.
