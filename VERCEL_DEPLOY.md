# Vercel deployment

VoltFix uses Spring Boot for both REST APIs and portal pages. The root Dockerfile builds both Java services and their React assets. Vercel's Container Runtime can run the Docker image; it is currently in beta. Use an external MySQL service because Vercel container filesystems are not durable.

## Create two Vercel projects

Create a customer project and an admin project from this directory. Use the root `Dockerfile` and `vercel.json` for both. Set the following variables in each project:

```text
PORTAL=user                 # customer project; set PORTAL=admin in the admin project
SPRING_PROFILES_ACTIVE=mysql
DB_HOST=<reachable MySQL host>
DB_PORT=<MySQL port>
DB_NAME=<database name>
DB_USERNAME=<database user>
DB_PASSWORD=<database password>
DB_SSL_MODE=REQUIRED        # use the provider's required TLS mode
VOLTFIX_JWT_SECRET=<unique random secret, at least 32 characters>
ADMIN_SEED_PASSWORD=<unique strong password>
HUB_SEED_PASSWORD=<unique strong password>
MECHANIC_SEED_PASSWORD=<unique strong password>
```

Both projects must point to the same MySQL database. Before the first deployment, import `database/schema-mysql.sql`. For an existing database, apply any missing migrations, including `database/07_mechanic_live_location.sql` and `database/08_customer_accounts.sql`.

After Vercel assigns the customer project's public URL, add these variables to the admin project and redeploy it:

```text
VOLTFIX_USER_PORTAL_URL=<customer project URL>
VITE_CUSTOMER_PORTAL_URL=<customer project URL>
```

The frontend and Spring API are packaged in the same service and use same-origin `/api/v1/...` requests. Vercel should route each project to the container on port 80; the Dockerfile uses Vercel's `PORT` value when supplied.

## Notes

- Vercel's Container Runtime is in beta and runs the application as an on-demand function. Keep all persistent data in MySQL.
- No Vercel account, Vercel project, or production MySQL connection is linked in this workspace yet.
- Never commit production passwords or tokens to the repository.
