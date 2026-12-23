package com.lodi.selenium.classic.waitConceptExamples;

import java.time.Duration;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Explicit wait until a button's text changes ({@code textToBe}), then click it and handle the
 * alert. Topic 4 (waits). The one-second sleep before accepting the alert became
 * {@code alertIsPresent()}.
 */
public class ExplicitWait_textToBe {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.manage().window().maximize();
            driver.get("http://www.leafground.com/pages/TextChange.html");

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

            Boolean textVisible = wait.until(ExpectedConditions.textToBe(By.id("btn"), "Click ME!"));
            System.out.println("Text is Visible : " + textVisible);

            driver.findElement(By.xpath("//*[text()='Click ME!']")).click();

            Alert alert = wait.until(ExpectedConditions.alertIsPresent());
            alert.accept();
        } finally {
            driver.quit();
        }
    }
}
