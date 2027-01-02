# Deploy VoltFix on Render

The root `render.yaml` defines the customer portal and admin portal as separate Docker web services. Both services need the same MySQL database. The Blueprint does not create a database, so connect an existing MySQL 8 database or create one separately before the first deploy. Render's managed relational database is PostgreSQL, which this project does not currently use.

## Create the services

1. Sign in to Render and choose **New → Blueprint**.
2. Connect the GitHub repository `ManoharEraveni/voltfix-platform` and select its `main` branch.
3. Render reads `render.yaml` and creates `voltfix-user` and `voltfix-admin` in the Singapore region on the free plan.
4. For both services, enter the same MySQL values when prompted: `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`, and `DB_SSL_MODE`. Use the database provider's TLS setting. For private-network MySQL without TLS, use `DISABLED`.
5. Apply `database/schema-mysql.sql` to the database before the services start. It must include all tables and columns in that schema.

The Blueprint generates a shared JWT secret and shared initial admin, hub, and mechanic passwords. Keep those generated values private. They are used only when the database accounts are first created; changing them later does not reset existing account passwords.

## Connect the portal links

After `voltfix-user` is live, copy its public HTTPS URL. In `voltfix-admin` settings, set `VOLTFIX_USER_PORTAL_URL` and `VITE_CUSTOMER_PORTAL_URL` to that URL, then redeploy the admin service. `VITE_CUSTOMER_PORTAL_URL` is used at build time for the customer link in the admin interface.

## Notes

- Free web services can spin down when idle, so their first request after inactivity may take longer.
- The current MySQL requirement means database hosting may have a separate cost. The Blueprint does not create or select a database plan.
- Do not put production database credentials in Git.

## Staff password recovery

The admin portal supports one-time password reset links for staff logins and an authenticated **Change password** screen. Reset links expire after 15 minutes. Email delivery must be configured before the forgot-password form can send links.

Before deploying this feature, run `database/migrations/20270102_password_reset_tokens.sql` in the TiDB SQL Editor. The production Hibernate profile validates the schema and will not create this table automatically.

Password reset mail uses Resend's HTTPS API, because Render Free services block SMTP ports. Create a Resend account and a sending API key, then add these variables manually to the `voltfix-admin` service in Render. Render only prompts for Blueprint `sync: false` values during initial Blueprint creation, so new secret values must be added to existing services in the Dashboard.

- `RESEND_API_KEY` as a secret
- `ADMIN_RECOVERY_EMAIL` as an inbox you control; the initial admin login uses a VoltFix example-domain address

The default sender is `VoltFix <onboarding@resend.dev>`. Resend's free plan allows up to 3,000 transactional emails per month and 100 per day. The `onboarding@resend.dev` sender can send only to the email address on your Resend account; verify a domain in Resend to send reset links to other addresses. The Blueprint sets `PASSWORD_RESET_BASE_URL` to the admin service URL.

Keep the Resend API key and recovery address in Render, not in Git or chat.
