# VoltFix Hyderabad — Separate Admin/Hub Portal & User Portal Platform

A **Java 17 + Spring Boot 3** multi-portal vehicle repair platform with **one shared persistent database**.

Both customer and staff interfaces are React applications built with Vite. Spring Boot still owns the REST APIs, authentication, business rules, and Hibernate/JPA persistence. The staff API keeps the existing role checks and CSRF protection; React sends the Spring Security session cookie and CSRF token.

Customers choose a power type (EV, petrol, diesel, or CNG) and vehicle class (scooter, motorcycle, auto, or car). Each hub lists the combinations it services; nearest-hub results, estimates, and bookings only use compatible hubs. Super Admins can edit a hub's supported vehicle types.

```text
voltfix-platform/
├── shared-core/       → Shared JPA Entities, Repositories, Services & DB Auto-Config
├── admin-portal/      → Separate Admin & Individual Hub Portal   (http://localhost:8081)
├── user-portal/       → Separate Public Customer Website         (http://localhost:8080)
├── database/
│   └── schema-mysql.sql   → Production MySQL 8 schema
├── data/              → Auto-created persistent H2 database (voltfixdb.mv.db)
├── start-all.bat      → One-click launch BOTH portals on Windows
├── start-admin-portal.bat
└── start-user-portal.bat
```

## How Real-Time Sync Works

- Both `admin-portal` (`:8081`) and `user-portal` (`:8080`) share the **exact same database** (`data/voltfixdb` using H2 `AUTO_SERVER=TRUE` by default, or **MySQL** when run with `-Dspring-boot.run.profiles=mysql`).
- **`DatabasePathInitializer`** guarantees both apps always point to the exact same `data/voltfixdb` file regardless of which folder or IDE starts them.
- Changes made in **Admin Portal (`:8081`)** — adding a new Hub, editing hub details and supported vehicle types, adding a service, editing base repair rates, or setting per-hub custom rates / disabling a service — **appear immediately on User Portal (`:8080`)** on the very next page refresh or estimate request!
- Bookings created by customers on **User Portal (`:8080`)** appear immediately inside **Super Admin (`/admin`)** and the **assigned Hub's own login (`/hub`)** on `:8081`!

---

## Kafka booking messages

Both Spring Boot portals publish a `BookingCreatedEvent` to Kafka topic `voltfix.booking.created` after a booking has committed to the database. The message key is the booking code; the JSON payload contains the booking ID/code, hub ID, customer name, phone, email, and creation time. Kafka send failures are logged and do not undo a saved booking. A durable outbox can be added later if delivery must survive a broker outage.

For local development, start the single-node Kafka broker with Docker Compose:

```powershell
docker compose -f docker-compose.kafka.yml up -d
```

The apps connect to `localhost:9092` by default. Set `KAFKA_BOOTSTRAP_SERVERS` to change the broker address and `KAFKA_BOOKING_CREATED_TOPIC` to change the topic. Stop the local broker with `docker compose -f docker-compose.kafka.yml down`.

Hub managers can add active catalog services, create hub-specific services, remove services, and set hub-specific rates from **Hub services & rates**. Customer booking lists only services offered by the selected hub. Existing hubs keep their current service availability during startup initialization.

The customer home page also has **Emergency petrol**. Requests go to the nearest registered petrol bunk; a bunk member accepts the request, calls the customer, opens the delivery address in Maps, and updates delivery status. Admins register bunk locations and member logins under **Petrol partners**. Emergency delivery is unavailable until a partner is registered.

For an existing MySQL database, apply `database/05_hub_service_catalog.sql`, `database/06_petrol_bunk_emergency.sql`, and `database/07_mechanic_live_location.sql` once before starting with the MySQL profile. Fresh databases get these tables and fields from `database/schema-mysql.sql`.

## How to Run Both Portals (Windows)

### Option A — One-Click (Recommended)
Double-click **`start-all.bat`** inside `voltfix-platform/`. It builds the React bundles and Spring Boot jars, then opens both portals:
- **Admin & Hub Portal:** `http://localhost:8081`
- **User Portal (Customers):** `http://localhost:8080`

### Option B — Manual Commands
```powershell
cd voltfix-platform
cd react-frontend
npm install
npm run build
cd ..
mvn -DskipTests package

# Terminal 1 (Admin & Hub Portal, H2)
java -jar admin-portal/target/admin-portal-2.0.0.jar

# Terminal 2 (Customer Portal, H2)
java -jar user-portal/target/user-portal-2.0.0.jar
```

### Use MySQL with MySQL Workbench
MySQL Server stores the data. MySQL Workbench is where you create the schema and inspect rows. Hibernate/JPA connects the app to MySQL and maps app entities to tables.

