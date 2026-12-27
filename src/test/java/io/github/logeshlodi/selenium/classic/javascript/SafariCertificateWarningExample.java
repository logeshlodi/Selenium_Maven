package com.lodi.selenium.classic.javascriptExecutorExamples;

import java.time.Duration;
import java.util.Locale;

import org.openqa.selenium.JavascriptException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.safari.SafariDriver;
import org.openqa.selenium.safari.SafariOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.lodi.selenium.classic.Classic;

/**
 * Safari's certificate warning, two ways. Topic 9 (JavaScript); the options way for Chrome, Edge
 * and Firefox is in {@code advanceSeleniumExamples.handleUntrustedSSL_*}.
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
 */
public class handleSSLExamples {

    public static void main(String[] args) {
        if (!System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("mac")) {
            Classic.skip("Safari, which runs only on macOS");
            return;
        }
        String page = Classic.live() ? "https://revoked.badssl.com" : Classic.selfSignedPage();
        String expectedTitle = Classic.live() ? "revoked.badssl.com" : Classic.SELF_SIGNED_TITLE;

        // Way 1: the laptop's JavaScript on Safari's warning page
        boolean way1 = false;
        WebDriver driver = new SafariDriver();
        try {
            driver.get(page);
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("CertificateWarningController.visitInsecureWebsiteWithTemporaryBypass()");
            way1 = waitForTitle(driver, expectedTitle);
            System.out.println("Way 1, the page title is : " + driver.getTitle());
        } catch (JavascriptException e) {
            System.out.println("Way 1 does not work in this Safari: " + e.getRawMessage());
        } finally {
            driver.quit();
        }
        if (way1) {
            Classic.check(true, "Safari shows the page after the JavaScript bypass");
            return;
        }

        // Way 2: Selenium 4's acceptInsecureCerts
        SafariOptions options = new SafariOptions();
        options.setAcceptInsecureCerts(true);
        driver = new SafariDriver(options);
        try {
            driver.get(page);
            boolean shown = waitForTitle(driver, expectedTitle);
            System.out.println("Way 2, the page title is : " + driver.getTitle());
            Classic.check(shown, "Safari shows the page with acceptInsecureCerts=true");
        } finally {
            driver.quit();
        }
    }

    private static boolean waitForTitle(WebDriver driver, String title) {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(10)).until(d -> title.equals(d.getTitle()));
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }
}
