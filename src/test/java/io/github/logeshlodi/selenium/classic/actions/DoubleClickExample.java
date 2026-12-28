package io.github.logeshlodi.selenium.classic.actions;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * The mouse with {@code Actions}: double-click, right-click (context click), hover and drag and
 * drop on one page, each answered by the page in a status line. Topic 5 (actions). Compare
 * {@link RightClickExample} (right-click answered by an alert) and {@link MoveToElementExample}.
 *
 * <p>Checks the status the page writes after each action: "double-clicked", "context-clicked",
 * "hovered" and "dropped".
 *
 * <p>Dec 2026 (control coverage): new program; no classic program double-clicked. It uses the page
 * Selenium's own documentation uses for mouse actions,
 * {@code www.selenium.dev/selenium/web/mouse_interaction.html} ({@code -Dclassic.live=true}), or its
 * local copy {@code site/classic/seleniumdev/mouse_interaction.html} (the default).
 */
public class DoubleClickExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.get(Classic.page("classic/seleniumdev/mouse_interaction.html", "https://www.selenium.dev/selenium/web/mouse_interaction.html"));
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            Actions actions = new Actions(driver);
            WebElement clickable = driver.findElement(By.id("clickable"));

            actions.doubleClick(clickable).perform();
            wait.until(ExpectedConditions.textToBe(By.id("click-status"), "double-clicked"));
            Classic.checkEquals("double-clicked", driver.findElement(By.id("click-status")).getText(), "doubleClick()");

            actions.contextClick(clickable).perform();
            wait.until(ExpectedConditions.textToBe(By.id("click-status"), "context-clicked"));
            Classic.checkEquals("context-clicked", driver.findElement(By.id("click-status")).getText(), "contextClick() (right-click)");

            actions.moveToElement(driver.findElement(By.id("hover"))).perform();
            wait.until(ExpectedConditions.textToBe(By.id("move-status"), "hovered"));
            Classic.checkEquals("hovered", driver.findElement(By.id("move-status")).getText(), "moveToElement() (hover)");

            actions.dragAndDrop(driver.findElement(By.id("draggable")), driver.findElement(By.id("droppable"))).perform();
            wait.until(ExpectedConditions.textToBe(By.id("drop-status"), "dropped"));
            Classic.checkEquals("dropped", driver.findElement(By.id("drop-status")).getText(), "dragAndDrop()");
        } finally {
            driver.quit();
        }
    }
}
