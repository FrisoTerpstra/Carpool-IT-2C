# Carpool

A web application project for arranging carpool trips between NHL Stenden locations.

The current setup provides the Spring Boot backend, local database, test login
accounts and development tools. Trip searching, booking and other application
features still need to be implemented.

## What this setup provides

Everyone runs their own local environment. The team shares code and starting data
through Git, while changes to your running database stay on your computer.

| Service | Purpose |
| --- | --- |
| Spring Boot API | Runs the Java backend and serves HTML and JavaScript. |
| MariaDB | Stores users, trips, bookings and other application data. |
| Keycloak | Provides local test accounts while Microsoft school login is being arranged. |
| phpMyAdmin | Lets you view and edit your database in a browser. |
| Mailpit | Captures development emails so they do not reach real recipients. |

Docker Compose starts these services together. Containers provide the software
they need, so everyone can use the same setup.

## Requirements

To run everything through Docker:

- Git.
- Docker Desktop, running with Linux containers.
- An internet connection for the first build.

To edit or run Java locally, also install JDK 25 and a Java IDE such as IntelliJ
IDEA. Maven is included through the Maven Wrapper; no separate installation is needed.

The commands below use Windows PowerShell.

## 1. Get the project

```powershell
git clone https://github.com/FrisoTerpstra/Carpool-IT-2C.git
cd Carpool-IT-2C
cd project
```

If you already cloned it, open a terminal in its `project` folder.

**Run the following commands from `Carpool-IT-2C/project`, unless stated otherwise.**
This README is in the repository root; the backend and Docker files are in `project`.

## 2. Create your local settings

Copy the example configuration, only if `.env` does not already exist:

```powershell
Copy-Item .env.example .env
```

Open `.env` and replace these password placeholders:

| Setting | Used for |
| --- | --- |
| `MARIADB_PASSWORD` | The application's `carpool` database account. |
| `MARIADB_ROOT_PASSWORD` | The database administrator account, `root`. |
| `KEYCLOAK_ADMIN_PASSWORD` | The Keycloak administrator account, `admin`. |

Choose separate passwords. For a straightforward first setup, use letters and
numbers. Keep the other settings at their defaults, including `APP_PROFILE=dev`.
The `dev` profile enables local Keycloak login, Mailpit and database initialization.

`.env` contains your local credentials and is ignored by Git. Share configuration
requirements through `.env.example`, without adding your personal passwords.

**Changing a MariaDB password in `.env` later does not change the password already
stored inside an existing database. Both must match.**

## 3. Start the application

Start Docker Desktop, then run:

```powershell
docker compose up -d --build
```

The first start downloads images and builds the Java application, so it can take
a few minutes. Check the containers and backend startup:

```powershell
docker compose ps -a
docker compose logs --tail 50 api
```

Wait for a message containing `Started CarpoolApplication`. Compose waits for
MariaDB and Keycloak to become healthy before starting the API.

## 4. Open the website and sign in

With the default settings, open **http://localhost:8085**.

The website redirects you to Keycloak on port **8087** for sign-in. After signing
in, Keycloak sends you back to the website.

Use one of these local test accounts:

| Username | Password | Intended use |
| --- | --- | --- |
| `alex` | `CarpoolDev123!` | Driver scenarios. |
| `sam` | `CarpoolDev123!` | Passenger scenarios. |
| `lee` | `CarpoolDev123!` | Another passenger, including full-trip scenarios. |
| `jakub` | `CarpoolDev123!` | No trips, for testing empty screens. |

These are fictional development accounts. Driver and passenger are roles within
a trip, not separate account types. Keep Jakub without trips or bookings in the
starting data. Use separate browser profiles or private sessions to test users
independently.

After login, the current homepage displays a confirmation message and your name.
Open `/api/me` on the same website to see your application user ID, name and email.

Spring matches the Keycloak account to `users.microsoft_id` using its verified
account identifier, called `sub`. It creates a database user if needed and updates
their name and email on sign-in. Passwords are stored by Keycloak, not in this table.

### Signing out

There is currently no visible logout button. On the Carpool page, open the
browser's developer console and run:

```javascript
const { signOut } = await import("/js/api.js");
await signOut();
```

