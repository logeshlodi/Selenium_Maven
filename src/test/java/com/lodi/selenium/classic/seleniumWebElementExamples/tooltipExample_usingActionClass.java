package com.lodi.selenium.classic.seleniumWebElementExamples;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Tooltip, way 2: hover with {@code Actions.moveToElement} and wait for the tooltip element the
 * page adds. Topic 5 (actions) with a wait from topic 4. Way 1 is
 * {@link tooltipExample_usingTitleAttribute}. {@code driver.close()} became {@code quit()}.
 */
public class tooltipExample_usingActionClass {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.get("https://demoqa.com/tool-tips");
            driver.manage().window().maximize();

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

            // Hover over the field
            WebElement element = driver.findElement(By.id("toolTipTextField"));
            new Actions(driver).moveToElement(element).perform();

            WebElement toolTip = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//*[text()='You hovered over the text field']")));

            String toolTipText = toolTip.getText();
            System.out.println("toolTipText-->" + toolTipText);
            System.out.println(toolTipText.equalsIgnoreCase("You hovered over the text field")
                    ? "Pass : Tooltip matching expected value"
                    : "Fail : Tooltip NOT matching expected value");
        } finally {
            driver.quit();
        }
    }
}
