package com.lodi.selenium.classic.waitConceptExamples;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.lodi.selenium.classic.Classic;

/**
 * Explicit waits for a button to disappear ({@code invisibilityOf}) and a text to appear
 * ({@code visibilityOf}). Topic 4 (waits).
 *
 * <p>The laptop printed "Both are Same" when the text matched; now a mismatch stops the program.
 * Runs on a local copy of the page by default ({@code site/classic/leafground}), where the change comes
 * 2.5 seconds after the page opens; {@code -Dclassic.live=true} opens LeafGround.
 */
public class ExplicitWait_invisibilityOf {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.get(Classic.page("classic/leafground/disapper.html", "http://www.leafground.com/pages/disapper.html"));
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

            WebElement buttonDisappear = driver.findElement(By.id("btn"));
            Boolean gone = wait.until(ExpectedConditions.invisibilityOf(buttonDisappear));
            System.out.println("Button disappeared : " + gone);
            Classic.check(gone, "the button disappeared");

            WebElement textAppear = driver.findElement(By.xpath("//*[contains(text(),'Button is disappeared')]"));
            String text = wait.until(ExpectedConditions.visibilityOf(textAppear)).getText();
            System.out.println("Text that Appear :  " + text);
            boolean same = "I know you can do it! Button is disappeared!".equalsIgnoreCase(text);
            if (same) {
                System.out.println("Both are Same");
            }
            Classic.check(same, "the text that appeared is the expected one");
        } finally {
            driver.quit();
        }
    }
}