This ends the application session and signs out through Keycloak.

For local testing, you can also clear **all cookies for `localhost`** through your
browser's site data settings. This removes the browser's Carpool and Keycloak login
cookies, so you need to sign in again. Cookies are shared across ports on the same
host: clearing only `CARPOOL_SESSION` can let Keycloak sign you straight back in.
Clearing cookies does not end the sessions stored on the servers; use `signOut()`
when testing the application's actual logout behavior.

## Default local addresses

These ports come from `.env.example`. They are defaults, not ports reserved for
one team member. `localhost` refers to the computer opening the address, so each
person reaches their own containers and database.

If a port is already occupied, change it in your own `.env` and use that port in
the corresponding address below.

| Service | Default address | Setting in `.env` |
| --- | --- | --- |
| Carpool website / backend | http://localhost:8085 | `SERVER_PORT` |
| phpMyAdmin | http://localhost:8086 | `PHPMYADMIN_PORT` |
| Keycloak admin console | http://localhost:8087/admin/ | `KEYCLOAK_PORT` |
| Mailpit inbox | http://localhost:8025 | `MAILPIT_UI_PORT` |
| MariaDB connection for database tools | `localhost:3307` | `DB_PORT` |
| Mailpit SMTP connection | `localhost:1025` | `MAIL_PORT` |

**Ports 3307 and 1025 are not browser pages.** They accept database and email
connections. Docker containers use their internal service addresses, such as
`mariadb:3306`; Java running in IntelliJ uses the published localhost ports.

### View the database

Open phpMyAdmin and log in using username `carpool` and your `MARIADB_PASSWORD`
from `.env`. Select the `carpool` database to browse its tables.

Use `root` with `MARIADB_ROOT_PASSWORD` when database administration is needed.

For IntelliJ's database tool, choose MariaDB with host `localhost`, port `3307`,
database `carpool` and the same database credentials. Adjust the port, database
name or username if you changed their settings in `.env`.

### Manage test accounts

Open the Keycloak admin console and log in using username `admin` and your
`KEYCLOAK_ADMIN_PASSWORD` from `.env`. Select the `carpool-dev` realm to inspect
its users and sessions.

Accounts added through the admin console exist only in your local Keycloak
instance. Shared test accounts belong in `project/keycloak/carpool-dev-realm.json`.

Keycloak does not currently have persistent storage. Recreating its container
resets local changes and imports the committed accounts again. Ending a Keycloak
session through its admin console does not currently invalidate an existing
Carpool application session.

### Inspect development emails

Open the Mailpit inbox. Emails sent through the development mail configuration
appear here. Mailpit does not forward them to real recipients. The inbox stays
empty until the application sends an email; booking notifications are not yet
implemented.

## Daily development

Choose one of the following ways to run Java.

### Option A: Run everything in Docker

```powershell
docker compose up -d --build
```

After changing Java, HTML, JavaScript or SQL files, rebuild the API:

```powershell
docker compose up -d --build api
```

Application files are copied into the Docker image, so rebuilding is needed to
include changes. When finished:

```powershell
docker compose stop
```

Closing your terminal does not stop containers started with `-d`.

### Option B: Run Java through IntelliJ

This is useful when editing Java and using breakpoints.

1. Open `project/pom.xml` as a Maven project and select JDK 25.
2. Stop the Docker API:

   ```powershell
   docker compose stop api
   ```

3. Start the supporting services:

   ```powershell
   docker compose up -d --wait mariadb phpmyadmin keycloak mailpit
   ```

4. Run `CarpoolApplication` in IntelliJ, with the `project` folder as its working
   directory. This lets Spring read your local `.env`.

Alternatively, run Java from the terminal:

```powershell
.\mvnw.cmd spring-boot:run
```

Open the same website address as before.

**Run only one API instance at a time.** Docker's API and IntelliJ's Java process
would otherwise compete for the same port and reset the same database.

To return to Docker, stop Java in IntelliJ first, then run:

```powershell
docker compose up -d --build api
```

## How database initialization works

The development application reads:

```text
project/src/main/resources/schema.sql
project/src/main/resources/data.sql
```

