# Carpool Local Development

Java 25 / Spring Boot 4.1.2, MariaDB, local Keycloak sign-in, Mailpit and phpMyAdmin.
Run commands from this `demoproject` folder.

## First Setup

1. Install and start Docker Desktop. For IntelliJ/Maven development also install JDK 25.
2. Copy `.env.example` to `.env` if it does not exist. Fill in the database and
   Keycloak admin password placeholders. Existing checkouts need the new
   `KEYCLOAK_ADMIN_PASSWORD` entry too. Keep `APP_PROFILE=dev`.
3. Start everything:

   ```powershell
   docker compose up -d --build
   docker compose ps
   docker compose logs --tail 50 api
   ```

The first build downloads dependencies. Wait for `Started CarpoolApplication`
in the API logs. The API waits for healthy MariaDB and Keycloak. No Nginx is used.

## Development Login

Open http://localhost:8085/ or http://localhost:8085/oauth2/authorization/school.
Spring redirects to the local Keycloak realm. These fictional accounts are imported:

| Username | Password | Purpose |
| --- | --- | --- |
| alex | CarpoolDev123! | First staff member / driver |
| sam | CarpoolDev123! | Second staff member / passenger |
| lee | CarpoolDev123! | Another passenger |
| jakub | CarpoolDev123! | No trips, for empty screens |

All accounts have normal staff access; driving/passenger status belongs to each
trip, not to these account types. Use separate private browser sessions to try
different users simultaneously. These are published local test credentials,
not school accounts. Account self-registration is disabled.

On successful sign-in, Spring creates a server-side session. The custom OIDC
user service finds `users.microsoft_id` using the verified `sub` claim, creates
a row on first sign-in and refreshes name/email on later sign-ins. Passwords
are held by Keycloak; the Carpool database never stores them.

The existing column name is retained for compatibility with the team's schema.
During development it contains a Keycloak subject, not a Microsoft identifier.
This database accepts only one configured issuer. Switching to Entra requires
a separate database or an agreed identity migration; do not match accounts by email.
Real Entra registration, tenant/staff checks and production security are unfinished.

## Ports and Connection Modes

| Service | Local address | Setting in .env |
| --- | --- | --- |
| Java API / future website | http://localhost:8085 | SERVER_PORT |
| MariaDB for local Java/IDE | localhost:3307 | DB_PORT |
| phpMyAdmin | http://localhost:8086 | PHPMYADMIN_PORT |
| Keycloak | http://localhost:8087 | KEYCLOAK_PORT |
| Mailpit inbox | http://localhost:8025 | MAILPIT_UI_PORT |
| Mailpit SMTP for local Java | localhost:1025 | MAIL_PORT |

Docker's API uses `mariadb:3306`, `keycloak:8080` for backchannel calls and
`mailpit:1025`. Java in IntelliJ uses published localhost ports. The OIDC issuer
and browser-facing authorization/logout addresses remain the public Keycloak
URL in both modes. This avoids treating a container's localhost as Windows.

Keycloak's client redirect and logout addresses are derived from SERVER_PORT.
If changing ports, recreate Keycloak and rebuild/restart Java. Prefer localhost
rather than 127.0.0.1 in browser URLs so registered redirect addresses match.

## Code in IntelliJ

Stop the Docker API before starting another Java process on its port:

```powershell
docker compose stop api
docker compose up -d --wait mariadb phpmyadmin keycloak mailpit
.\mvnw.cmd spring-boot:run
```

Alternatively run `CarpoolApplication` in IntelliJ with JDK 25 and this
folder as its working directory. Do not run Docker's API and IntelliJ Java on
the same port. Stop IntelliJ Java before returning to the full Docker setup.

After Java changes, rebuild the API image with `docker compose up -d --build api`.
Closing a terminal does not stop detached containers. Use `docker compose stop`
when finished.

## Schema and Development Data Resets

`src/main/resources/schema.sql` and `data.sql` are reused unchanged from the
team's `feature/database-schema` branch (commit 0f129c3). No competing schema
or sample trips were authored for this setup.

**Every development application startup runs these scripts. The schema drops
and recreates the tables, so previous local trips, bookings and users are lost.**
The seed locations, distances and factors are then restored from data.sql.
These are the team's current development values, not new verified production data.

Spring's dev profile sets `spring.sql.init.mode=always`; the base configuration
uses `never`. Hibernate stays at `ddl-auto=none` so there is a single schema owner.
Starting only the MariaDB container does not reset tables. Starting/restarting
Spring in Docker or IntelliJ does. Do not run two development API instances
against the same database.

The old `database/init` folder and Docker entrypoint mount are removed.
There is no need to delete a Docker volume to apply the next schema version:
pull the updated scripts, rebuild if using Docker, and restart Java.
These destructive scripts are for local development, never real operational data.

