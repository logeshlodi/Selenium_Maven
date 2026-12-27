package io.github.logeshlodi.selenium.classic.advanced;

import java.nio.file.Path;
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.webextension.WebExtension;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Test a Chrome extension: load it into the browser, then open the extension's own page by its
 * {@code chrome-extension://<id>/} address and drive it like any web page. Topic 1 (browser options).
 *
 * <p>Dec 2026: the program used to load a third-party weather extension from a {@code .crx} file
 * that was never in the repository, so it could not run anywhere but the laptop, and current
 * Chrome would not load it anyway. It now loads {@code src/test/resources/extensions/weather-panel},
 * a tiny Manifest V3 extension written for this repository (a popup with a place, a sample
 * reading and a search box), so it runs in CI. The steps and checks are the same as before.
 *
 * <p>The old way, which branded Chrome 137 and later ignore (it relies on {@code --load-extension}):
 * <pre>{@code
 * ChromeOptions chromeOptions = new ChromeOptions();
 * op.addExtensions(new File("Extension/AutomateWeatherApp.crx"));
 * ChromeDriver driver = new ChromeDriver(op);
 * driver.get("chrome-extension://ngeokhpbgoadbpdpnplcminbjhdecjeb/popup.html"); // the id came with the .crx
 * }</pre>
 * The new way installs the unpacked folder over WebDriver BiDi after the browser has started, and
 * Chrome answers with the extension's id (see {@link Classic#chromeOptionsForExtensions()}).
 */
public class WeatherExtensionExample {

    public static void main(String[] args) {
        Path extension = Classic.extensionFolder("weather-panel");
        ChromeOptions chromeOptions = Classic.chromeOptionsForExtensions();

        ChromeDriver driver = new ChromeDriver(chromeOptions);
        try {
            WebExtension weather = driver.installWebExtension(extension);
            System.out.println("Installed the extension with id " + weather.getId());
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
            driver.get("chrome-extension://" + weather.getId() + "/popup.html");

            WebElement location = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("location")));
            String defaultLocation = location.getText();
            System.out.println(defaultLocation);

            driver.findElement(By.id("search_popup_page")).click();
            WebElement search = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//input[@aria-label='Enter the city or ZIP code']")));
            search.sendKeys("Bangalore, Karnataka, India");
            search.sendKeys(Keys.ENTER);

            // Wait for the location text to change instead of sleeping.
            wait.until(ExpectedConditions.not(ExpectedConditions.textToBePresentInElement(location, defaultLocation)));
            String reading = driver.findElement(By.id("reading")).getText();
            System.out.println(location.getText() + ": " + reading);
            Classic.check(location.getText().startsWith("Bangalore"), "the extension shows the searched location: " + location.getText());
            Classic.check(reading.contains("°C"), "the extension shows a reading for it: " + reading);
        } finally {
            driver.quit();
        }
    }
}
