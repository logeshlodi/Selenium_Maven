package io.github.logeshlodi.selenium.support;

/**
 * Reads a setting from a system property ({@code -Dbrowser=firefox}) first, then an
 * environment variable ({@code BROWSER=firefox}), then a default.
 *
 * <p>This order is the usual one in enterprise frameworks: the command line wins for a single
 * run, the environment suits CI servers and containers, and the default works on a laptop.
 * Secrets such as cloud access keys belong in environment variables or the CI secret store,
 * never in the code or a committed file.
 */
public final class Settings {

    private Settings() {
    }

    public static String get(String property, String envVar, String fallback) {
        String value = System.getProperty(property);
        if (value == null || value.isBlank()) {
            value = System.getenv(envVar);
        }
        return (value == null || value.isBlank()) ? fallback : value.strip();
    }
}
