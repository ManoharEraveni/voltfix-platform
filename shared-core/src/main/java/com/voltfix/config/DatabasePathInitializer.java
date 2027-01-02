package com.voltfix.config;

import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

/**
 * Ensures BOTH admin-portal (port 8081) and user-portal (port 8080) always connect to the
 * exact same persistent H2 database file (data/voltfixdb) using H2 AUTO_SERVER=TRUE mode,
 * regardless of which directory or IDE started the app.
 * Skipped automatically when the 'mysql' profile is active or DB_URL is set.
 */
public class DatabasePathInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    @Override
    public void initialize(ConfigurableApplicationContext context) {
        ConfigurableEnvironment env = context.getEnvironment();
        if (env.matchesProfiles("mysql")) {
            return;
        }
        String explicitUrl = System.getenv("DB_URL");
        if (explicitUrl != null && !explicitUrl.isBlank()) {
            env.getPropertySources().addFirst(new MapPropertySource("voltfixDbOverride",
                    Map.of("spring.datasource.url", explicitUrl)));
            return;
        }

        Path rootDir = resolvePlatformRoot();
        Path dbFile = rootDir.resolve("data").resolve("voltfixdb").toAbsolutePath().normalize();
        try {
            Files.createDirectories(dbFile.getParent());
        } catch (Exception ignored) {
        }

        String jdbcUrl = "jdbc:h2:file:" + dbFile.toString().replace("\\", "/") + ";AUTO_SERVER=TRUE;DB_CLOSE_DELAY=-1";
        env.getPropertySources().addFirst(new MapPropertySource("voltfixSharedH2",
                Map.of("spring.datasource.url", jdbcUrl)));
    }

    private Path resolvePlatformRoot() {
        Path cwd = Paths.get("").toAbsolutePath().normalize();
        if (Files.isDirectory(cwd.resolve("shared-core")) && Files.isDirectory(cwd.resolve("admin-portal"))) {
            return cwd;
        }
        Path parent = cwd.getParent();
        if (parent != null && Files.isDirectory(parent.resolve("shared-core")) && Files.isDirectory(parent.resolve("admin-portal"))) {
            return parent;
        }
        return cwd;
    }
}
