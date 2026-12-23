package com.lodi.selenium.classic.advanceSeleniumExamples;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

/**
 * The same certificate check in Firefox, with {@code setAcceptInsecureCerts(false)} as on the
 * laptop: Firefox then shows its "Warning: Potential Security Risk" page, and the title shows it.
 * Pass {@code -Dexec.args=true} to accept the certificate and reach the page. Topic 1.
 */
public class handleUntrustedSSL_Firefox {

    public static void main(String[] args) {
        boolean accept = args.length > 0 && Boolean.parseBoolean(args[0]);

        FirefoxOptions firefoxOptions = new FirefoxOptions();
        firefoxOptions.setAcceptInsecureCerts(accept);

        WebDriver driver = new FirefoxDriver(firefoxOptions);
        try {
            driver.get("https://self-signed.badssl.com/");
            System.out.println("acceptInsecureCerts=" + accept + ", the page title is : " + driver.getTitle());
        } finally {
            driver.quit();
        }
    }
}
