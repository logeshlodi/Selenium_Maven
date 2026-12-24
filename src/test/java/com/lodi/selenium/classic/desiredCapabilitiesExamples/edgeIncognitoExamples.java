package com.lodi.selenium.classic.desiredCapabilitiesExamples;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

import com.lodi.selenium.classic.Classic;

/**
 * Start Edge in InPrivate mode. Topic 1 (browser options). The switch is {@code --inprivate};
 * the laptop version passed {@code InPrivate} without the dashes, which Edge ignores.
 *
 * <p>Checks that the switch is in the options the driver got and that the page opened. Opens a
 * local page by default; {@code -Dclassic.live=true} opens chercher.tech. Selenium Manager finds
 * (or downloads) Edge and msedgedriver.
 */
public class edgeIncognitoExamples {

    public static void main(String[] args) {
        EdgeOptions options = Classic.edgeOptions();
        options.addArguments("--inprivate");
        WebDriver driver = new EdgeDriver(options);
        try {
            driver.get(Classic.page("classic/index.html", "https://chercher.tech"));
            System.out.println(driver.getTitle());
            Classic.check(chromeIncognitoExamples.arguments(options).contains("--inprivate"), "Edge was started with --inprivate");
            Classic.check(!driver.getTitle().isBlank(), "the page opened: " + driver.getTitle());
        } finally {
            driver.quit();
        }
    }
}
