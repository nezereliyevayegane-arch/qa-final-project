
package config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigReader {

    private static final Logger log =
            LogManager.getLogger(ConfigReader.class);

    private static final Properties properties = new Properties();

    static {
        try (InputStream inputStream =
                     ConfigReader.class.getClassLoader()
                             .getResourceAsStream("application.properties")) {

            if (inputStream == null) {
                throw new RuntimeException(
                        "application.properties file not found!"
                );
            }

            properties.load(inputStream);
            log.info("Configuration file loaded successfully.");

        } catch (IOException e) {
            log.error("Error reading configuration file", e);
            throw new RuntimeException(e);
        }
    }

    public static String get(String key) {

        String value = properties.getProperty(key);

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Configuration key is missing or empty: " + key
            );
        }

        return value.trim();
    }
}
