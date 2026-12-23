package com.lodi.selenium.classic.advanceSeleniumExamples;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

/**
 * Open a site with a self-signed certificate in Edge: {@code setAcceptInsecureCerts(true)}.
 * Topic 1 (browser options). Selenium Manager finds msedgedriver, so no driver path is needed.
 */
public class handleUntrustedSSL_Edge {

    public static void main(String[] args) {
        EdgeOptions edgeOptions = new EdgeOptions();
        // Accept insecure certificates
        edgeOptions.setAcceptInsecureCerts(true);

        WebDriver driver = new EdgeDriver(edgeOptions);
        try {
            driver.get("https://self-signed.badssl.com/");
            System.out.println("The page title is : " + driver.getTitle());
        } finally {
            driver.quit();
        }
    }
}
