# Railway deployment

VoltFix runs as two Railway services (`user` and `admin`) using the Dockerfile in this directory. Both services must connect to the same MySQL database. Create a Railway project and a MySQL service, then deploy this directory twice as separate services.

## Service settings

For both web services, set the root directory to this project directory and use the included Dockerfile. Set `PORTAL=user` on the customer service and `PORTAL=admin` on the staff service. Generate a public domain for each service. Keep the database on Railway's private network when available.

Set these variables on both services, using Railway variable references to the MySQL service:

```text
SPRING_PROFILES_ACTIVE=mysql
DB_HOST=<MySQL private host>
DB_PORT=<MySQL port>
DB_NAME=<database name>
DB_USERNAME=<database user>
DB_PASSWORD=<database password>
DB_SSL_MODE=DISABLED
ADMIN_SEED_PASSWORD=<unique strong password>
HUB_SEED_PASSWORD=<unique strong password>
MECHANIC_SEED_PASSWORD=<unique strong password>
```

Use the database provider's required TLS setting if its connection requires TLS. Never commit real credentials to this repository.

## Initialize the database

Before the first web-service deploy, connect to the MySQL service and run `database/schema-mysql.sql`. For an existing VoltFix database, apply any pending schema migrations, including `database/07_mechanic_live_location.sql`, before deploying this version. The schema must be shared by both services. The MySQL Spring profile validates the schema at startup and will fail if tables or columns are missing.

## Portal URLs

Set `voltfix.user-portal-url` for the admin service to the customer service's public URL so server-rendered admin pages link to the right place. The React admin portal's customer-dashboard link is compiled into its assets; set `VITE_CUSTOMER_PORTAL_URL` as a build-time variable on the admin service to the customer public URL and redeploy it.

The configured seed passwords are used only for accounts created on the first run. They do not change accounts already present in the database. Change seeded account passwords after first login.

## Current limitation

The outer workspace is not a Git repository. Railway needs this project pushed to a connected Git provider, or deployed with Railway's CLI from this directory. No Railway account or database is connected in this workspace, so public service creation and credential configuration must happen in your Railway account.
