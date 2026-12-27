package io.github.logeshlodi.selenium.classic.waits;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Explicit waits for an element to disappear ({@code invisibilityOf}) and a text to appear
 * ({@code visibilityOfElementLocated}). Topic 4 (waits).
 *
 * <p>The laptop printed "Both are Same" when the text matched; now a mismatch stops the program.
 *
 * <p>Dec 2026: LeafGround's old {@code pages/disapper.html} (a button that vanished by itself) is
 * gone. The program now uses {@code the-internet.herokuapp.com/dynamic_controls}
 * ({@code -Dclassic.live=true}): "Remove" takes the check box away 3 seconds later and shows
 * "It's gone!". {@code invisibilityOf} also counts an element that was taken out of the page.
 * The default is a local copy ({@code site/classic/theinternet}).
 */
public class ExplicitWaitInvisibilityOfExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.get(Classic.page("classic/theinternet/dynamic_controls.html", "https://the-internet.herokuapp.com/dynamic_controls"));
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

            WebElement checkbox = driver.findElement(By.id("checkbox"));
            driver.findElement(By.xpath("//form[@id='checkbox-example']/button[text()='Remove']")).click();
            Boolean gone = wait.until(ExpectedConditions.invisibilityOf(checkbox));
            System.out.println("Check box disappeared : " + gone);
            Classic.check(gone, "the check box disappeared");

            String text = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("message"))).getText();
            System.out.println("Text that Appear :  " + text);
            boolean expectedTextShown = "It's gone!".equalsIgnoreCase(text);
            if (expectedTextShown) {
                System.out.println("Both are Same");
            }
            Classic.check(expectedTextShown, "the text that appeared is the expected one");
        } finally {
            driver.quit();
        }
    }
}
