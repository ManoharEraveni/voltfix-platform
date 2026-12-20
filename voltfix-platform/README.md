# VoltFix Hyderabad — Separate Admin/Hub Portal & User Portal Platform

A **real-world, multi-portal Java 17 + Spring Boot 3** EV Repair platform with **one shared persistent database**.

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
- Changes made in **Admin Portal (`:8081`)** — adding a new Hub, editing Hub details, adding a new EV service, editing base repair rates, or setting per-hub custom rates / disabling a service at a specific hub — **appear immediately on User Portal (`:8080`)** on the very next page refresh or estimate request!
- Bookings created by customers on **User Portal (`:8080`)** appear immediately inside **Super Admin (`/admin`)** and the **assigned Hub's own login (`/hub`)** on `:8081`!

---

## How to Run Both Portals (Windows)

### Option A — One-Click (Recommended)
Double-click **`start-all.bat`** inside `voltfix-platform/`. It will build `shared-core` and open two terminal windows:
- **Admin & Hub Portal:** `http://localhost:8081`
- **User Portal (Customers):** `http://localhost:8080`

### Option B — Manual Commands
```powershell
cd voltfix-platform
mvn -pl shared-core install -DskipTests

# Terminal 1 (Admin & Hub Portal)
mvn -pl admin-portal spring-boot:run

# Terminal 2 (User Portal)
mvn -pl user-portal spring-boot:run
```

### Switch to MySQL (Production)
1. Create the DB using `database/schema-mysql.sql`.
2. Start both portals with the `mysql` profile:
```powershell
mvn -pl admin-portal spring-boot:run -Dspring-boot.run.profiles=mysql
mvn -pl user-portal spring-boot:run -Dspring-boot.run.profiles=mysql
```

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

---

## Inspecting the Database
While `admin-portal` is running, open **`http://localhost:8081/h2-console`** to view all tables (`BRANCHES`, `USERS`, `REPAIR_SERVICES`, `HUB_SERVICE_OFFERINGS`, `BOOKINGS`, `BOOKING_ITEMS`).
