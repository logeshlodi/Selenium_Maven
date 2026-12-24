package com.lodi.selenium.classic.seleniumExceptionsExamples;

import org.openqa.selenium.By;
import org.openqa.selenium.UnhandledAlertException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import com.lodi.selenium.classic.Classic;

/**
 * Exception: {@code UnhandledAlertException}, from clicking on the page while an alert is open.
 * Topic 8 (alerts): switch to the alert and accept or dismiss it first. By default Selenium 4
 * dismisses the alert and throws ({@code unhandledPromptBehavior} "dismiss and notify").
 *
 * <p>Checks that the exception is thrown. Runs on a local copy of LeafGround's alert page by
 * default; {@code -Dclassic.live=true} opens LeafGround.
 */
public class UnhandledAlertExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        boolean thrown = false;
        try {
            driver.get(Classic.page("classic/leafground/Alert.html", "http://www.leafground.com/pages/Alert.html"));
            driver.findElement(By.xpath("//button[contains(text(),'Alert Box')]")).click();
            driver.findElement(By.xpath("//*[@id='contentblock']/section/div[1]/div/div/label")).click();
        } catch (UnhandledAlertException e) {
            System.out.println("Thrown: " + e.getClass().getSimpleName() + ", alert text: " + e.getAlertText());
            thrown = true;
        } finally {
            driver.quit();
        }
        Classic.check(thrown, "clicking while an alert is open throws UnhandledAlertException");
    }
}
