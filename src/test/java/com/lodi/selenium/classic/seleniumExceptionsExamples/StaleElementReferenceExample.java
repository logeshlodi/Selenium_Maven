package com.lodi.selenium.classic.seleniumExceptionsExamples;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

/**
 * Exception: {@code StaleElementReferenceException}, from using an element found on a page that
 * has since been replaced (here, Google's results page replaced the home page). Topic 3, and
 * topic 4: find the element again, or wait with {@code ExpectedConditions.refreshed}.
 */
public class StaleElementReferenceExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.get("https://www.google.co.in");
            WebElement searchBox = driver.findElement(By.name("q"));
            searchBox.sendKeys("Agni" + Keys.ENTER);
            // The fix: find it again on the new page
            // WebElement searchBox1 = driver.findElement(By.name("q"));
            searchBox.clear();
        } catch (StaleElementReferenceException e) {
            System.out.println("Thrown: " + e.getClass().getSimpleName());
        } finally {
            driver.quit();
        }
    }
}
