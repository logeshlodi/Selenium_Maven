package io.github.logeshlodi.selenium.lesson08_alerts;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.support.BrowserTest;
import io.github.logeshlodi.selenium.support.PracticeSite;

/**
 * Topic 8: JavaScript alert, confirm and prompt dialogs. They block the page until handled;
 * any other command while one is open throws {@code UnhandledAlertException}.
 * Wait for the dialog with {@code alertIsPresent()} instead of switching straight away.
 */
@BrowserTest
@DisplayName("Topic 8: alerts")
class AlertsTest {

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    void open(WebDriver driver, PracticeSite site) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        driver.get(site.url("alerts.html"));
    }

    @Test
    @DisplayName("read and accept an alert")
    void alert() {
        driver.findElement(By.id("alert")).click();
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());

        assertThat(alert.getText()).isEqualTo("Saved!");
        alert.accept();

        assertThat(driver.findElement(By.id("result")).getText()).isEqualTo("Alert closed");
    }

    @Test
    @DisplayName("dismiss a confirm")
    void confirm() {
        driver.findElement(By.id("confirm")).click();
        wait.until(ExpectedConditions.alertIsPresent()).dismiss();

        assertThat(driver.findElement(By.id("result")).getText()).isEqualTo("You pressed Cancel");
    }

    @Test
    @DisplayName("type into a prompt")
    void prompt() {
        driver.findElement(By.id("prompt")).click();
        Alert prompt = wait.until(ExpectedConditions.alertIsPresent());
        prompt.sendKeys("Logesh");
        prompt.accept();

        assertThat(driver.findElement(By.id("result")).getText()).isEqualTo("Hello Logesh");
    }
}
