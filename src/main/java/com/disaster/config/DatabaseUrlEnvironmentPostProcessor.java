package com.disaster.config;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

/**
 * Accepts a managed-database connection string such as Render's or Neon's
 * {@code postgresql://user:pass@host:5432/dbname} and turns it into the
 * JDBC settings Spring Boot needs. A plain {@code jdbc:} URL is left alone.
 */
public class DatabaseUrlEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        String raw = environment.getProperty("RRQ_DB_URL");
        if (raw == null || raw.isBlank()) {
            raw = environment.getProperty("DATABASE_URL");
        }
        if (raw == null || raw.isBlank()) {
            raw = environment.getProperty("POSTGRES_URL");
        }
        if (raw == null || raw.isBlank() || raw.startsWith("jdbc:")) {
            return;
        }
        if (!raw.startsWith("postgres://") && !raw.startsWith("postgresql://")) {
            return;
        }
        try {
            URI uri = URI.create(raw);
            int port = uri.getPort() < 0 ? 5432 : uri.getPort();
            String jdbc = "jdbc:postgresql://" + uri.getHost() + ":" + port + uri.getPath();
            if (uri.getQuery() != null && !uri.getQuery().isBlank()) {
                jdbc = jdbc + "?" + uri.getQuery();
            }

            Map<String, Object> values = new HashMap<>();
            values.put("spring.datasource.url", jdbc);
            String userInfo = uri.getUserInfo();
            if (userInfo != null && !userInfo.isBlank()) {
                String[] parts = userInfo.split(":", 2);
                values.put("spring.datasource.username", URLDecoder.decode(parts[0], StandardCharsets.UTF_8));
                if (parts.length > 1) {
                    values.put("spring.datasource.password", URLDecoder.decode(parts[1], StandardCharsets.UTF_8));
                }
            }
            environment.getPropertySources().addFirst(new MapPropertySource("managedDatabaseUrl", values));
        } catch (RuntimeException ex) {
            System.getLogger(DatabaseUrlEnvironmentPostProcessor.class.getName())
                    .log(System.Logger.Level.WARNING, "Could not read the managed database URL: " + ex.getMessage());
        }
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }
}
