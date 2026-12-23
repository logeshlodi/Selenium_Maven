package com.lodi.selenium.classic.waitConceptExamples;

import java.time.Duration;
import java.util.function.Function;

import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.FluentWait;

import com.lodi.selenium.classic.Classic;

/**
 * Fluent wait with a true/false condition: the same timer page as {@link Fluent_Wait_Function},
 * but the condition answers "done yet?" instead of returning the element. Topic 4 (waits).
 *
 * <p>On the laptop this used Guava's {@code Predicate}, and the {@code wait.until(predicate)}
 * line was commented out: since Selenium 3, {@code until} takes only a {@code Function}. The
 * Selenium 4 way to write a predicate is a {@code Function<WebDriver, Boolean>}: {@code false}
 * keeps polling, {@code true} ends the wait. Now the wait really runs, and its result is checked.
 * Runs on a local copy of the blog's timer page by default; {@code -Dclassic.live=true} opens the blog.
 */
public class Fluent_Wait_Predicate {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.get(Classic.page("classic/seleniumpractise/explicit-wait.html",
                    "http://seleniumpractise.blogspot.com/2016/08/how-to-use-explicit-wait-in-selenium.html"));

            // Start the timer
            driver.findElement(By.xpath("//button[text()='Click me to start timer']")).click();

            FluentWait<WebDriver> wait = new FluentWait<>(driver);
            wait.pollingEvery(Duration.ofSeconds(1));
            wait.withTimeout(Duration.ofSeconds(30));
            wait.ignoring(NoSuchElementException.class); // keep polling while the element is missing

            Function<WebDriver, Boolean> predicate = d -> {
                WebElement ele = d.findElement(By.xpath("//p[@id='demo']"));
                String value = ele.getDomProperty("innerHTML");
                System.out.println("Value is >>> " + value);
                return "WebDriver".equalsIgnoreCase(value);
            };

            Boolean met = wait.until(predicate);
            System.out.println("Condition met: " + met);
            Classic.check(met, "the predicate became true");
        } finally {
            driver.quit();
        }
    }
}
