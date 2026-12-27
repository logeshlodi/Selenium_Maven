package io.github.logeshlodi.selenium.classic.javascript;

import java.time.Duration;
import java.util.Locale;

import org.openqa.selenium.JavascriptException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.SessionNotCreatedException;
import org.openqa.selenium.safari.SafariDriver;
import org.openqa.selenium.safari.SafariOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Safari's certificate warning, two ways. Topic 9 (JavaScript); the options way for Chrome, Edge
 * and Firefox is in {@code advanced.UntrustedCertificate*Example}.
 *
 * <ol>
 *   <li>The laptop way: click through Safari's warning page with its own JavaScript,
 *       {@code CertificateWarningController.visitInsecureWebsiteWithTemporaryBypass()}. Newer
 *       Safari versions no longer have that function on the warning page (CI's Safari 27 throws
 *       {@code JavascriptException: Can't find variable: CertificateWarningController}).</li>
 *   <li>The Selenium 4 way, used when way 1 fails: {@code SafariOptions.setAcceptInsecureCerts(true)},
 *       the same capability as for the other browsers.</li>
 * </ol>
 *
 * <p>Safari runs only on macOS (turn on "Allow Remote Automation" in Safari's Develop menu once,
 * or run {@code safaridriver --enable}). On other systems the program prints
 * "Skipped: needs Safari" and stops. By default it opens a local page with a self-signed
 * certificate ({@link Classic#selfSignedPage()}), the stand-in for badssl.com, and checks that the
 * page itself is shown; {@code -Dclassic.live=true} opens revoked.badssl.com. CI runs it on macOS
 * in a separate job that does not block the PR, because Safari's warning page is not a documented
 * interface and changes between versions.
 *
 * <p>Dec 2026: safaridriver allows one session at a time, and right after way 1's
 * {@code quit()} it sometimes still holds the old one, so way 2's {@code new SafariDriver()} failed
 * with "Driver server process died prematurely". {@link #startSafari} now waits a moment and tries
 * again (three tries in all).
 */
public class SafariCertificateWarningExample {

    public static void main(String[] args) {
        if (!System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("mac")) {
            Classic.skip("Safari, which runs only on macOS");
            return;
        }
        String page = Classic.live() ? "https://revoked.badssl.com" : Classic.selfSignedPage();
        String expectedTitle = Classic.live() ? "revoked.badssl.com" : Classic.SELF_SIGNED_TITLE;

        // Way 1: the laptop's JavaScript on Safari's warning page
        boolean wayOneWorked = false;
        WebDriver driver = startSafari(new SafariOptions());
        try {
            driver.get(page);
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("CertificateWarningController.visitInsecureWebsiteWithTemporaryBypass()");
            wayOneWorked = waitForTitle(driver, expectedTitle);
            System.out.println("Way 1, the page title is : " + driver.getTitle());
        } catch (JavascriptException e) {
            System.out.println("Way 1 does not work in this Safari: " + e.getRawMessage());
        } finally {
            driver.quit();
        }
        if (wayOneWorked) {
            Classic.check(true, "Safari shows the page after the JavaScript bypass");
            return;
        }

        // Way 2: Selenium 4's acceptInsecureCerts
        SafariOptions options = new SafariOptions();
        options.setAcceptInsecureCerts(true);
        driver = startSafari(options);
        try {
            driver.get(page);
            boolean shown = waitForTitle(driver, expectedTitle);
            System.out.println("Way 2, the page title is : " + driver.getTitle());
            Classic.check(shown, "Safari shows the page with acceptInsecureCerts=true");
        } finally {
            driver.quit();
        }
    }

    /** A new Safari session; tries again after a pause while safaridriver is still closing the last one. */
    private static WebDriver startSafari(SafariOptions options) {
        for (int attempt = 1; ; attempt++) {
            try {
                return new SafariDriver(options);
            } catch (SessionNotCreatedException e) {
                if (attempt == 3) {
                    throw e;
                }
                System.out.println("Safari did not start (" + attempt + " of 3), trying again in 3 seconds");
                try {
                    Thread.sleep(3000);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw e;
                }
            }
        }
    }

    private static boolean waitForTitle(WebDriver driver, String title) {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(10)).until(webDriver -> title.equals(webDriver.getTitle()));
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }
}
