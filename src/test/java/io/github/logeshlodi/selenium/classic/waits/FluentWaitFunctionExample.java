package io.github.logeshlodi.selenium.classic.waits;

import java.time.Duration;
import java.util.function.Function;

import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.FluentWait;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Fluent wait with a {@code Function<WebDriver, WebElement>}: start the page's loading, then
 * poll until a hidden text is shown. Returning {@code null} means "not yet, keep polling";
 * returning the element ends the wait. Topic 4 (waits). Compare {@link FluentWaitPredicateExample},
 * which returns true or false instead.
 *
 * <p>Changed: Guava's {@code com.google.common.base.Function} became Java's own
 * {@code java.util.function.Function}, which {@code FluentWait.until} takes since Selenium 3.
 * The laptop polled every 30 seconds with a 30-second timeout, so it checked only once; it now
 * polls every second.
 *
 * <p>Dec 2026: the seleniumpractise blog's timer button is gone. The program now uses
 * {@code the-internet.herokuapp.com/dynamic_loading/1} ({@code -Dclassic.live=true}): after
 * "Start", "Hello World!" is shown 5 seconds later. The text is in the page from the start, only
 * hidden, so the condition reads {@code getText()}, which returns only text that is shown
 * ({@code innerHTML}, which the laptop read, would say "Hello World!" at once). The default is a
 * local copy ({@code site/classic/theinternet/dynamic_loading}).
 */
public class FluentWaitFunctionExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.get(Classic.page("classic/theinternet/dynamic_loading/1.html", "https://the-internet.herokuapp.com/dynamic_loading/1"));

            // Start the loading
            driver.findElement(By.xpath("//div[@id='start']/button[text()='Start']")).click();

            FluentWait<WebDriver> wait = new FluentWait<>(driver);
            wait.pollingEvery(Duration.ofSeconds(1));       // check every second
            wait.withTimeout(Duration.ofSeconds(30));        // give up after 30 seconds
            wait.ignoring(NoSuchElementException.class);

            // Takes a WebDriver, returns the WebElement once the condition holds
            Function<WebDriver, WebElement> helloIsShown = webDriver -> {
                WebElement helloText = webDriver.findElement(By.cssSelector("#finish h4"));
                String value = helloText.getText();
                System.out.println("Value is >>> '" + value + "'");
                return "Hello World!".equals(value) ? helloText : null;
            };

            WebElement element = wait.until(helloIsShown);
            System.out.println("Final visible status is >>>>> " + element.isDisplayed());
            Classic.check(element.isDisplayed() && "Hello World!".equals(element.getText()), "the wait returned the element with 'Hello World!'");
        } finally {
            driver.quit();
        }
    }
}
