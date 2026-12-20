# VoltFix Hyderabad — Database Design & ER Diagram

One central database (`voltfix_hyd`) powers **both** the **Admin & Hub Portal (`:8081`)** and the **User Portal (`:8080`)**.

```mermaid
erDiagram
    BRANCHES ||--o{ USERS : "employs (HUB_MANAGER / MECHANIC)"
    BRANCHES ||--o{ HUB_SERVICE_OFFERINGS : "configures"
    REPAIR_SERVICES ||--o{ HUB_SERVICE_OFFERINGS : "offered_at"
    BRANCHES ||--o{ BOOKINGS : "handles"
    USERS ||--o{ BOOKINGS : "assigned_mechanic"
    BOOKINGS ||--|{ BOOKING_ITEMS : "contains"
    REPAIR_SERVICES ||--o{ BOOKING_ITEMS : "referenced_by"

    BRANCHES {
        bigint id PK
        varchar code UK
        varchar name
        varchar area
        varchar address
        varchar pincode
        varchar phone
        varchar whatsapp_number
        double latitude
        double longitude
        varchar open_hours
        boolean active
        timestamp created_at
    }

    USERS {
        bigint id PK
        varchar full_name
        varchar email UK
        varchar phone
        varchar password_hash
        varchar role "ADMIN | HUB_MANAGER | MECHANIC"
        varchar specialization
        boolean available
        boolean active
        bigint branch_id FK
        timestamp created_at
    }

    REPAIR_SERVICES {
        bigint id PK
        varchar code UK
        varchar name
        varchar description
        varchar category
        varchar vehicle_type
        decimal base_price
        int estimated_minutes
        int warranty_days
        boolean doorstep_eligible
        boolean active
    }

    HUB_SERVICE_OFFERINGS {
        bigint id PK
        bigint branch_id FK
        bigint service_id FK
        decimal custom_price "NULL = use global base_price"
        boolean available "FALSE = hidden at this hub"
        timestamp updated_at
    }

    BOOKINGS {
        bigint id PK
        varchar booking_code UK
        varchar customer_name
        varchar customer_phone
        varchar vehicle_type
        varchar vehicle_brand_model
        varchar service_mode "DOORSTEP | BRANCH"
        varchar urgency_level "STANDARD | EXPRESS"
        varchar area_name
        varchar address_line
        decimal distance_km
        date preferred_date
        varchar preferred_slot
        decimal service_subtotal
        decimal doorstep_charge
        decimal express_charge
        decimal extra_parts_charge
        decimal gst_amount
        decimal total_amount
        varchar status
        varchar payment_status
        bigint branch_id FK
        bigint assigned_mechanic_id FK
        timestamp created_at
    }

    BOOKING_ITEMS {
        bigint id PK
        bigint booking_id FK
        bigint service_id FK
        varchar service_name
        decimal unit_price "Snapshot at booking time"
        int warranty_days
    }
```

## Setup Order (MySQL 8+)

1. Run [01_create_database_and_tables.sql](01_create_database_and_tables.sql) — creates `voltfix_hyd`, all 6 tables, constraints, indexes, and 2 views (`v_hub_effective_rates`, `v_hub_booking_summary`).
2. Run [02_seed_initial_data.sql](02_seed_initial_data.sql) — inserts 6 Hyderabad hubs, 14 EV repair services, and 1 sample hub custom rate.
3. Launch both portals using **`start-with-mysql.bat`** (at the platform root) — `DataSeeder.java` automatically inserts BCrypt-hashed logins for Super Admin, all 6 Hub Managers, and 4 Mechanics without duplicating any existing hubs/services.
4. Explore [03_useful_admin_queries.sql](03_useful_admin_queries.sql) for ready-made reports and updates.
