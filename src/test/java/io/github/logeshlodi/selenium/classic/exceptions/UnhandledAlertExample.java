package io.github.logeshlodi.selenium.classic.exceptions;

import org.openqa.selenium.By;
import org.openqa.selenium.UnhandledAlertException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Exception: {@code UnhandledAlertException}, from clicking on the page while an alert is open.
 * Topic 8 (alerts): switch to the alert and accept or dismiss it first. By default Selenium 4
 * dismisses the alert and throws ({@code unhandledPromptBehavior} "dismiss and notify").
 *
 * <p>Checks that the exception is thrown. Dec 2026: LeafGround's old alert page is gone; the
 * program now opens a JS alert on {@code the-internet.herokuapp.com/javascript_alerts}
 * ({@code -Dclassic.live=true}) or its local copy ({@code site/classic/theinternet}, the default),
 * then clicks another button while the alert is still open.
 */
public class UnhandledAlertExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        boolean thrown = false;
        try {
            driver.get(Classic.page("classic/theinternet/javascript_alerts.html", "https://the-internet.herokuapp.com/javascript_alerts"));
            driver.findElement(By.xpath("//button[text()='Click for JS Alert']")).click();
            driver.findElement(By.xpath("//button[text()='Click for JS Confirm']")).click();
        } catch (UnhandledAlertException e) {
            System.out.println("Thrown: " + e.getClass().getSimpleName() + ", alert text: " + e.getAlertText());
            thrown = true;
        } finally {
            driver.quit();
        }
        Classic.check(thrown, "clicking while an alert is open throws UnhandledAlertException");
    }
}