## Frontend Session and CSRF Contract

- `GET /api/me`: authenticated local user ID, name and email. Identity comes from
  the verified session, not a user ID submitted by the browser.
- `GET /api/csrf`: public bootstrap that issues the CSRF cookie.
- `/oauth2/authorization/school`: begins sign-in.
- `/login/oauth2/code/school`: callback reserved for Spring Security.
- `POST /logout`: ends the app session and signs out through Keycloak; needs CSRF.

Use the ES module `/js/api.js` from frontend pages. Its `apiRequest(path, options)`
returns a Fetch Response, keeps requests same-origin and refreshes CSRF before writes.
It reads `XSRF-TOKEN` and sends `X-XSRF-TOKEN`. The session cookie
`CARPOOL_SESSION` remains HttpOnly; JavaScript cannot read it.

An API request without authentication returns 401 instead of login HTML.
The frontend decides how to handle 401 and can navigate to the sign-in URL.
Missing/invalid CSRF can return 403 before authentication handling, so these are
different cases. Page requests without authentication redirect to sign-in.
CSRF tokens are renewed after login/logout; do not cache an old token.

Call signOut() from /js/api.js to log out. It refreshes CSRF and submits a hidden
POST form, allowing the browser to navigate through Keycloak logout. A Fetch
request alone is not appropriate for the cross-origin logout navigation.

## Development Email

Spring Mail sends to Mailpit only in the dev configuration. The Docker API uses
MAIL_HOST=mailpit; local Java defaults to localhost and MAIL_PORT.
Open the Mailpit inbox at http://localhost:8025 to inspect captured messages.
Mailpit is a catcher, not a real email provider. No forwarding/relay is configured.
Do not point MAIL_HOST at a real SMTP service during development.
No booking notification feature is implemented yet.

## Tests

Start Docker Desktop, then run:

```powershell
.\mvnw.cmd clean test
```

Testcontainers automatically creates disposable MariaDB and Mailpit containers.
A test profile uses a random-port database named `carpool_test`, never the
developer's persistent `carpool` database. No running Keycloak or Compose stack
is needed for these automated tests; they use mock authenticated OIDC identities.
SQL scripts run for each new Spring test context, not necessarily each method.
The schema test also reruns both scripts to verify reset/reseed behaviour.

Tests cover login redirects, API 401, valid/missing/invalid CSRF, session-based
current users, profile synchronization, issuer rejection, repeated schema setup
and captured SMTP delivery. Actual provider login is checked separately when
running the full setup. The Docker image build skips integration-test execution;
run this test command explicitly.

If Node.js is installed, check the standalone frontend helper tests without npm:

```powershell
node --test src/test/js/api.test.mjs
```

## Files and Responsibilities

| Files | Responsibility |
| --- | --- |
| docker-compose.yml, Dockerfile | Local services and Java image build |
| keycloak/carpool-dev-realm.json | Local realm, client and stable fictional identities |
| application.properties, application-dev.properties | Shared settings, dev resets, OIDC endpoints and Mailpit |
| CarpoolUser, CarpoolUserRepository, CarpoolUserService | User entity, persistence and trusted identity synchronization |
| SchoolOidcUserService | Saves/refreshes the user during successful OIDC login |
| LocalOidcConfiguration | Client registration school, public issuer and internal endpoints |
| DevelopmentSecurityConfiguration | Authenticated access, API 401, CSRF and logout |
| CurrentUserController, CurrentUserResponse | Current user API and CSRF bootstrap |
| DevelopmentHomeController, static/home.html, static/js/home.js | Authenticated HTML confirmation, with the current user's name loaded from /api/me |
| static/js/api.js | Same-origin API calls with CSRF headers |
| src/test | Isolated database, security, identity, mail and frontend checks |

## Troubleshooting and Remaining Work

- phpMyAdmin uses MARIADB_USER/MARIADB_PASSWORD from .env, not Keycloak credentials.
- Keycloak admin console uses admin and KEYCLOAK_ADMIN_PASSWORD from .env.
- Realm import skips an existing realm. To reload the committed development
  fixture, recreate only Keycloak: `docker compose up -d --force-recreate keycloak`.
  Its development state is not stored in the Carpool MariaDB volume. This resets
  Keycloak's local changes and sessions; it does not reset Carpool tables.
- If an existing MariaDB volume has different passwords, editing .env alone
  does not change its accounts. Update the database account deliberately.
- With Keycloak unavailable, login cannot complete. Check its logs and health.
- For the future Entra integration, configure approved issuer/client credentials,
  required claims and staff eligibility. Current dev-only configuration is not
  a production setup.
