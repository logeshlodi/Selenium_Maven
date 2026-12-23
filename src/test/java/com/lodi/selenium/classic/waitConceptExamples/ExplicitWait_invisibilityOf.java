package com.lodi.selenium.classic.waitConceptExamples;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Explicit waits for a button to disappear ({@code invisibilityOf}) and a text to appear
 * ({@code visibilityOf}). Topic 4 (waits).
 */
public class ExplicitWait_invisibilityOf {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.manage().window().maximize();
            driver.get("http://www.leafground.com/pages/disapper.html");

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
            WebElement buttonDisappear = driver.findElement(By.id("btn"));
            Boolean gone = wait.until(ExpectedConditions.invisibilityOf(buttonDisappear));
            System.out.println("Button disappeared : " + gone);

            WebElement textAppear = driver.findElement(By.xpath("//*[contains(text(),'Button is disappeared')]"));
            String text = wait.until(ExpectedConditions.visibilityOf(textAppear)).getText();
            System.out.println("Text that Appear :  " + text);

            if ("I know you can do it! Button is disappeared!".equalsIgnoreCase(text)) {
                System.out.println("Both are Same");
            }
        } finally {
            driver.quit();
        }
    }
}
