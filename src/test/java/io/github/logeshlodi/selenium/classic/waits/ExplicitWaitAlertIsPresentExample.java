package io.github.logeshlodi.selenium.classic.waits;

import java.time.Duration;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Explicit wait for an alert that appears after a delay: {@code ExpectedConditions.alertIsPresent()}
 * returns the alert, so no separate {@code switchTo().alert()} is needed. Topic 4 (waits) and
 * topic 8 (alerts). The wait gives up with a {@code TimeoutException} after 30 seconds.
 *
 * <p>Checks the alert's text. Runs on a local copy of LetCode's waits page by default, where the
 * alert comes 2 seconds after the click; {@code -Dclassic.live=true} opens letcode.in.
 */
public class ExplicitWaitAlertIsPresentExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.get(Classic.page("classic/letcode/waits.html", "https://letcode.in/waits"));
            driver.findElement(By.id("accept")).click();
            Alert alert = new WebDriverWait(driver, Duration.ofSeconds(30))
                    .until(ExpectedConditions.alertIsPresent());
            String text = alert.getText();
            System.out.println(text);
            alert.accept();
            Classic.check(text != null && !text.isBlank(), "the wait returned the alert: " + text);
        } finally {
            driver.quit();
        }
    }
}
