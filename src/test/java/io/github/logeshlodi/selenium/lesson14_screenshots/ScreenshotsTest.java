package io.github.logeshlodi.selenium.lesson14_screenshots;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.Map;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chromium.ChromiumDriver;
import org.openqa.selenium.firefox.HasFullPageScreenshot;

import io.github.logeshlodi.selenium.support.BrowserTest;
import io.github.logeshlodi.selenium.support.PracticeSite;

/**
 * Topic 14: screenshots. Selenium takes screenshots of the visible window and of one element.
 * Full-page screenshots come from Firefox directly and from Chrome and Edge through the
 * DevTools protocol. AShot, a library from the Selenium 2 days, did this before; it is no
 * longer maintained, so these tests do not use it. The classic program
 * {@code classic.screenshots.FullPageAShotExample} keeps it for comparison.
 *
 * <p>Screenshots go to target/screenshots. The {@code BrowserExtension} also saves one
 * automatically when a test fails.
 */
@BrowserTest
@DisplayName("Topic 14: screenshots")
class ScreenshotsTest {

    private static final Path FOLDER = Path.of("target", "screenshots");

    private WebDriver driver;

    @BeforeEach
    void open(WebDriver driver, PracticeSite site) throws IOException {
        this.driver = driver;
        Files.createDirectories(FOLDER);
        driver.get(site.url("tables.html"));
    }

    @Test
    @DisplayName("screenshot of the visible window")
    void windowScreenshot() throws IOException {
        byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);

        Files.write(FOLDER.resolve("window.png"), png);
        assertThat(ImageIO.read(new ByteArrayInputStream(png)).getWidth()).isPositive();
    }

    @Test
    @DisplayName("screenshot of one element")
    void elementScreenshot() throws IOException {
        byte[] png = driver.findElement(By.id("employees")).getScreenshotAs(OutputType.BYTES);

        Files.write(FOLDER.resolve("employees-table.png"), png);
        int windowWidth = ((Long) ((JavascriptExecutor) driver).executeScript("return window.innerWidth;")).intValue();
        assertThat(ImageIO.read(new ByteArrayInputStream(png)).getWidth()).isLessThan(windowWidth);
    }

    @Test
    @DisplayName("full-page screenshot, taller than the window")
    void fullPageScreenshot(PracticeSite site) throws IOException {
        driver.get(site.url("long-page.html"));
        byte[] png;
        if (driver instanceof HasFullPageScreenshot firefox) {
            png = firefox.getFullPageScreenshotAs(OutputType.BYTES);
        } else if (driver instanceof ChromiumDriver chromium) {
            Map<String, Object> result = chromium.executeCdpCommand("Page.captureScreenshot",
                    Map.of("format", "png", "captureBeyondViewport", true));
            png = Base64.getDecoder().decode((String) result.get("data"));
        } else {
            assumeTrue(false, "Full-page screenshots need Firefox, Chrome or Edge");
            return;
        }

        Files.write(FOLDER.resolve("full-page.png"), png);
        long windowHeight = (Long) ((JavascriptExecutor) driver).executeScript("return window.innerHeight;");
        assertThat(ImageIO.read(new ByteArrayInputStream(png)).getHeight()).isGreaterThan((int) windowHeight);
    }
}
