package com.lodi.selenium.classic.waitConceptExamples;

import java.time.Duration;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Explicit wait for an alert that appears after a delay: {@code ExpectedConditions.alertIsPresent()}
 * returns the alert, so no separate {@code switchTo().alert()} is needed. Topic 4 (waits) and
 * topic 8 (alerts). The wait gives up with a {@code TimeoutException} after 30 seconds.
 */
public class ExplicitWait_alertIsPresent {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.manage().window().maximize();
            driver.get("https://letcode.in/waits");

            driver.findElement(By.id("accept")).click();

            Alert alert = new WebDriverWait(driver, Duration.ofSeconds(30))
                    .until(ExpectedConditions.alertIsPresent());
            System.out.println(alert.getText());
            alert.accept();
        } finally {
            driver.quit();
        }
    }
}
