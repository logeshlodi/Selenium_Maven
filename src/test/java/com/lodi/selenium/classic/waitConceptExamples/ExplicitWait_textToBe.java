package com.lodi.selenium.classic.waitConceptExamples;

import java.time.Duration;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.lodi.selenium.classic.Classic;

/**
 * Explicit wait until a button's text changes ({@code textToBe}), then click it and handle the
 * alert. Topic 4 (waits). The one-second sleep before accepting the alert became
 * {@code alertIsPresent()}.
 *
 * <p>Checks that the wait ended and the alert opened. Runs on a local copy of the page by default ({@code site/classic/leafground}), where the change comes
 * 2.5 seconds after the page opens; {@code -Dclassic.live=true} opens LeafGround.
 */
public class ExplicitWait_textToBe {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.get(Classic.page("classic/leafground/TextChange.html", "http://www.leafground.com/pages/TextChange.html"));
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

            Boolean textVisible = wait.until(ExpectedConditions.textToBe(By.id("btn"), "Click ME!"));
            System.out.println("Text is Visible : " + textVisible);
            Classic.check(textVisible, "the button's text changed to 'Click ME!'");

            driver.findElement(By.xpath("//*[text()='Click ME!']")).click();
            Alert alert = wait.until(ExpectedConditions.alertIsPresent());
            String text = alert.getText();
            alert.accept();
            Classic.check(text != null, "clicking the button opened an alert: " + text);
        } finally {
            driver.quit();
        }
    }
}
