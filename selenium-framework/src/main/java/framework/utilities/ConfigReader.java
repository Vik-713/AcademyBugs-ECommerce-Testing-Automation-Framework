package framework.utilities;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Loads framework configuration from config.properties and resolves system property overrides.
 */
public final class ConfigReader {

    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream input = ConfigReader.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input == null) {
                throw new IllegalStateException("Could not find config.properties on the classpath.");
            }
            PROPERTIES.load(input);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load config.properties", e);
        }
    }

    private ConfigReader() {
    }

    public static String get(String key) {
        String sysProp = System.getProperty(key);
        if (sysProp != null && !sysProp.isBlank()) {
            return sysProp.trim();
        }
        String value = PROPERTIES.getProperty(key);
        if (value == null) {
            throw new IllegalArgumentException("Missing configuration key: " + key);
        }
        return value.trim();
    }

    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }

    /**
     * Resolves a project-relative path cleanly whether tests are launched from
     * selenium-framework/ or from the repository root directory.
     */
    public static Path resolveFrameworkPath(String relativeFromModule) {
        Path moduleBase = Paths.get("").toAbsolutePath().normalize();
        if (Files.isDirectory(moduleBase.resolve("selenium-framework"))) {
            moduleBase = moduleBase.resolve("selenium-framework");
        }
        return moduleBase.resolve(relativeFromModule).normalize();
    }
}
