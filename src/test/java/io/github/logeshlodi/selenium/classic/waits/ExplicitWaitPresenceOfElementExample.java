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
 * Explicit waits for an element that is added to the page later: {@code textToBe} and
 * {@code presenceOfElementLocated} (in the page's HTML; {@code visibilityOfElementLocated} also
 * needs it to be shown). Topic 4 (waits).
 *
 * <p>Checks the text once it is there.
 *
 * <p>Dec 2026: LeafGround's old {@code pages/appear.html} ("Voila! I'm here Guys") is gone. The
 * program now uses {@code the-internet.herokuapp.com/dynamic_loading/2}
 * ({@code -Dclassic.live=true}): after "Start", "Hello World!" is added to the page 5 seconds
 * later. The default is a local copy ({@code site/classic/theinternet/dynamic_loading}).
 */
public class ExplicitWaitPresenceOfElementExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.get(Classic.page("classic/theinternet/dynamic_loading/2.html", "https://the-internet.herokuapp.com/dynamic_loading/2"));
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
            By helloWorld = By.cssSelector("#finish h4");
            Classic.check(driver.findElements(helloWorld).isEmpty(), "'Hello World!' is not in the page before Start");

            driver.findElement(By.xpath("//div[@id='start']/button")).click();
            Boolean textVisible = wait.until(ExpectedConditions.textToBe(helloWorld, "Hello World!"));
            System.out.println("Text is Visible : " + textVisible);
            Classic.check(textVisible, "textToBe saw the text");

            WebElement text = wait.until(ExpectedConditions.presenceOfElementLocated(helloWorld));
            System.out.println("Get the Text : " + text.getText());
            Classic.checkEquals("Hello World!", text.getText(), "the element's text");
        } finally {
            driver.quit();
        }
    }
}
