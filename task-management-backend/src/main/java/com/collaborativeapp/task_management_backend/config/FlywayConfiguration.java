package com.collaborativeapp.task_management_backend.config;

import org.flywaydb.core.Flyway;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource; // Use javax.sql.DataSource

@Configuration
public class FlywayConfiguration {

    @Bean
    public Flyway flyway(DataSource dataSource) {
        return Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:db/migration") // Ensure this matches your folder structure
                .load();
    }

    /*
    @Bean
    public org.springframework.beans.factory.InitializingBean migrateOnStart(Flyway flyway) {
        return () -> {
            // Explicitly trigger the migration when this bean is initialized
            flyway.migrate();
        };
    }
    */
}