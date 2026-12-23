package com.lodi.selenium.classic.waitConceptExamples;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Explicit waits for an element that is added to the page later: {@code textToBe} and
 * {@code presenceOfElementLocated} (in the page's HTML; {@code visibilityOfElementLocated} also
 * needs it to be shown). Topic 4 (waits).
 */
public class ExplicitWait_presenceOfElementLocated {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.manage().window().maximize();
            driver.get("http://www.leafground.com/pages/appear.html");

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
            By voila = By.xpath("//*[contains(text(),'Voila')]");

            Boolean textVisible = wait.until(ExpectedConditions.textToBe(voila, "Voila! I'm here Guys"));
            System.out.println("Text is Visible : " + textVisible);

            WebElement text = wait.until(ExpectedConditions.presenceOfElementLocated(voila));
            System.out.println("Get the Text : " + text.getText());
        } finally {
            driver.quit();
        }
    }
}
