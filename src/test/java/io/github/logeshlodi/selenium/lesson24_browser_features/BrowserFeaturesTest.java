package io.github.logeshlodi.selenium.lesson24_browser_features;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.PrintsPage;
import org.openqa.selenium.UnsupportedCommandException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chromium.ChromiumDriver;
import org.openqa.selenium.chromium.ChromiumNetworkConditions;
import org.openqa.selenium.chromium.HasNetworkConditions;
import org.openqa.selenium.print.PrintOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.virtualauthenticator.HasVirtualAuthenticator;
import org.openqa.selenium.virtualauthenticator.VirtualAuthenticator;
import org.openqa.selenium.virtualauthenticator.VirtualAuthenticatorOptions;
import org.opentest4j.TestAbortedException;

import io.github.logeshlodi.selenium.support.BrowserTest;
import io.github.logeshlodi.selenium.support.PracticeSite;

/**
 * Topic 24: what Selenium 4 can do besides clicking and typing.
 *
 * <ul>
 *   <li><b>Print to PDF</b> ({@link PrintsPage}, a W3C command): check that an invoice or a ticket
 *       prints, without a printer.</li>
 *   <li><b>Network conditions</b> ({@link HasNetworkConditions}, Chrome and Edge): switch the
 *       network off and check the page's offline message, the error path users meet on a train.</li>
 *   <li><b>Virtual authenticator</b> ({@link HasVirtualAuthenticator}, Chrome and Edge): a pretend
 *       security key, so a test can sign up with a passkey (WebAuthn) without a fingerprint or a phone.</li>
 * </ul>
 * A feature the browser does not offer skips the test (an "aborted" test in the report) instead of
 * failing it, so the same suite runs on every browser.
 */
@BrowserTest
@DisplayName("Topic 24: browser features")
class BrowserFeaturesTest {

    @Test
    @DisplayName("print the page to a PDF")
    void printToPdf(WebDriver driver, PracticeSite site) {
        driver.get(site.url("browser-features.html"));
        PrintOptions options = new PrintOptions();
        options.setOrientation(PrintOptions.Orientation.LANDSCAPE);
        options.setBackground(true);

        String base64;
        try {
            base64 = ((PrintsPage) driver).print(options).getContent();
        } catch (UnsupportedCommandException e) {
            throw new TestAbortedException("this browser cannot print here: " + e.getRawMessage());
        }

        byte[] pdf = Base64.getDecoder().decode(base64);
        // Every PDF file starts with "%PDF-".
        assertThat(new String(pdf, 0, 5, StandardCharsets.US_ASCII)).isEqualTo("%PDF-");
        assertThat(pdf.length).isGreaterThan(1000);
    }

    @Test
    @DisplayName("offline, the page shows its offline message; online again, it loads")
    void offlineAndBack(WebDriver driver, PracticeSite site) {
        assumeTrue(driver instanceof HasNetworkConditions, "network conditions are a Chrome and Edge feature");
        HasNetworkConditions network = (HasNetworkConditions) driver;
        driver.get(site.url("browser-features.html"));
        WebElement status = driver.findElement(By.id("network-status"));

        ChromiumNetworkConditions offline = new ChromiumNetworkConditions();
        offline.setOffline(true);
        network.setNetworkConditions(offline);
        driver.findElement(By.id("load")).click();
        wait(driver).until(ExpectedConditions.textToBePresentInElement(status, "offline"));

        network.deleteNetworkConditions();
        driver.findElement(By.id("load")).click();
        wait(driver).until(ExpectedConditions.textToBePresentInElement(status, "Loaded 2 products"));
        assertThat(driver.findElements(By.cssSelector("#products li"))).hasSize(2);
    }

    @Test
    @DisplayName("sign up with a passkey through a virtual authenticator")
    void passkeySignUp(WebDriver driver, PracticeSite site) {
        // Firefox accepts the command, but its WebAuthn prompt never answers from a virtual authenticator yet.
        assumeTrue(driver instanceof ChromiumDriver, "the virtual authenticator answers WebAuthn in Chrome and Edge");
        VirtualAuthenticator authenticator;
        try {
            authenticator = ((HasVirtualAuthenticator) driver).addVirtualAuthenticator(new VirtualAuthenticatorOptions()
                    .setProtocol(VirtualAuthenticatorOptions.Protocol.CTAP2)
                    .setTransport(VirtualAuthenticatorOptions.Transport.INTERNAL)
                    .setHasResidentKey(true)
                    .setHasUserVerification(true)
                    .setIsUserVerified(true));
        } catch (UnsupportedCommandException e) {
            throw new TestAbortedException("this browser has no virtual authenticator: " + e.getRawMessage());
        }
        try {
            // WebAuthn does not accept an IP address as the site's identity, so open the page as localhost.
            openAsLocalhost(driver, site);
            WebElement status = driver.findElement(By.id("passkey-status"));

            driver.findElement(By.id("passkey")).click();

            wait(driver).until(ExpectedConditions.textToBePresentInElement(status, "Passkey"));
            assertThat(status.getText()).isEqualTo("Passkey created: public-key");
            assertThat(authenticator.getCredentials()).hasSize(1);
            assertThat(authenticator.getCredentials().getFirst().isResidentCredential()).isTrue();
        } finally {
            ((HasVirtualAuthenticator) driver).removeVirtualAuthenticator(authenticator);
        }
    }

    private static void openAsLocalhost(WebDriver driver, PracticeSite site) {
        try {
            driver.get(site.localhostUrl("browser-features.html"));
            driver.findElement(By.id("passkey"));
        } catch (WebDriverException e) {
            throw new TestAbortedException("could not open the page as localhost here: " + e.getRawMessage());
        }
    }

    private static WebDriverWait wait(WebDriver driver) {
        return new WebDriverWait(driver, Duration.ofSeconds(10));
    }
}
