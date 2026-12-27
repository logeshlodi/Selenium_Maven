package io.github.logeshlodi.selenium.lesson20_remote_grid;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.net.URI;
import java.net.URL;
import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.LocalFileDetector;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.github.logeshlodi.selenium.support.Settings;

/**
 * Topic 20: running the browser on a remote Selenium Grid instead of this machine.
 *
 * <p>A Grid has a hub that receives sessions and nodes that run browsers. Teams use it to run
 * many browsers in parallel, on operating systems they don't have locally, or in Docker.
 * Cloud services (BrowserStack, Sauce Labs, LambdaTest) are Grids too.
 * <ul>
 *   <li>The Grid address comes from {@code SELENIUM_REMOTE_URL} (environment variable) or
 *       {@code -Dselenium.remote.url}, so the same test runs on a local Docker Grid, a company
 *       Grid or a cloud provider. No address or access key is in the code.</li>
 *   <li>Browser options classes describe the browser. Cloud vendors take their extra settings
 *       under a prefixed key, such as {@code "bstack:options"} or {@code "LT:Options"}.</li>
 *   <li>Without a Grid address the test is <em>skipped</em> by an assumption, not failed, so
 *       {@code ./mvnw verify} stays green on a laptop.</li>
 *   <li>The browser runs on another machine, so it opens a public page (Selenium's own test
 *       form): it cannot reach the practice site on this machine's 127.0.0.1.</li>
 * </ul>
 *
 * <p>Try it with the docker-compose.yml next to the pom:
 * <pre>
 * docker compose up -d
 * SELENIUM_REMOTE_URL=http://localhost:4444 ./mvnw test -Dgroups=remote
 * docker compose down
 * </pre>
 */
@Tag("remote")
class RemoteGridTest {

    private static final Logger LOG = LoggerFactory.getLogger(RemoteGridTest.class);
    private static final String PAGE = "https://www.selenium.dev/selenium/web/web-form.html";

    private RemoteWebDriver driver;

    @BeforeEach
    void startRemoteBrowser() throws Exception {
        String hub = setting("selenium.remote.url", "SELENIUM_REMOTE_URL", "");
        assumeTrue(!hub.isBlank(), "Set SELENIUM_REMOTE_URL to run this test on a Selenium Grid");

        URL hubUrl = URI.create(hub).toURL();
        Capabilities options = optionsFor(setting("browser", "BROWSER", "chrome"));
        LOG.info("Starting {} on {}", options.getBrowserName(), hubUrl.getHost());
        driver = new RemoteWebDriver(hubUrl, options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        // Uploads (topic 13) on a Grid: send the local file to the node first.
        driver.setFileDetector(new LocalFileDetector());
    }

    @Test
    @DisplayName("opens a page in a remote browser and reads its title")
    void readsTitleRemotely() {
        driver.get(PAGE);
        assertEquals("Web form", driver.getTitle());
    }

    @AfterEach
    void quitRemoteBrowser() {
        if (driver != null) {
            // quit() ends the Grid session; without it the slot stays busy until it times out.
            driver.quit();
        }
    }

    static Capabilities optionsFor(String browser) {
        return switch (browser.toLowerCase(java.util.Locale.ROOT)) {
            case "chrome" -> new ChromeOptions();
            case "firefox" -> new FirefoxOptions();
            case "edge" -> new EdgeOptions();
            default -> throw new IllegalArgumentException(
                    "Unknown browser '" + browser + "'. Use chrome, firefox or edge.");
        };
    }

    private static String setting(String property, String envVar, String fallback) {
        return Settings.get(property, envVar, fallback);
    }
}
