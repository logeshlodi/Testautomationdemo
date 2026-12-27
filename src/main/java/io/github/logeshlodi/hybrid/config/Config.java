package io.github.logeshlodi.hybrid.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Locale;
import java.util.Properties;

/**
 * One place to read settings, so no class hard-codes a browser, a timeout, a URL or a password.
 *
 * <p>Lookup order (first match wins):
 * <ol>
 *   <li>JVM system property, e.g. {@code -Dbrowser=firefox}</li>
 *   <li>Environment variable, upper case with dots as underscores, e.g. {@code BROWSER=firefox}</li>
 *   <li>{@code config.properties} on the classpath (src/main/resources)</li>
 * </ol>
 *
 * <p>What changed and why: the old {@code Testbase} constructor read the file from
 * {@code D:\Java Workplace\...}, swallowed a missing file with printStackTrace() and then failed
 * later with a NullPointerException. Now the file comes from the classpath, a missing key is
 * an empty string, and CI or a Grid can override anything without editing a file.
 */
public final class Config {

    private static final Properties FILE = load();

    private Config() {
    }

    public static String get(String key) {
        String value = System.getProperty(key);
        if (isBlank(value)) {
            value = System.getenv(key.toUpperCase(Locale.ROOT).replace('.', '_'));
        }
        if (isBlank(value)) {
            value = FILE.getProperty(key);
        }
        return isBlank(value) ? "" : value.trim();
    }

    public static String get(String key, String defaultValue) {
        String value = get(key);
        return value.isEmpty() ? defaultValue : value;
    }

    public static int getInt(String key, int defaultValue) {
        String value = get(key);
        return value.isEmpty() ? defaultValue : Integer.parseInt(value);
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        String value = get(key);
        return value.isEmpty() ? defaultValue : Boolean.parseBoolean(value);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static Properties load() {
        Properties properties = new Properties();
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) {
                properties.load(in);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read config.properties", e);
        }
        return properties;
    }
}