1. In MySQL Workbench, connect to your running local MySQL Server and run `database/schema-mysql.sql`.
2. Create a dedicated app user in Workbench (choose your own password):
```sql
CREATE USER IF NOT EXISTS 'voltfix_app'@'localhost' IDENTIFIED BY 'choose-a-unique-password';
GRANT ALL PRIVILEGES ON voltfix_hyd.* TO 'voltfix_app'@'localhost';
```
3. In PowerShell, set the same app DB password and initial portal account passwords. Do not paste these secrets into source files.
```powershell
$env:DB_USERNAME = "voltfix_app"
$env:DB_PASSWORD = "<database-password>"
$env:ADMIN_SEED_PASSWORD = "<unique-admin-password>"
$env:HUB_SEED_PASSWORD = "<unique-hub-password>"
$env:MECHANIC_SEED_PASSWORD = "<unique-mechanic-password>"
$env:DB_SSL_MODE = "REQUIRED"
```
For a local MySQL server without TLS, set `DB_SSL_MODE` to `DISABLED` for that local session. Keep TLS enabled for remote databases.

4. In that same PowerShell window, run:
```powershell
./start-all-mysql.bat
```
The script builds the apps, starts the admin portal first, then starts the customer portal. Both use the same `voltfix_hyd` database. Hibernate is set to validate the schema and will not alter tables automatically.

The demo seed passwords below are for local H2 only. Existing seeded accounts are not reset when password environment variables change; reset their credentials through the admin portal. Hibernate persists app changes to MySQL; refresh the schema/tables in Workbench to view them.

---

## Default Login Accounts (Admin & Hub Portal — `http://localhost:8081`)

| Role | Hub / Scope | Email | Password |
|---|---|---|---|
| **Super Admin** | All Hubs, Services, Rates & Logins | `admin@voltfixhyd.in` | `admin123` |
| **Hub Manager** | Madhapur Hub | `madhapur@voltfixhyd.in` | `hub123` |
| **Hub Manager** | Kukatpally (KPHB) Hub | `kukatpally@voltfixhyd.in` | `hub123` |
| **Hub Manager** | Banjara Hills Hub | `banjarahills@voltfixhyd.in` | `hub123` |
| **Hub Manager** | Secunderabad Hub | `secunderabad@voltfixhyd.in` | `hub123` |
| **Hub Manager** | Dilsukhnagar Hub | `dilsukhnagar@voltfixhyd.in` | `hub123` |
| **Hub Manager** | Uppal Hub | `uppal@voltfixhyd.in` | `hub123` |
| **Mechanic** | Field Jobs (Madhapur) | `ramesh@voltfixhyd.in` | `mech123` |

> When Super Admin creates a **new hub** at `http://localhost:8081/admin/hubs`, the form automatically creates that new hub's **own dedicated login account** too!

## Customer accounts and JWT login

Customers can create an account or log in from **Account** in the customer portal at `http://localhost:8080/#/account`. Sign-up asks for a name, email address or Indian mobile number, and password. No OTP or SMS provider is required. Signing in is required to place a repair booking; hub browsing and booking tracking remain available without a customer account.

Passwords are stored as BCrypt hashes. Successful registration and login return an HS256 signed JWT access token that expires after 12 hours; the browser keeps it for the current tab and sends it with authenticated booking requests. Set `VOLTFIX_JWT_SECRET` to a private value at least 32 bytes long before deployment. The local development default is not intended for a public deployment.

Existing MySQL installations should apply `database/08_customer_accounts.sql` before starting the updated user portal. Fresh installations get this table from `database/schema-mysql.sql`.

---
## Inspecting the Database
The H2 web console is disabled. Use an H2 client against the local `data/voltfixdb` database or a MySQL client for the MySQL profile.

## Current-location booking and live tracking

On the customer portal, choose **Use my location** to rank compatible hubs from the browser's current GPS position. Booking tracking is available with the booking code and the mobile number used for the booking. The customer can opt in to **Share live location**; while the tracking page stays open, the browser sends an update every second and the customer and hub dashboards refresh live. Google Maps links show the route to the selected hub.

Location access requires the customer's permission and a secure browser context (HTTPS, or `localhost`). Customers can share their location with the mechanic assigned to their booking; the customer and mechanic locations refresh every 30 seconds while sharing is on. Only that assigned mechanic receives the customer's live coordinates. The customer can view the assigned mechanic's fresh location in the booking tracker. For hub-service bookings, the status advances to **EN_ROUTE** while the customer is outside a 150 m hub radius and to **IN_PROGRESS** on arrival. For doorstep bookings, hub staff and mechanics continue to control the repair status. Apply `database/04_customer_location_tracking.sql` and `database/07_mechanic_live_location.sql` to existing MySQL databases before starting with the MySQL profile; new installs also get these columns from the schema scripts.
