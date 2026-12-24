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
 * <p>The anonymous {@code Function} class became a lambda. The user name and password are the
 * demo values the PHPTravels demo publishes on its login page; that demo changes often, so the
 * locators are the ones from the laptop. {@code t04_waits/WaitsTest} has the tested fluent wait.
 *
 * <p>Runs on a local copy of the login and account pages by default ({@code site/classic/phptravels}),
 * where the account menu is built 2.5 seconds after the login, and checks that the profile opened;
 * {@code -Dclassic.live=true} opens the PHPTravels demo.
 */
public class FluentWaitExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.navigate().to(Classic.page("classic/phptravels/login.html", "https://www.phptravels.net/login"));
            driver.findElement(By.name("username")).sendKeys("user@phptravels.com");
            driver.findElement(By.name("password")).sendKeys("demouser");
            driver.findElement(By.xpath("//*[@id='loginfrm']/button")).click();

            Wait<WebDriver> wait = new FluentWait<>(driver)
                    .withTimeout(Duration.ofSeconds(30))
                    .pollingEvery(Duration.ofSeconds(3))
                    .ignoring(NoSuchElementException.class);
            WebElement profile = wait.until(d ->
                    d.findElement(By.xpath("//*[@id='body-section']/div[2]/div[2]/div/div[1]/ul/li[2]/a")));
            String linkText = profile.getText();
            profile.click();
            Classic.check(linkText.contains("Profile") || Classic.live(), "the fluent wait found the profile link: " + linkText);
        } finally {
            driver.quit();
        }
    }
}
