package com.tenforce.assessment.core;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Loads shared test settings and optional machine-local overrides. */
public final class TestConfig {
    private static final Path LOCAL_CONFIG_PATH = Path.of("test-config.local.properties");

    private final Properties properties;

    private TestConfig(Properties properties) {
        this.properties = properties;
    }

    public static TestConfig load() {
        Properties properties = new Properties();
        try (InputStream defaults = TestConfig.class.getResourceAsStream("/test-config.properties")) {
            if (defaults == null) {
                throw new IllegalStateException("Missing src/test/resources/test-config.properties.");
            }
            properties.load(defaults);

            if (Files.isRegularFile(LOCAL_CONFIG_PATH)) {
                try (InputStream local = Files.newInputStream(LOCAL_CONFIG_PATH)) {
                    properties.load(local);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not load test configuration.", e);
        }

        overrideFromEnvironment(properties, "username", "TENFORCE_USERNAME");
        overrideFromEnvironment(properties, "password", "TENFORCE_PASSWORD");
        return new TestConfig(properties);
    }

    public String applicationUrl() {
        return requiredProperty("application.url");
    }

    public String incidentTitleFilter() {
        return requiredProperty("incident.title.filter");
    }

    public String username() {
        return requiredProperty("username");
    }

    public String password() {
        return requiredProperty("password");
    }

    private String requiredProperty(String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Set '" + key + "' in the test configuration or its local override.");
        }
        return value;
    }

    private static void overrideFromEnvironment(Properties properties, String property, String environmentVariable) {
        String value = System.getenv(environmentVariable);
        if (value != null && !value.isBlank()) {
            properties.setProperty(property, value);
        }
    }
}
