package com.voltfix.admin;

import com.voltfix.config.DatabasePathInitializer;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.voltfix")
@EntityScan(basePackages = "com.voltfix.entity")
@EnableJpaRepositories(basePackages = "com.voltfix.repository")
public class AdminPortalApplication {
    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(AdminPortalApplication.class);
        app.addInitializers(new DatabasePathInitializer());
        app.run(args);
    }
}
