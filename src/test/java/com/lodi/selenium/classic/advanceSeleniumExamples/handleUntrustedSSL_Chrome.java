package com.lodi.selenium.classic.advanceSeleniumExamples;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

/**
 * Open a site with an expired certificate in Chrome: {@code setAcceptInsecureCerts(true)}.
 * Topic 1 (browser options). badssl.com keeps such pages online for testing.
 * Use this only for test environments with self-signed certificates, never to hide real errors.
 */
public class handleUntrustedSSL_Chrome {

    public static void main(String[] args) {
        // ChromeOptions with acceptInsecureCerts = true accepts the untrusted certificate
        ChromeOptions handlingSSL = new ChromeOptions();
        handlingSSL.setAcceptInsecureCerts(true);

        WebDriver driver = new ChromeDriver(handlingSSL);
        try {
            driver.get("https://expired.badssl.com/");
            System.out.println("The page title is : " + driver.getTitle());
        } finally {
            driver.quit();
        }
    }
}
