package io.github.logeshlodi.selenium.lesson04_waits;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.Wait;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.support.BrowserTest;
import io.github.logeshlodi.selenium.support.PracticeSite;

/**
 * Topic 4: waits, the main cure for flaky tests.
 *
 * <ul>
 *   <li>{@code Thread.sleep} waits the full time even when the page is ready, and fails when the
 *       page is slower than you guessed. Don't use it in tests.</li>
 *   <li>An <b>explicit wait</b> ({@code WebDriverWait}) polls a condition until it is true or the
 *       timeout ends. It is the default choice.</li>
 *   <li>An <b>implicit wait</b> makes every {@code findElement} retry until the element exists.
 *       It only checks presence, not visibility, and mixing it with explicit waits makes timeouts
 *       add up. Selenium's docs advise against mixing them.</li>
 *   <li>A {@code FluentWait} is an explicit wait where you also set the polling interval and the
 *       exceptions to ignore.</li>
 * </ul>
 */
@BrowserTest
@DisplayName("Topic 4: waits")
class WaitsTest {

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    void open(WebDriver driver, PracticeSite site) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        driver.get(site.url("waits.html"));
    }

    @Test
    @DisplayName("explicit wait for an element to become visible")
    void waitForVisibility() {
        driver.findElement(By.id("start")).click();

        WebElement greeting = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("finish")));

        assertThat(greeting.getText()).isEqualTo("Hello World!");
        assertThat(wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("loading")))).isTrue();
    }

    @Test
    @DisplayName("wait until a disabled field can be used")
    void waitForClickable() {
        driver.findElement(By.id("enable")).click();

        WebElement field = wait.until(ExpectedConditions.elementToBeClickable(By.id("later")));
        field.sendKeys("ready");

        assertThat(field.getDomProperty("value")).isEqualTo("ready");
    }

    @Test
    @DisplayName("wait for a number of elements")
    void waitForCount() {
        driver.findElement(By.id("add")).click();
        driver.findElement(By.id("add")).click();

        assertThat(wait.until(ExpectedConditions.numberOfElementsToBe(By.cssSelector("#rows li"), 2))).hasSize(2);
    }

    @Test
    @DisplayName("a custom condition written as a lambda")
    void customCondition() {
        driver.findElement(By.id("count")).click();

        // Any function that returns a non-null, non-false value ends the wait.
        String value = wait.until(webDriver -> {
            String text = webDriver.findElement(By.id("counter")).getText();
            return text.equals("5") ? text : null;
        });

        assertThat(value).isEqualTo("5");
    }

    @Test
    @DisplayName("FluentWait with polling interval and ignored exceptions")
    void fluentWait() {
        driver.findElement(By.id("add")).click();

        Wait<WebDriver> fluent = new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(5))
                .pollingEvery(Duration.ofMillis(200))
                .ignoring(NoSuchElementException.class)
                .withMessage("the first row never appeared");

        assertThat(fluent.until(webDriver -> webDriver.findElement(By.cssSelector("#rows li"))).getText()).isEqualTo("Row 1");
    }

    @Test
    @DisplayName("an implicit wait retries findElement until the element exists")
    void implicitWait() {
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(3));
        try {
            driver.findElement(By.id("add")).click();
            assertThat(driver.findElement(By.cssSelector("#rows li")).getText()).isEqualTo("Row 1");
        } finally {
            // Reset it, so it does not slow down every later findElements that expects nothing.
            driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        }
    }

    @Test
    @DisplayName("a wait that never succeeds ends in a TimeoutException")
    void timeout() {
        WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofMillis(500));

        assertThatThrownBy(() -> shortWait.until(ExpectedConditions.visibilityOfElementLocated(By.id("finish"))))
                .isInstanceOf(TimeoutException.class)
                .hasMessageContaining("visibility of element");
    }
}
