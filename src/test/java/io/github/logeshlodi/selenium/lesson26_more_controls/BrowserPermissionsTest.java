package io.github.logeshlodi.selenium.lesson26_more_controls;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.UsernameAndPassword;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.bidi.module.Network;
import org.openqa.selenium.bidi.network.AddInterceptParameters;
import org.openqa.selenium.bidi.network.InterceptPhase;
import org.openqa.selenium.chromium.ChromiumDriver;
import org.openqa.selenium.chromium.ChromiumOptions;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.AbstractDriverOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.support.Browser;
import io.github.logeshlodi.selenium.support.PracticeSite;

/**
 * Topic 26: the questions the browser asks, not the page. An HTTP login box, "Know your
 * location?" and "Show notifications?" are drawn by the browser, so Selenium cannot click them.
 * Answer them before they are asked instead:
 * <ul>
 *   <li>HTTP Basic login: {@code HasAuthentication} answers the login box in Chrome and Edge;
 *       WebDriver BiDi's network module does it in Firefox (classic
 *       {@code HttpBasicAuthenticationExample} shows more ways).</li>
 *   <li>Location: Chrome and Edge take it through the DevTools protocol
 *       ({@code Emulation.setGeolocationOverride}); Firefox through preferences.</li>
 *   <li>Notifications: a preference in each browser that allows or blocks them.</li>
 * </ul>
 * Each test starts its own browser, because these settings must be in place when it starts.
 * The location and the login are practice values; nothing real is read.
 */
@Tag("ui")
@DisplayName("Topic 26: the browser's own questions")
class BrowserPermissionsTest {

    private static final double LATITUDE = 13.0827;
    private static final double LONGITUDE = 80.2707;

    private PracticeSite site;
    private WebDriver driver;

    @BeforeEach
    void startSite() {
        site = PracticeSite.start();
    }

    @AfterEach
    void stop() {
        if (driver != null) {
            driver.quit();
        }
        site.close();
    }

    @Test
    @DisplayName("an HTTP Basic login: HasAuthentication in Chrome and Edge, WebDriver BiDi in Firefox")
    void basicAuthentication() throws Exception {
        Browser browser = Browser.configured();
        AbstractDriverOptions<?> options = browser.options(Browser.headless());
        if (options instanceof FirefoxOptions firefox) {
            firefox.enableBiDi();
        }
        driver = browser.start(options);

        if (driver instanceof ChromiumDriver chromium) {
            // Chrome and Edge: Selenium answers every login box of the matching sites (DevTools underneath)
            chromium.register(uri -> uri.getHost().equals("127.0.0.1"), UsernameAndPassword.of("admin", "admin"));
            openBasicAuthPage();
        } else {
            // Firefox: the W3C way. Stop each request that gets a login challenge and answer it.
            // (Chrome's BiDi does not answer the challenge this way yet, December 2026.)
            try (Network network = new Network(driver)) {
                network.addIntercept(new AddInterceptParameters(InterceptPhase.AUTH_REQUIRED));
                network.onAuthRequired(response -> network.continueWithAuth(
                        response.getRequest().getRequestId(), new UsernameAndPassword("admin", "admin")));
                openBasicAuthPage();
            }
        }
    }

    private void openBasicAuthPage() {
        driver.get(site.url("basic_auth"));
        assertThat(driver.findElement(By.tagName("p")).getText())
                .isEqualTo("Congratulations! You must have the proper credentials.");
    }

    @Test
    @DisplayName("pretend to be in Chennai: the page reads the location we set")
    void geolocation() {
        Browser browser = Browser.configured();
        AbstractDriverOptions<?> options = browser.options(Browser.headless());
        if (options instanceof FirefoxOptions firefox) {
            // Firefox: a fixed answer from the location service, and the permission question answered "allow"
            firefox.addPreference("geo.provider.network.url", "data:application/json,{\"location\":{\"lat\":"
                    + LATITUDE + ",\"lng\":" + LONGITUDE + "},\"accuracy\":100.0}");
            firefox.addPreference("geo.provider.use_geoclue", false);
            firefox.addPreference("geo.provider.testing", true);
            firefox.addPreference("geo.prompt.testing", true);
            firefox.addPreference("geo.prompt.testing.allow", true);
            firefox.addPreference("permissions.default.geo", 1);
        }
        driver = browser.start(options);
        String page = site.url("browser-permissions.html");
        if (driver instanceof ChromiumDriver chromium) {
            // Chrome and Edge: allow the site, then set the place, through the DevTools protocol
            URI address = URI.create(page);
            chromium.executeCdpCommand("Browser.grantPermissions", Map.of(
                    "origin", address.getScheme() + "://" + address.getAuthority(), "permissions", List.of("geolocation")));
            chromium.executeCdpCommand("Emulation.setGeolocationOverride",
                    Map.of("latitude", LATITUDE, "longitude", LONGITUDE, "accuracy", 100));
        }

        driver.get(page);
        driver.findElement(By.id("where")).click();
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(ExpectedConditions.or(
                ExpectedConditions.textMatches(By.id("latitude"), java.util.regex.Pattern.compile("\\d")),
                ExpectedConditions.visibilityOfElementLocated(By.id("location-error"))));

        assertThat(driver.findElement(By.id("location-error")).getText()).isEmpty();
        assertThat(Double.parseDouble(driver.findElement(By.id("latitude")).getText())).isCloseTo(LATITUDE, org.assertj.core.data.Offset.offset(0.0001));
        assertThat(Double.parseDouble(driver.findElement(By.id("longitude")).getText())).isCloseTo(LONGITUDE, org.assertj.core.data.Offset.offset(0.0001));
    }

    @Test
    @DisplayName("notifications blocked: the page is told 'denied'")
    void notificationsBlocked() {
        driver = startWithNotifications(false);
        driver.get(site.url("browser-permissions.html"));
        assertThat(driver.findElement(By.id("notifications")).getText()).isEqualTo("denied");
    }

    @Test
    @DisplayName("notifications allowed: the page is told 'granted', and asking again answers at once")
    void notificationsAllowed() {
        driver = startWithNotifications(true);
        driver.get(site.url("browser-permissions.html"));
        assertThat(driver.findElement(By.id("notifications")).getText()).isEqualTo("granted");

        Object answer = ((JavascriptExecutor) driver).executeAsyncScript(
                "const done = arguments[arguments.length - 1]; Notification.requestPermission().then(done);");
        assertThat(answer).isEqualTo("granted");
    }

    private static WebDriver startWithNotifications(boolean allow) {
        Browser browser = Browser.configured();
        AbstractDriverOptions<?> options = browser.options(Browser.headless());
        if (options instanceof ChromiumOptions<?> chromium) {
            // 1 allows, 2 blocks: the same setting as chrome://settings/content/notifications
            chromium.setExperimentalOption("prefs", Map.of("profile.default_content_setting_values.notifications", allow ? 1 : 2));
        } else if (options instanceof FirefoxOptions firefox) {
            firefox.addPreference("permissions.default.desktop-notification", allow ? 1 : 2);
        }
        return browser.start(options);
    }
}
