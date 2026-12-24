package com.lodi.selenium.classic.waitConceptExamples;

import java.time.Duration;
import java.time.LocalTime;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import com.lodi.selenium.classic.Classic;

/**
 * The three timeouts: implicit wait, page load timeout and script timeout. Topic 4 (waits).
 *
 * <ul>
 *   <li>Implicit wait: applies to every {@code findElement} and {@code findElements}, and only
 *       while no element matches. The laptop set 300 seconds; 30 is plenty, and a missing element
 *       then fails in 30 seconds instead of 5 minutes. Do not mix it with explicit waits.</li>
 *   <li>Page load timeout: how long {@code get()} and {@code navigate().to()} may take.</li>
 *   <li>Script timeout: only for {@code executeAsyncScript}; {@code executeScript} ignores it.
 *       {@code setScriptTimeout} is now {@code scriptTimeout}.</li>
 * </ul>
 * Runs on a local copy of redBus's search box by default ({@code site/classic/redbus}), where the
 * suggestions come 1.5 seconds after typing, so the implicit wait has a real gap to cover; the
 * program checks the timeouts it set and the city it picked. {@code -Dclassic.live=true} opens
 * redbus.in, which may have changed since; {@code t04_waits/WaitsTest} has the tested version.
 */
public class ImplicitWait {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(30));
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(100));
            driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(100));
            Classic.checkEquals(Duration.ofSeconds(30), driver.manage().timeouts().getImplicitWaitTimeout(), "the implicit wait");

            driver.get(Classic.page("classic/redbus/index.html", "https://www.redbus.in/"));
            WebElement from = driver.findElement(By.id("src"));
            from.sendKeys("Ban");
            System.out.println("Wait starts at : " + LocalTime.now());
            // The first suggestion appears after a moment; the implicit wait covers that gap
            driver.findElement(By.xpath("//li[@select-id='results[0]']")).click();
            System.out.println("Wait ends at : " + LocalTime.now());
            Classic.check(from.getDomProperty("value").startsWith("Ban") && !from.getDomProperty("value").equals("Ban"),
                    "the implicit wait found the first suggestion: " + from.getDomProperty("value"));
        } finally {
            driver.quit();
        }
    }
}
