package com.lodi.selenium.classic.desiredCapabilitiesExamples;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import com.lodi.selenium.classic.Classic;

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
 *
 * <p>Checks that the switch is in the options the driver got and that the page opened. Opens a
 * local page by default; {@code -Dclassic.live=true} opens chercher.tech.
 */
public class firefoxIncognitoExamples {

    public static void main(String[] args) {
        FirefoxOptions firefoxoptions = Classic.firefoxOptions();
        firefoxoptions.addArguments("-private");
        WebDriver driver = new FirefoxDriver(firefoxoptions);
        try {
            driver.get(Classic.page("classic/index.html", "https://chercher.tech"));
            System.out.println(driver.getTitle());
            Classic.check(chromeIncognitoExamples.arguments(firefoxoptions).contains("-private"), "Firefox was started with -private");
            Classic.check(!driver.getTitle().isBlank(), "the page opened: " + driver.getTitle());
        } finally {
            driver.quit();
        }
    }
}
