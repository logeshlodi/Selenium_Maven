package io.github.logeshlodi.selenium.lesson06_frames;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.support.BrowserTest;
import io.github.logeshlodi.selenium.support.PracticeSite;

/**
 * Topic 6: iframes. An iframe is a separate document; Selenium only sees one document at a time.
 * Switch into the frame, work there, and switch back with {@code parentFrame()} (one level up)
 * or {@code defaultContent()} (the top page).
 */
@BrowserTest
@DisplayName("Topic 6: frames")
class FramesTest {

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    void open(WebDriver driver, PracticeSite site) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        driver.get(site.url("frames.html"));
    }

    @Test
    @DisplayName("an element inside a frame is not found from the top page")
    void notVisibleFromTop() {
        assertThat(driver.findElements(By.id("outer-heading"))).isEmpty();
    }

    @Test
    @DisplayName("switch by name or id, work inside, switch back")
    void switchByName() {
        // Waits for the frame to load and switches to it in one step.
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt("outer"));
        driver.findElement(By.id("outer-input")).sendKeys("typed inside a frame");
        assertThat(driver.findElement(By.id("outer-heading")).getText()).isEqualTo("Outer frame");

        driver.switchTo().defaultContent();
        assertThat(driver.findElement(By.id("top-heading")).getText()).isEqualTo("Frames");
    }

    @Test
    @DisplayName("nested frames: switch by element, then one level up")
    void nestedFrames() {
        driver.switchTo().frame(driver.findElement(By.id("outer-frame")));
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(By.id("inner-frame")));
        assertThat(driver.findElement(By.id("inner-text")).getText()).isEqualTo("Hello from the inner frame");

        driver.switchTo().parentFrame();
        assertThat(driver.findElement(By.id("outer-heading")).getText()).isEqualTo("Outer frame");
    }

    @Test
    @DisplayName("switch by index (fragile: the order of frames can change)")
    void switchByIndex() {
        driver.switchTo().frame(0);
        assertThat(driver.findElement(By.id("outer-heading")).isDisplayed()).isTrue();
    }
}
