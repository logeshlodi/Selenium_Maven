package com.lodi.selenium.classic.seleniumWebElementExamples;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Auto-complete: type one letter, wait for the suggestions, and click the one with the wanted
 * text. Topic 12 (forms), with a wait from topic 4 (added: the suggestions appear after the key
 * press, so reading them at once can find an empty list).
 */
public class autoCompletionExamples {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.manage().window().maximize();
            driver.get("http://www.leafground.com/pages/autoComplete.html");

            driver.findElement(By.id("tags")).sendKeys("s");

            List<WebElement> multipleOptions = new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.xpath("//ul[@id='ui-id-1']/li")));
            System.out.println("No of Options : " + multipleOptions.size());

            for (WebElement option : multipleOptions) {
                String text = option.getText();
                System.out.println(text);
                if (text.equals("Web Services")) {
                    option.click();
                    break;
                }
            }
        } finally {
            driver.quit();
        }
    }
}
