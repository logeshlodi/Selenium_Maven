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
 * Explicit wait until a button's text changes ({@code textToBe}), then use what it changed.
 * Topic 4 (waits). Waiting for an alert ({@code alertIsPresent()}, which replaced the laptop's
 * one-second sleep) is shown in {@link ExplicitWaitAlertIsPresentExample}.
 *
 * <p>Checks that the wait ended and the field can be typed into.
 *
 * <p>Dec 2026: LeafGround's old {@code pages/TextChange.html} (a button whose text became
 * "Click ME!" and opened an alert) is gone. The program now uses
 * {@code the-internet.herokuapp.com/dynamic_controls} ({@code -Dclassic.live=true}): "Enable"
 * turns into "Disable" 3 seconds after the click, and the text field next to it is enabled. The
 * default is a local copy ({@code site/classic/theinternet}).
 */
public class ExplicitWaitTextToBeExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.get(Classic.page("classic/theinternet/dynamic_controls.html", "https://the-internet.herokuapp.com/dynamic_controls"));
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
            By button = By.cssSelector("#input-example button");

            driver.findElement(button).click();
            Boolean textVisible = wait.until(ExpectedConditions.textToBe(button, "Disable"));
            System.out.println("Text is Visible : " + textVisible);
            Classic.check(textVisible, "the button's text changed to 'Disable'");

            WebElement field = driver.findElement(By.cssSelector("#input-example input"));
            field.sendKeys("enabled now");
            Classic.check(field.isEnabled(), "the field next to the button is enabled");
            Classic.checkEquals("enabled now", field.getDomProperty("value"), "the field took the text");
        } finally {
            driver.quit();
        }
    }
}
