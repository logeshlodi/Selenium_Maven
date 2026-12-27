package io.github.logeshlodi.selenium.lesson18_bidi;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.bidi.log.ConsoleLogEntry;
import org.openqa.selenium.bidi.log.JavascriptLogEntry;
import org.openqa.selenium.bidi.module.LogInspector;
import org.openqa.selenium.chromium.ChromiumOptions;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.AbstractDriverOptions;

import io.github.logeshlodi.selenium.support.Browser;
import io.github.logeshlodi.selenium.support.PracticeSite;

/**
 * Topic 18: WebDriver BiDi, the new two-way protocol (Selenium 4.x). Classic WebDriver only
 * answers questions; with BiDi the browser also sends events, such as console messages and
 * JavaScript errors, while the test runs.
 *
 * <p>A common enterprise use: fail a UI test when the page logs a JavaScript error, which a
 * user would never notice but which often hides a real bug. BiDi is the W3C standard that
 * replaces the Chrome-only DevTools (CDP) APIs. Turn it on with {@code enableBiDi()}.
 */
@Tag("ui")
@DisplayName("Topic 18: WebDriver BiDi")
class BiDiConsoleTest {

    private WebDriver driver;
    private PracticeSite site;

    @BeforeEach
    void start() {
        Browser browser = Browser.configured();
        AbstractDriverOptions<?> options = browser.options(Browser.headless());
        if (options instanceof ChromiumOptions<?> chromium) {
            chromium.enableBiDi();
        } else if (options instanceof FirefoxOptions firefox) {
            firefox.enableBiDi();
        }
        driver = browser.start(options);
        site = PracticeSite.start();
    }

    @AfterEach
    void stop() {
        if (driver != null) {
            driver.quit();
        }
        if (site != null) {
            site.close();
        }
    }

    @Test
    @DisplayName("listen to console messages")
    void consoleMessages() throws Exception {
        try (LogInspector logs = new LogInspector(driver)) {
            CompletableFuture<ConsoleLogEntry> entry = new CompletableFuture<>();
            logs.onConsoleEntry(entry::complete);

            driver.get(site.url("console.html"));
            driver.findElement(By.id("log")).click();

            assertThat(entry.get(10, TimeUnit.SECONDS).getText()).isEqualTo("Order 42 saved");
        }
    }

    @Test
    @DisplayName("catch a JavaScript error on the page")
    void javaScriptErrors() throws Exception {
        try (LogInspector logs = new LogInspector(driver)) {
            CompletableFuture<JavascriptLogEntry> error = new CompletableFuture<>();
            logs.onJavaScriptException(error::complete);

            driver.get(site.url("console.html"));
            driver.findElement(By.id("fail")).click();

            assertThat(error.get(10, TimeUnit.SECONDS).getText()).contains("Price is undefined");
        }
    }
}
