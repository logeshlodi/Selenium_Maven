package io.github.logeshlodi.selenium.classic.advanced;

import java.nio.file.Path;
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.webextension.WebExtension;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Test a Chrome extension's popup and options pages: a dictionary extension looks up a word,
 * the options page switches the language, and the lookup runs again. Topic 1 (browser options).
 *
 * <p>Dec 2026: the program used to load a third-party dictionary extension from a {@code .crx}
 * file that was never in the repository, so it was skipped everywhere but the laptop, and current
 * Chrome would not load it anyway. It now loads {@code src/test/resources/extensions/word-lookup},
 * a tiny Manifest V3 extension written for this repository with the same pages and element ids
 * ({@code query-field}, {@code define-btn}, {@code headword}, {@code language-selector},
 * {@code save-btn}), so it runs in CI. It also checks that the second lookup is in Hindi.
 *
 * <p>The old way, which branded Chrome 137 and later ignore (it relies on {@code --load-extension}):
 * <pre>{@code
 * ChromeOptions chromeOptions = new ChromeOptions();
 * opt.addExtensions(new File("Extension/ChromeExtDictionary.crx"));
 * ChromeDriver driver = new ChromeDriver(chromeOptions);
 * driver.get("chrome-extension://mgijmajocgfcbeboacabfgobmjgjcoja/browser_action.html");
 * }</pre>
 * The new way installs the unpacked folder over WebDriver BiDi after the browser has started, and
 * Chrome answers with the extension's id (see {@link Classic#chromeOptionsForExtensions()}).
 */
public class DictionaryExtensionExample {

    public static void main(String[] args) {
        Path extension = Classic.extensionFolder("word-lookup");
        ChromeOptions chromeOptions = Classic.chromeOptionsForExtensions();
        ChromeDriver driver = new ChromeDriver(chromeOptions);
        try {
            WebExtension dictionary = driver.installWebExtension(extension);
            String extensionBase = "chrome-extension://" + dictionary.getId() + "/";
            System.out.println("Installed the extension at " + extensionBase);

            String english = getData(driver, extensionBase);
            Classic.check(english.contains("(English)"), "the first lookup is in English: " + english);

            // options page
            driver.get(extensionBase + "options.html");
            WebElement languageSelector = driver.findElement(By.id("language-selector"));
            new Select(languageSelector).selectByVisibleText("Hindi");
            driver.findElement(By.id("save-btn")).click();
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.textToBePresentInElementLocated(By.id("status"), "Saved"));

            String hindi = getData(driver, extensionBase);
            Classic.check(hindi.contains("(Hindi)"), "after saving the option, the lookup is in Hindi: " + hindi);
        } finally {
            driver.quit();
        }
    }

    private static String getData(ChromeDriver driver, String extensionBase) {
        // popup page
        driver.get(extensionBase + "popup.html");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        // The popup reads the saved language when it opens; wait until it shows it.
        wait.until(ExpectedConditions.not(ExpectedConditions.textToBe(By.id("language"), "")));
        driver.findElement(By.id("query-field")).sendKeys("define");
        driver.findElement(By.id("define-btn")).click();
        String text = wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("headword"))).getText();
        String meaning = driver.findElement(By.className("definition")).getText();
        System.out.println(text + ": " + meaning);
        Classic.check(!text.isBlank() && !meaning.isBlank(), "the extension looked up the word: " + text);
        return text;
    }
}
