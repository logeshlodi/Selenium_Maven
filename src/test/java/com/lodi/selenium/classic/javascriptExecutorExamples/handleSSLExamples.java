package com.lodi.selenium.classic.javascriptExecutorExamples;

import java.util.Locale;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.safari.SafariDriver;

/**
 * Safari has no "accept insecure certificates" switch, so this example clicks through
 * Safari's certificate warning with JavaScript. Topic 9 (JavaScript); the options way for
 * Chrome, Edge and Firefox is in {@code advanceSeleniumExamples.handleUntrustedSSL_*}.
 *
 * <p>Safari runs only on macOS (turn on "Allow Remote Automation" in Safari's Develop menu once).
 * On other systems the program says so and stops.
 */
public class handleSSLExamples {

    public static void main(String[] args) {
        if (!System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("mac")) {
            System.out.println("Skipped: Safari runs only on macOS.");
            return;
        }
        WebDriver driver = new SafariDriver();
        try {
            driver.get("https://revoked.badssl.com");

            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("CertificateWarningController.visitInsecureWebsiteWithTemporaryBypass()");

            System.out.println("The page title is : " + driver.getTitle());
        } finally {
            driver.quit();
        }
    }
}