- `schema.sql` drops and recreates the application tables.
- `data.sql` inserts the shared starting data, including test users and trip scenarios.

**Every development backend startup resets the local application data.** Records
you added manually are replaced by the contents of these scripts.

This happens when starting or restarting Java through IntelliJ or the API
container. Refreshing a browser page or restarting MariaDB alone does not run
the scripts.

The setting that enables script execution is in `application-dev.properties`:

```properties
spring.sql.init.mode=always
```

`always` runs the scripts; the `DROP TABLE` statements in `schema.sql` cause the
reset. Hibernate uses `ddl-auto=none` so it does not also manage the tables.

Each developer has a separate database. You share starting scripts, rather than
one live database. These reset scripts must not be used against real user data.

## Run the tests

Start Docker Desktop, then run:

```powershell
.\mvnw.cmd clean test
```

The tests create disposable MariaDB and Mailpit containers. They use a separate
test database and do not reset your normal local database. A running Compose
stack or Keycloak instance is not required for these tests.

They cover authentication behavior, user synchronization, CSRF protection,
database initialization and email capture.

If Node.js is installed, also run:

```powershell
node --test src/test/js/api.test.mjs
```

The Docker image build skips test execution, so run these checks separately before
submitting changes.

## Frontend requests

Frontend JavaScript should use `apiRequest` from `/js/api.js` for API calls.
It sends the session cookie and adds a CSRF token for requests that change data.
It reads the `XSRF-TOKEN` cookie and sends its value in the `X-XSRF-TOKEN` header.

| Endpoint | Purpose |
| --- | --- |
| `GET /api/me` | Returns the signed-in application user. |
| `GET /api/csrf` | Obtains a CSRF token. |
| `/oauth2/authorization/school` | Starts sign-in. |
| `POST /logout` | Signs out; requires a valid CSRF token. |

An unauthenticated API request returns **401**. A missing or invalid CSRF token
can return **403**. Use `signOut()` for logout so the browser follows Keycloak's
logout redirects correctly.

## Troubleshooting

### The website does not open

Check whether the API stopped:

```powershell
docker compose ps -a
docker compose logs --tail 80 api
```

`Access denied for user 'carpool'` means the backend's configured database
credentials do not match MariaDB's account.

### I changed a password in `.env`

For MariaDB, update the corresponding database account too. Editing `.env` or
recreating a container does not update accounts in an existing database volume.
Use phpMyAdmin with the working root credentials to change the database accounts:

- `carpool` at host `%` must match `MARIADB_PASSWORD`.
- `root` at hosts `%` and `localhost` must match `MARIADB_ROOT_PASSWORD`.

After updating the database account, reload the API's environment:

```powershell
docker compose up -d --force-recreate api
```

Restart local Java too if running through IntelliJ.

For the Keycloak admin password, recreate Keycloak:

```powershell
docker compose up -d --force-recreate keycloak
```

This resets manually added Keycloak users and settings. Test users' passwords
are separate from the admin password; editing `.env` does not change them.

### A port is already in use

Check whether another Java process or Docker project is using it. If necessary,
change the relevant port in your own `.env`.

When changing `SERVER_PORT` or `KEYCLOAK_PORT`, apply the settings with:

```powershell
docker compose up -d --force-recreate
```

Recreating Keycloak resets its local state. Restart IntelliJ Java too if you use
it. Use the updated port in your browser and use `localhost` consistently rather
than switching to `127.0.0.1`, so the registered login addresses match.

### I previously used the `demoproject` folder

The backend folder is now named `project`, and the Docker stack is named `carpool`.
Stop the old stack before starting the new one, running this from `project`:

```powershell
docker compose -p demoproject down
```

Then reopen `project/pom.xml` in IntelliJ and follow the startup steps.

The new stack uses `carpool_mariadb_data`. Old Docker volumes are retained, but
their contents are not automatically migrated on other computers. The new
development database is initialized from the committed SQL scripts on API startup.

## Current limitations

This is a local development foundation. Microsoft school login and production
configuration still need to be completed.

Changing `APP_PROFILE` to `prod` does not create a finished production environment.
The local Keycloak setup, database reset scripts and test credentials are intended
for development.
