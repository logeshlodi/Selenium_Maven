package io.github.logeshlodi.selenium.classic.advanced;

import java.nio.file.Path;
import java.time.Duration;
import java.util.Optional;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Test a Chrome extension's popup and options pages: a dictionary extension looks up a word,
 * the options page switches the language, and the lookup runs again. Topic 1 (browser options).
 *
 * <p>The {@code .crx} file is a third-party extension and is not in the repository. Pass its
 * path with {@code -Dextension.dictionary=Extension/DictionaryExtensionExample.crx}; without it the
 * program prints "Skipped: needs ..." and stops (CI has no such file). {@code Thread.sleep(5000)}
 * became an explicit wait, and each lookup is checked.
 */
public class DictionaryExtensionExample {

    private static final String EXTENSION = "chrome-extension://mgijmajocgfcbeboacabfgobmjgjcoja/";

    public static void main(String[] args) {
        Optional<Path> crx = Classic.fileFromProperty("extension.dictionary", "the dictionary extension (.crx)");
        if (crx.isEmpty()) {
            return;
        }
        ChromeOptions chromeOptions = Classic.chromeOptions();
        chromeOptions.addExtensions(crx.get().toFile());
        ChromeDriver driver = new ChromeDriver(chromeOptions);
        try {
            getData(driver);
            // options page
            driver.get(EXTENSION + "options.html");
            WebElement languageSelector = driver.findElement(By.id("language-selector"));
            new Select(languageSelector).selectByVisibleText("Hindi");
            driver.findElement(By.id("save-btn")).click();
            getData(driver);
        } finally {
            driver.quit();
        }
    }

    private static void getData(ChromeDriver driver) {
        // popup page
        driver.get(EXTENSION + "browser_action.html");
        driver.findElement(By.id("query-field")).sendKeys("define");
        driver.findElement(By.id("define-btn")).click();
        String text = new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.className("headword")))
                .getText();
        System.out.println(text);
        Classic.check(!text.isBlank(), "the extension looked up the word: " + text);
    }
}
