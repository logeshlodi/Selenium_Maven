package com.lodi.selenium.classic.seleniumWebElementExamples;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

/**
 * Tooltip, way 1: read the text from an attribute, without hovering: {@code title} for the
 * browser's own tooltip, {@code data-original-title} for a Bootstrap tooltip. Topic 3 (attributes).
 * Way 2 is {@link tooltipExample_usingActionClass}. {@code getAttribute} became
 * {@code getDomAttribute}.
 */
public class tooltipExample_usingTitleAttribute {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get("https://seleniumpractise.blogspot.com/2019/09/bootstrap-tooltip-in-selenium.html");

            // The browser's own tooltip, for example on jQuery UI's demo:
            // driver.findElement(By.id("age")).getDomAttribute("title");

            String tooltip = driver.findElement(By.linkText("Hover over me")).getDomAttribute("data-original-title");
            System.out.println("Tooltip Present is : " + tooltip);
        } finally {
            driver.quit();
        }
    }
}
