package io.github.logeshlodi.selenium.lesson27_bidi_network;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.support.PracticeSite;

/**
 * Topic 27: {@link ConsoleGuard}, a console check you can add to every UI test. A page can look
 * fine and still throw JavaScript errors that break the next click; the guard makes those visible.
 */
@Tag("ui")
@DisplayName("Topic 27: console checks with WebDriver BiDi")
class ConsoleChecksTest {

    private WebDriver driver;
    private PracticeSite site;
    private WebDriverWait wait;

    @BeforeEach
    void start() {
        driver = BiDiBrowser.start();
        site = PracticeSite.start();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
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
    @DisplayName("a page that only logs information passes the check")
    void cleanPagePasses() {
        try (ConsoleGuard console = new ConsoleGuard(driver)) {
            driver.get(site.url("network.html"));
            wait.until(ExpectedConditions.textToBe(By.id("status"), "2 products"));

            console.assertNoErrors(); // console.log("Loaded 2 products") is not an error
        }
    }

    @Test
    @DisplayName("an uncaught JavaScript error fails the check, with the error in the message")
    void javaScriptErrorFailsTheCheck() {
        try (ConsoleGuard console = new ConsoleGuard(driver)) {
            driver.get(site.url("console.html"));
            driver.findElement(By.id("log")).click();
            driver.findElement(By.id("fail")).click();

            wait.until(d -> !console.errors().isEmpty());
            assertThat(console.errors()).singleElement().asString()
                    .startsWith("JavaScript exception: ")
                    .contains("Price is undefined");
            assertThatThrownBy(console::assertNoErrors)
                    .isInstanceOf(AssertionError.class)
                    .hasMessageContaining("The page logged 1 error(s)")
                    .hasMessageContaining("Price is undefined");
        }
    }
}
