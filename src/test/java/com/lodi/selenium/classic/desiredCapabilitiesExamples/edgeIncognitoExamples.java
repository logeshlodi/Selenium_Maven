package com.lodi.selenium.classic.desiredCapabilitiesExamples;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

/**
 * Start Edge in InPrivate mode. Topic 1 (browser options). The switch is {@code --inprivate};
 * the laptop version passed {@code InPrivate} without the dashes, which Edge ignores.
 */
public class edgeIncognitoExamples {

    public static void main(String[] args) {
        EdgeOptions options = new EdgeOptions();
        options.addArguments("--inprivate");

        WebDriver driver = new EdgeDriver(options);
        try {
            driver.get("https://chercher.tech");
            System.out.println(driver.getTitle());
        } finally {
            driver.quit();
        }
    }
}
