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
 * Fluent wait with a true/false condition: the same page as {@link FluentWaitFunctionExample}, but the
 * condition answers "done yet?" instead of returning the element. Topic 4 (waits).
 *
 * <p>On the laptop this used Guava's {@code Predicate}, and the {@code wait.until(predicate)}
 * line was commented out: since Selenium 3, {@code until} takes only a {@code Function}. The
 * Selenium 4 way to write a predicate is a {@code Function<WebDriver, Boolean>}: {@code false}
 * keeps polling, {@code true} ends the wait. Now the wait really runs, and its result is checked.
 *
 * <p>Dec 2026: the seleniumpractise blog's timer button is gone; the program now waits for
 * "Hello World!" on {@code the-internet.herokuapp.com/dynamic_loading/1}
 * ({@code -Dclassic.live=true}) or its local copy (the default).
 */
public class FluentWaitPredicateExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.get(Classic.page("classic/theinternet/dynamic_loading/1.html", "https://the-internet.herokuapp.com/dynamic_loading/1"));

            // Start the loading
            driver.findElement(By.xpath("//div[@id='start']/button[text()='Start']")).click();

            FluentWait<WebDriver> wait = new FluentWait<>(driver);
            wait.pollingEvery(Duration.ofSeconds(1));
            wait.withTimeout(Duration.ofSeconds(30));
            wait.ignoring(NoSuchElementException.class); // keep polling while the element is missing

            Function<WebDriver, Boolean> predicate = webDriver -> {
                WebElement helloText = webDriver.findElement(By.cssSelector("#finish h4"));
                String value = helloText.getText();
                System.out.println("Value is >>> '" + value + "'");
                return "Hello World!".equals(value);
            };

            Boolean conditionMet = wait.until(predicate);
            System.out.println("Condition met: " + conditionMet);
            Classic.check(conditionMet, "the predicate became true");
        } finally {
            driver.quit();
        }
    }
}
