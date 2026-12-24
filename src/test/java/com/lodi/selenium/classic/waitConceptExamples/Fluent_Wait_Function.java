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
 * Fluent wait with a {@code Function<WebDriver, WebElement>}: start a timer on the page, then
 * poll until a paragraph's text becomes "WebDriver". Returning {@code null} means "not yet, keep
 * polling"; returning the element ends the wait. Topic 4 (waits). Compare
 * {@link Fluent_Wait_Predicate}, which returns true or false instead.
 *
 * <p>Changed: Guava's {@code com.google.common.base.Function} became Java's own
 * {@code java.util.function.Function}, which {@code FluentWait.until} takes since Selenium 3.
 * The laptop polled every 30 seconds with a 30-second timeout, so it checked only once; it now
 * polls every second. {@code getAttribute("innerHTML")} became {@code getDomProperty("innerHTML")}.
 *
 * <p>Checks the element the wait returned. Runs on a local copy of the blog's timer page by
 * default ({@code site/classic/seleniumpractise}), where the text changes 3 seconds after the
 * click; {@code -Dclassic.live=true} opens the blog.
 */
public class Fluent_Wait_Function {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.get(Classic.page("classic/seleniumpractise/explicit-wait.html",
                    "http://seleniumpractise.blogspot.com/2016/08/how-to-use-explicit-wait-in-selenium.html"));

            // Start the timer
            driver.findElement(By.xpath("//button[text()='Click me to start timer']")).click();

            FluentWait<WebDriver> wait = new FluentWait<>(driver);
            wait.pollingEvery(Duration.ofSeconds(1));       // check every second
            wait.withTimeout(Duration.ofSeconds(30));        // give up after 30 seconds
            wait.ignoring(NoSuchElementException.class);

            // Takes a WebDriver, returns the WebElement once the condition holds
            Function<WebDriver, WebElement> textIsWebDriver = d -> {
                WebElement ele = d.findElement(By.xpath("//p[@id='demo']"));
                String value = ele.getDomProperty("innerHTML");
                System.out.println("Value is >>> " + value);
                return "WebDriver".equalsIgnoreCase(value) ? ele : null;
            };

            WebElement element = wait.until(textIsWebDriver);
            System.out.println("Final visible status is >>>>> " + element.isDisplayed());
            Classic.check(element.isDisplayed() && "WebDriver".equals(element.getText()), "the wait returned the element with 'WebDriver'");
        } finally {
            driver.quit();
        }
    }
}
