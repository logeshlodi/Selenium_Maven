package io.github.logeshlodi.selenium.lesson07_windows;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WindowType;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.support.BrowserTest;
import io.github.logeshlodi.selenium.support.PracticeSite;

/**
 * Topic 7: windows and tabs. Each one has a handle (an id string). Selenium stays in the
 * current window until you switch, even when a click opened a new one.
 */
@BrowserTest
@DisplayName("Topic 7: windows and tabs")
class WindowsTest {

    private WebDriver driver;
    private PracticeSite site;
    private WebDriverWait wait;

    @BeforeEach
    void open(WebDriver driver, PracticeSite site) {
        this.driver = driver;
        this.site = site;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        driver.get(site.url("windows.html"));
    }

    @Test
    @DisplayName("switch to the tab a link opened, then back")
    void linkOpensTab() {
        String original = driver.getWindowHandle();
        driver.findElement(By.id("new-tab")).click();
        wait.until(ExpectedConditions.numberOfWindowsToBe(2));

        switchToOtherThan(original);
        wait.until(ExpectedConditions.titleIs("Welcome: Practice Travels"));

        driver.close(); // close() closes the current window; quit() would end the whole session.
        driver.switchTo().window(original);
        assertThat(driver.getTitle()).isEqualTo("Windows and tabs");
    }

    @Test
    @DisplayName("a popup window from JavaScript")
    void popup() {
        String original = driver.getWindowHandle();
        driver.findElement(By.id("popup")).click();
        wait.until(ExpectedConditions.numberOfWindowsToBe(2));

        switchToOtherThan(original);
        assertThat(wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("inner-text"))).getText())
                .isEqualTo("Hello from the inner frame");
    }

    @Test
    @DisplayName("open a new tab or window yourself (Selenium 4)")
    void newWindowFromSelenium() {
        driver.switchTo().newWindow(WindowType.TAB);
        driver.get(site.url("welcome.html"));
        assertThat(driver.getWindowHandles()).hasSize(2);
        assertThat(driver.getTitle()).isEqualTo("Welcome: Practice Travels");

        driver.switchTo().newWindow(WindowType.WINDOW);
        assertThat(driver.getWindowHandles()).hasSize(3);
    }

    private void switchToOtherThan(String original) {
        Set<String> handles = driver.getWindowHandles();
        for (String handle : handles) {
            if (!handle.equals(original)) {
                driver.switchTo().window(handle);
                return;
            }
        }
        throw new IllegalStateException("No second window among " + handles);
    }
}
