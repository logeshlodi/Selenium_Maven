package com.lodi.selenium.classic.advanceSeleniumExamples;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import com.lodi.selenium.classic.Classic;

/**
 * Open a site with an untrusted certificate in Chrome: {@code setAcceptInsecureCerts(true)}.
 * Topic 1 (browser options). Use this only for test environments with self-signed certificates,
 * never to hide real errors.
 *
 * <p>By default the page is a local HTTPS page with a self-signed certificate that the program
 * makes for {@code 127.0.0.1} ({@link Classic#selfSignedPage()}), so the check works offline; the
 * program checks that Chrome shows the page itself, not its warning. {@code -Dclassic.live=true}
 * opens expired.badssl.com, which keeps such pages online for testing.
 */
public class handleUntrustedSSL_Chrome {

    public static void main(String[] args) {
        // ChromeOptions with acceptInsecureCerts = true accepts the untrusted certificate
        ChromeOptions handlingSSL = Classic.chromeOptions();
        handlingSSL.setAcceptInsecureCerts(true);
        WebDriver driver = new ChromeDriver(handlingSSL);
        try {
            driver.get(Classic.live() ? "https://expired.badssl.com/" : Classic.selfSignedPage());
            System.out.println("The page title is : " + driver.getTitle());
            Classic.checkEquals(Classic.live() ? "expired.badssl.com" : Classic.SELF_SIGNED_TITLE, driver.getTitle(),
                    "Chrome opened the page despite its certificate");
        } finally {
            driver.quit();
        }
    }
}
