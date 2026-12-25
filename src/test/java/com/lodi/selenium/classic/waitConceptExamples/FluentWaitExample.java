package com.lodi.selenium.classic.waitConceptExamples;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.Wait;

import com.lodi.selenium.classic.Classic;

/**
 * Fluent wait after a login: a timeout, a polling interval and an exception to ignore, then a
 * function that returns the element once it is there. Topic 4 (waits).
 *
 * <p>The anonymous {@code Function} class became a lambda. {@code t04_waits/WaitsTest} has the
 * tested fluent wait.
 *
 * <p>Dec 2026: the PHPTravels demo changed its login page again (no {@code name="username"}), and
 * it asks for a new account. The program now logs in to
 * {@code the-internet.herokuapp.com/login} ({@code -Dclassic.live=true}) with the demo user
 * name and password that page prints for everyone ({@code tomsmith} /
 * {@code SuperSecretPassword!}), then waits for the secure area's Logout button and clicks it.
 * The default is a local copy ({@code site/classic/theinternet}), where the button comes
 * 2.5 seconds after the login, so the wait has a real gap to cover.
 */
public class FluentWaitExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.navigate().to(Classic.page("classic/theinternet/login.html", "https://the-internet.herokuapp.com/login"));
            driver.findElement(By.name("username")).sendKeys("tomsmith");
            driver.findElement(By.name("password")).sendKeys("SuperSecretPassword!");
            driver.findElement(By.xpath("//form[@id='login']//button[@type='submit']")).click();

            Wait<WebDriver> wait = new FluentWait<>(driver)
                    .withTimeout(Duration.ofSeconds(30))
                    .pollingEvery(Duration.ofSeconds(1))
                    .ignoring(NoSuchElementException.class);
            WebElement logout = wait.until(d -> d.findElement(By.xpath("//a[contains(normalize-space(),'Logout')]")));
            String message = driver.findElement(By.id("flash")).getText();
            System.out.println("Message : " + message);
            Classic.check(message.contains("You logged into a secure area!"), "the login worked: " + message);
            logout.click();
            // The same fluent wait: the login page loads after the click
            WebElement loginForm = wait.until(d -> d.findElement(By.id("login")));
            Classic.check(loginForm.isDisplayed(), "Logout went back to the login page");
        } finally {
            driver.quit();
        }
    }
}
