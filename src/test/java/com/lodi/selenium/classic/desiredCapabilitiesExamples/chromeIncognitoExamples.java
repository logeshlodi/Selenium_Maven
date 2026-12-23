package com.lodi.selenium.classic.desiredCapabilitiesExamples;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

/**
 * Start Chrome in incognito mode with {@code ChromeOptions.addArguments("--incognito")}.
 * Topic 1 (browser options); the package name is from Selenium 3, when this was done with
 * {@code DesiredCapabilities}:
 * <pre>
 * DesiredCapabilities capabilities = DesiredCapabilities.chrome();   // gone in Selenium 4
 * capabilities.setCapability(ChromeOptions.CAPABILITY, options);
 * </pre>
 * In Selenium 4 the options class is the capabilities object, and it is passed straight to the
 * driver. Note that every new {@code ChromeDriver} already starts with a fresh, empty profile.
 */
public class chromeIncognitoExamples {

    public static void main(String[] args) {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--incognito");

        WebDriver driver = new ChromeDriver(options);
        try {
            driver.get("https://chercher.tech");
            System.out.println(driver.getTitle());
        } finally {
            driver.quit();
        }
    }
}
