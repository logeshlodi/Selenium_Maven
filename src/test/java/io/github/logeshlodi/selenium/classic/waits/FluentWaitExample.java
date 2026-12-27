package io.github.logeshlodi.selenium.classic.waits;

import java.time.Duration;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.Wait;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Fluent wait after a login: a timeout, a polling interval and an exception to ignore, then a
 * function that returns the element once it is there. Topic 4 (waits).
 *
 * <p>The anonymous {@code Function} class became a lambda. {@code lesson04_waits/WaitsTest} has the
 * tested fluent wait.
 *
 * <p>Dec 2026: the PHPTravels demo changed its login page again (no {@code name="username"}), and
 * it asks for a new account. The program now logs in to
 * {@code the-internet.herokuapp.com/login} ({@code -Dclassic.live=true}) with the demo user
 * name and password that page prints for everyone ({@code tomsmith} /
 * {@code SuperSecretPassword!}), then waits for the secure area's Logout button and clicks it.
 * The default is a local copy ({@code site/classic/theinternet}), where the button comes
 * 2.5 seconds after the login, so the wait has a real gap to cover. Chrome's password manager is
 * turned off for this browser: after a login with a published demo password it opens a "Change
 * your password" dialog that takes the next click.
 */
public class FluentWaitExample {

    public static void main(String[] args) {
        ChromeOptions options = Classic.chromeOptions();
        // After a login with a well-known demo password, Chrome's password manager opens its own
        // "Change your password" dialog, which takes the clicks meant for the page (here: Logout).
        // Turn the password manager and its leak check off for this browser.
        options.setExperimentalOption("prefs", Map.of(
                "credentials_enable_service", false,
                "profile.password_manager_enabled", false,
                "profile.password_manager_leak_detection", false));
        WebDriver driver = new ChromeDriver(options);
        try {
            driver.navigate().to(Classic.page("classic/theinternet/login.html", "https://the-internet.herokuapp.com/login"));
            driver.findElement(By.name("username")).sendKeys("tomsmith");
            driver.findElement(By.name("password")).sendKeys("SuperSecretPassword!");
            driver.findElement(By.xpath("//form[@id='login']//button[@type='submit']")).click();

            Wait<WebDriver> wait = new FluentWait<>(driver)
                    .withTimeout(Duration.ofSeconds(30))
                    .pollingEvery(Duration.ofSeconds(1))
                    .ignoring(NoSuchElementException.class);
            WebElement logout = wait.until(webDriver -> webDriver.findElement(By.xpath("//a[contains(normalize-space(),'Logout')]")));
            String message = driver.findElement(By.id("flash")).getText();
            System.out.println("Message : " + message);
            Classic.check(message.contains("You logged into a secure area!"), "the login worked: " + message);
            logout.click();
            // The same fluent wait: the login page loads after the click
            WebElement loginForm = wait.until(webDriver -> webDriver.findElement(By.id("login")));
            Classic.check(loginForm.isDisplayed(), "Logout went back to the login page");
        } finally {
            driver.quit();
        }
    }
}
