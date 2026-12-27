package io.github.logeshlodi.selenium.classic.advanced;

import java.nio.file.Path;
import java.time.Duration;
import java.util.Optional;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Test a Chrome extension: load a {@code .crx} file with {@code ChromeOptions.addExtensions},
 * then open the extension's own page by its {@code chrome-extension://<id>/} address.
 * Topic 1 (browser options).
 *
 * <p>The {@code .crx} file is a third-party weather extension and is not in the repository.
 * Download it yourself and pass its path:
 * {@code -Dextension.weather=Extension/WeatherExtensionExample.crx}. Without it the program says so
 * and stops. The extension id in the address belongs to that extension. Chrome loads extensions
 * only with a visible window (or {@code --headless=new}). The {@code Thread.sleep} calls became
 * explicit waits. Without the file the program prints "Skipped: needs ..." (CI has no such file),
 * and with it it checks that the extension shows the searched location.
 */
public class WeatherExtensionExample {

    public static void main(String[] args) {
        Optional<Path> crx = Classic.fileFromProperty("extension.weather", "the weather extension (.crx)");
        if (crx.isEmpty()) {
            return;
        }
        ChromeOptions chromeOptions = Classic.chromeOptions();
        chromeOptions.addExtensions(crx.get().toFile());

        ChromeDriver driver = new ChromeDriver(chromeOptions);
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
            driver.get("chrome-extension://ngeokhpbgoadbpdpnplcminbjhdecjeb/popup.html");

            WebElement location = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("location")));
            String defaultLocation = location.getText();
            System.out.println(defaultLocation);

            driver.findElement(By.id("search_popup_page")).click();
            WebElement search = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//input[@aria-label='Enter the city or ZIP code']")));
            search.sendKeys("Bangalore, Karnataka, India");
            search.sendKeys(Keys.ENTER, Keys.ENTER);

            // Wait for the location text to change instead of sleeping.
            wait.until(ExpectedConditions.not(ExpectedConditions.textToBePresentInElement(location, defaultLocation)));
            System.out.println(location.getText());
            Classic.check(!location.getText().equals(defaultLocation), "the extension shows the searched location: " + location.getText());
        } finally {
            driver.quit();
        }
    }
}
