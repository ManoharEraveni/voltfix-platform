package com.voltfix.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** Converts legacy H2 native enum columns to varchar so new vehicle types can be added safely. */
@Component
public class VehicleTypeSchemaMigration implements ApplicationRunner {

    private final JdbcTemplate jdbcTemplate;
    private final Environment environment;

    public VehicleTypeSchemaMigration(JdbcTemplate jdbcTemplate, Environment environment) {
        this.jdbcTemplate = jdbcTemplate;
        this.environment = environment;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (environment.matchesProfiles("mysql")) return;
        for (String table : new String[]{"REPAIR_SERVICES", "BOOKINGS"}) {
            String dataType = jdbcTemplate.query(
                    "SELECT DATA_TYPE FROM INFORMATION_SCHEMA.COLUMNS " +
                            "WHERE TABLE_SCHEMA = 'PUBLIC' AND TABLE_NAME = ? AND COLUMN_NAME = 'VEHICLE_TYPE'",
                    rs -> rs.next() ? rs.getString(1) : null, table);
            if ("ENUM".equalsIgnoreCase(dataType)) {
                jdbcTemplate.execute("ALTER TABLE " + table + " ALTER COLUMN VEHICLE_TYPE SET DATA TYPE VARCHAR(30)");
            }
        }
    }
}
