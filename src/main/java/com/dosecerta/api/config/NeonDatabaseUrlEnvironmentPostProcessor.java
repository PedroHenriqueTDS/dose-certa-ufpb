package com.dosecerta.api.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.context.config.ConfigDataEnvironmentPostProcessor;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/** Maps Neon's standard PostgreSQL URI into Spring Boot JDBC settings. */
public final class NeonDatabaseUrlEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {

    private static final String DATABASE_URL = "DATABASE_URL";
    private static final String SPRING_DATASOURCE_URL = "SPRING_DATASOURCE_URL";

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        if (hasText(environment.getProperty(SPRING_DATASOURCE_URL))) {
            return;
        }

        String configuredSpringUrl = environment.getProperty("spring.datasource.url");
        if (configuredSpringUrl != null && configuredSpringUrl.startsWith("jdbc:h2:")) {
            return;
        }

        String databaseUrl = environment.getProperty(DATABASE_URL);
        if (!hasText(databaseUrl)) {
            return;
        }

        String normalizedUrl = unwrapQuotes(databaseUrl.trim());
        URI uri;
        try {
            uri = URI.create(normalizedUrl);
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException("DATABASE_URL must be a valid PostgreSQL connection URI");
        }

        if (!("postgresql".equalsIgnoreCase(uri.getScheme()) || "postgres".equalsIgnoreCase(uri.getScheme()))
                || !hasText(uri.getHost()) || !hasText(uri.getPath())) {
            throw new IllegalStateException("DATABASE_URL must use the postgresql:// scheme and include a host and database");
        }

        String rawAuthority = uri.getRawAuthority();
        int credentialsEnd = rawAuthority.lastIndexOf('@');
        String authority = credentialsEnd >= 0 ? rawAuthority.substring(credentialsEnd + 1) : rawAuthority;
        String jdbcUrl = "jdbc:postgresql://" + authority + uri.getRawPath()
                + (uri.getRawQuery() == null ? "" : "?" + uri.getRawQuery());

        Map<String, Object> springProperties = new LinkedHashMap<>();
        springProperties.put("spring.datasource.url", jdbcUrl);

        if (!hasText(environment.getProperty("DB_USERNAME"))
                && !hasText(environment.getProperty("SPRING_DATASOURCE_USERNAME"))) {
            String username = usernameFrom(uri);
            if (hasText(username)) {
                springProperties.put("spring.datasource.username", username);
            }
        }

        if (!hasText(environment.getProperty("DB_PASSWORD"))
                && !hasText(environment.getProperty("SPRING_DATASOURCE_PASSWORD"))) {
            String password = passwordFrom(uri);
            if (password != null) {
                springProperties.put("spring.datasource.password", password);
            }
        }

        environment.getPropertySources().addFirst(new MapPropertySource("neonDatabaseUrl", springProperties));
    }

    @Override
    public int getOrder() {
        return ConfigDataEnvironmentPostProcessor.ORDER + 1;
    }

    private String usernameFrom(URI uri) {
        String[] credentials = credentials(uri);
        return credentials == null ? null : decode(credentials[0]);
    }

    private String passwordFrom(URI uri) {
        String[] credentials = credentials(uri);
        return credentials == null || credentials.length < 2 ? null : decode(credentials[1]);
    }

    private String[] credentials(URI uri) {
        String userInfo = uri.getRawUserInfo();
        return userInfo == null ? null : userInfo.split(":", 2);
    }

    private String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }

    private String unwrapQuotes(String value) {
        if (value.length() >= 2) {
            char first = value.charAt(0);
            char last = value.charAt(value.length() - 1);
            if ((first == '"' && last == '"') || (first == '\'' && last == '\'')) {
                return value.substring(1, value.length() - 1);
            }
        }
        return value;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
