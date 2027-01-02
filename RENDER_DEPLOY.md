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

## Admin password recovery

The admin login has a **Forgot admin password?** option that uses a one-time recovery code. No email service is needed. To configure it, open the `voltfix-admin-ec59` service in Render, select **Environment**, choose **Add Environment Variable**, and add `ADMIN_RECOVERY_CODE` with a long random value (at least 32 characters). Save changes and let Render redeploy. Keep the code private and do not put it in Git or chat.

The code can reset the admin password once. After using it, replace the value of `ADMIN_RECOVERY_CODE` in Render with a new random code and save so you have a recovery code ready for the next time. The new admin password must be at least 12 characters. Other staff accounts can change their password after signing in.

Before deploying, run `database/migrations/20270102_password_reset_tokens.sql` in the TiDB SQL Editor. The app stores only a hash of a used recovery code in this table to prevent reuse.
