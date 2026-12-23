package com.lodi.selenium.t05_actions;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.lodi.selenium.support.BrowserTest;
import com.lodi.selenium.support.PracticeSite;

/**
 * Topic 5: mouse and keyboard with the {@link Actions} class.
 *
 * <p>{@code Actions} builds a chain of low-level input steps and sends them with
 * {@code perform()}. Without {@code perform()} nothing happens: a common mistake.
 * Keyboard shortcuts use {@code Keys.CONTROL}; on macOS the same shortcut is {@code Keys.COMMAND}.
 */
@BrowserTest
@DisplayName("Topic 5: mouse and keyboard actions")
class ActionsTest {

    private WebDriver driver;
    private Actions actions;

    @BeforeEach
    void open(WebDriver driver, PracticeSite site) {
        this.driver = driver;
        this.actions = new Actions(driver);
        driver.get(site.url("actions.html"));
    }

    @Test
    @DisplayName("hover opens a menu")
    void hover() {
        actions.moveToElement(driver.findElement(By.id("menu"))).perform();

        assertThat(new WebDriverWait(driver, Duration.ofSeconds(3))
                .until(ExpectedConditions.visibilityOfElementLocated(By.id("laptops"))).getText()).isEqualTo("Laptops");
    }

    @Test
    @DisplayName("double click and right click")
    void doubleAndRightClick() {
        actions.doubleClick(driver.findElement(By.id("double"))).perform();
        try { Thread.sleep(500); } catch (InterruptedException e) { throw new RuntimeException(e); }
        System.out.println("DEBUGLOG rect=" + driver.findElement(By.id("double")).getRect().getX() + "," + driver.findElement(By.id("double")).getRect().getY() + " log=" + ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("return window.mouseLog.join(' | ')") + " TEXT=" + driver.findElement(By.id("mouse-result")).getText() + " CONTENT=" + ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("return document.getElementById('mouse-result').textContent"));
        // The page updates in an event handler; wait for the text rather than reading it at once.
        assertThat(resultBecomes("Double click")).isTrue();

        actions.contextClick(driver.findElement(By.id("context"))).perform();
        assertThat(resultBecomes("Right click")).isTrue();
    }

    private boolean resultBecomes(String text) {
        return new WebDriverWait(driver, Duration.ofSeconds(3))
                .until(ExpectedConditions.textToBe(By.id("mouse-result"), text));
    }

    @Test
    @DisplayName("keyboard shortcuts: hold a key while pressing another")
    void keyboard() {
        WebElement field = driver.findElement(By.id("keys"));
        field.sendKeys("some text");

        actions.click(field).keyDown(Keys.CONTROL).sendKeys("a").keyUp(Keys.CONTROL).perform();
        assertThat(driver.findElement(By.id("key-result")).getText()).isEqualTo("Select all");

        // The same idea with sendKeys on the element: Keys.chord presses the keys together.
        field.sendKeys(Keys.chord(Keys.SHIFT, Keys.ENTER));
        assertThat(driver.findElement(By.id("key-result")).getText()).isEqualTo("Shift+Enter");
    }

    @Test
    @DisplayName("drag and drop")
    void dragAndDrop() {
        WebElement card = driver.findElement(By.id("card"));
        WebElement done = driver.findElement(By.id("done"));

        actions.dragAndDrop(card, done).perform();

        assertThat(driver.findElement(By.id("drop-result")).getText()).isEqualTo("The card is in Done");
    }

    @Test
    @DisplayName("drag and drop step by step")
    void dragAndDropStepByStep() {
        // What dragAndDrop does inside: press, move, release. Useful when a page needs a pause
        // or an extra move before it accepts the drop.
        actions.clickAndHold(driver.findElement(By.id("card")))
                .moveToElement(driver.findElement(By.id("done")))
                .pause(Duration.ofMillis(100))
                .release()
                .perform();

        assertThat(driver.findElement(By.id("drop-result")).getText()).isEqualTo("The card is in Done");
    }
}
