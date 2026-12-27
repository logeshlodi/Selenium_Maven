package io.github.logeshlodi.selenium.classic.waits;

import java.time.Duration;
import java.time.LocalTime;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import io.github.logeshlodi.selenium.classic.Classic;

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
 * The program checks the timeouts it set and that {@code findElement} waited for an element that
 * came later. {@code lesson04_waits/WaitsTest} has the tested version.
 *
 * <p>Dec 2026: redBus's search box changed (no {@code id="src"}). The program now uses
 * {@code the-internet.herokuapp.com/dynamic_loading/2} ({@code -Dclassic.live=true}): after
 * "Start", "Hello World!" is added to the page 5 seconds later, and a plain {@code findElement}
 * finds it because the implicit wait keeps looking. The default is a local copy
 * ({@code site/classic/theinternet/dynamic_loading}).
 */
public class ImplicitWaitExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(30));
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(100));
            driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(100));
            Classic.checkEquals(Duration.ofSeconds(30), driver.manage().timeouts().getImplicitWaitTimeout(), "the implicit wait");

            driver.get(Classic.page("classic/theinternet/dynamic_loading/2.html", "https://the-internet.herokuapp.com/dynamic_loading/2"));
            driver.findElement(By.xpath("//div[@id='start']/button")).click();
            LocalTime start = LocalTime.now();
            System.out.println("Wait starts at : " + start);
            // "Hello World!" is added after 5 seconds; the implicit wait covers that gap
            WebElement hello = driver.findElement(By.cssSelector("#finish h4"));
            LocalTime end = LocalTime.now();
            System.out.println("Wait ends at : " + end);
            Classic.checkEquals("Hello World!", hello.getText(), "the implicit wait found the element that came later");
            Classic.check(Duration.between(start, end).toMillis() >= 1000, "findElement waited (" + Duration.between(start, end).toMillis() + " ms)");
        } finally {
            driver.quit();
        }
    }
}
