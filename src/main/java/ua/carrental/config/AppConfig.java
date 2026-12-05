package ua.carrental.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.Properties;

public class AppConfig {

    private final Properties properties;

    public AppConfig(Properties properties) {
        this.properties = new Properties();
        this.properties.putAll(properties);
    }

    public static AppConfig load() throws IOException {
        Properties properties = new Properties();

        try (InputStream input = AppConfig.class
                .getResourceAsStream("/app.properties")) {

            if (input == null) {
                throw new IOException(
                        "Configuration resource not found");
            }

            properties.load(input);
        }

        return new AppConfig(properties);
    }

    public String get(String key) {
        String value = properties.getProperty(key);

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Missing configuration key: " + key);
        }

        return value;
    }

    public Path getPath(String key) {
        return Path.of(get(key));
    }
}