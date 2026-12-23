package com.lodi.selenium.classic.desiredCapabilitiesExamples;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

/**
 * Start Firefox in private browsing. Topic 1 (browser options).
 *
 * <p>Two ways: the command-line switch {@code -private} (used here; the laptop used
 * {@code -private-window}, which opens an extra private window next to a normal one), or a
 * {@code FirefoxProfile} preference:
 * <pre>
 * FirefoxProfile profile = new FirefoxProfile();
 * profile.setPreference("browser.privatebrowsing.autostart", true);
 * options.setProfile(profile);
 * </pre>
 * The laptop's commented profile pointed to a folder in the user's AppData; a profile copied from
 * a real user also brings their bookmarks, extensions and saved logins, so a new profile is safer.
 */
public class firefoxIncognitoExamples {

    public static void main(String[] args) {
        FirefoxOptions firefoxoptions = new FirefoxOptions();
        firefoxoptions.addArguments("-private");

        WebDriver driver = new FirefoxDriver(firefoxoptions);
        try {
            driver.get("https://chercher.tech");
            System.out.println(driver.getTitle());
        } finally {
            driver.quit();
        }
    }
}
