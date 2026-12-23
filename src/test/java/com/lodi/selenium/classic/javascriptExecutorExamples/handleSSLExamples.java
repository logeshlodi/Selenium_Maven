package com.lodi.selenium.classic.javascriptExecutorExamples;

import java.util.Locale;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.safari.SafariDriver;

import com.lodi.selenium.classic.Classic;

/**
 * Safari has no "accept insecure certificates" switch, so this example clicks through
 * Safari's certificate warning with JavaScript. Topic 9 (JavaScript); the options way for
 * Chrome, Edge and Firefox is in {@code advanceSeleniumExamples.handleUntrustedSSL_*}.
 *
 * <p>Safari runs only on macOS (turn on "Allow Remote Automation" in Safari's Develop menu once,
 * or run {@code safaridriver --enable}). On other systems the program prints
 * "Skipped: needs Safari" and stops. By default it opens a local page with a self-signed
 * certificate ({@link Classic#selfSignedPage()}), the stand-in for badssl.com, and checks that the
 * page itself is shown after the bypass; {@code -Dclassic.live=true} opens revoked.badssl.com.
 * CI runs it on macOS in a separate, non-blocking job, because Safari's warning page is not a
 * documented interface and may not offer this bypass any more.
 */
public class handleSSLExamples {

    public static void main(String[] args) {
        if (!System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("mac")) {
            Classic.skip("Safari, which runs only on macOS");
            return;
        }
        WebDriver driver = new SafariDriver();
        try {
            String page = Classic.live() ? "https://revoked.badssl.com" : Classic.selfSignedPage();
            driver.get(page);
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("CertificateWarningController.visitInsecureWebsiteWithTemporaryBypass()");
            System.out.println("The page title is : " + driver.getTitle());
            if (!Classic.live()) {
                Classic.checkEquals(Classic.SELF_SIGNED_TITLE, driver.getTitle(), "Safari shows the page after the bypass");
            }
        } finally {
            driver.quit();
        }
    }
}
