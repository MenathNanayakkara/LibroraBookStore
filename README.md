# Librora Book Store

Year 2 Semester 1 - IT2030 - Software Engineering module group project.

Librora combines a Java 17 Spring Boot backend with a React, TypeScript, and Vite frontend. It includes book inventory, customer orders, manual payment-reference submissions, promotions, and support tickets.

## Requirements

- JDK 17 or later, with `JAVA_HOME` pointing to the JDK.
- MySQL running locally, or an accessible MySQL database.
- Node.js and npm for the frontend.

The repository includes a Maven wrapper, so a separate Maven installation is optional. The first wrapper run needs network access to download Maven and any missing dependencies.

## Configure the backend

Set these process environment variables in PowerShell before starting:

```powershell
$env:DB_USERNAME = 'root'
$env:DB_PASSWORD = '<your-local-database-password>'
$env:JWT_SECRET = '<a-random-signing-key-at-least-32-bytes-long>'
```

Replace both placeholders with your own values. `DB_PASSWORD` and `JWT_SECRET` are required. The backend reads process environment variables; it does not automatically load `.env` files.

`DB_USERNAME` defaults to `root`. The default database is `librorabookstore_db` on `localhost:3306`. To use another database, set `DB_URL` to its JDBC URL. Local environment files, `application-dev.properties`, and `flyway.conf` are ignored by Git.

## Run locally on Windows

Install frontend dependencies once:

```powershell
Push-Location Frontend
npm.cmd ci
Pop-Location
```

Start both applications from the project directory:

```powershell
.\start_full_stack.bat
```

The script opens separate backend and frontend terminals. Check both terminals for startup errors and readiness. Stop each process with Ctrl+C in its terminal.

Alternatively, run these in separate PowerShell terminals:

```powershell
# Backend: set the environment variables in this terminal first.
.\start_application.bat

# Frontend: run from the project directory in another terminal.
Set-Location Frontend
npm.cmd run dev
```

- Frontend: `http://localhost:5173`
- Backend: `http://localhost:8080`

The frontend currently targets the local backend URL. Protected frontend routes control navigation; backend authorization must be reviewed separately before deployment. The current backend security configuration permits API routes without authentication.

## Database initialization

The default development configuration uses Hibernate `ddl-auto=update` with Flyway disabled. Java initializers may create demonstration records and a default admin account. Use a disposable local database when exploring the project.

Versioned SQL migrations live in `src/main/resources/db/migration`, from `V1` through `V14`. They include schema changes and sample data. Migration filenames have unique versions, but the full migration sequence has not been verified against a clean MySQL database. Do not enable Flyway against an existing Hibernate-managed database without reconciling its schema and migration history.

Manual order creation in the sales interface and manual staff ticket creation are currently placeholder dialogs. Several frontend calls also need end-to-end verification against the backend.

## Build and verification

Compile the backend and test classes without executing integration tests:

```powershell
.\mvnw.cmd -DskipTests test
```

Check frontend types and create a production build:

```powershell
Push-Location Frontend
npx.cmd tsc --noEmit -p tsconfig.app.json
npm.cmd run build
Pop-Location
```

The frontend build currently reports a bundle-size warning. A successful build does not verify backend connectivity or payment, order, and authentication workflows.

## Integration tests

Tests use the `test` Spring profile and default to `librorabookstore_test`. They create and drop tables. Use a dedicated disposable database and never point `TEST_DB_URL` at your application database.

```powershell
$env:TEST_DB_USERNAME = 'root'
$env:TEST_DB_PASSWORD = '<your-test-database-password>'
# Optional: set TEST_DB_URL to a dedicated MySQL test database JDBC URL.
.\mvnw.cmd test
```

The test profile supplies a fixture JWT signing key. The existing integration tests require MySQL and have been compiled but not executed. Startup initializers also run during a full application-context test, so sample-data validation or migration issues may require further fixes.
