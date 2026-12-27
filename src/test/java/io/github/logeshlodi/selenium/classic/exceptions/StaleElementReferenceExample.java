package io.github.logeshlodi.selenium.classic.exceptions;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Exception: {@code StaleElementReferenceException}, from using an element found on a page that
 * has since been replaced (here, the article page replaced the search page). Topic 3, and
 * topic 4: find the element again, or wait with {@code ExpectedConditions.refreshed}.
 *
 * <p>Added: a wait until the old page is really gone ({@code stalenessOf}) and the new one has
 * loaded, so the exception does not depend on how fast the next page loads, and a check that it
 * is thrown and that the fix (finding elements again on the new page) works.
 *
 * <p>Dec 2026: Google shows a bot check to the browser in CI, and its results page no longer let
 * the box be cleared ({@code InvalidElementStateException}). The program now searches for "Agni"
 * on Wikipedia's portal, {@code www.wikipedia.org} ({@code -Dclassic.live=true}), which opens the
 * article, or on its local copy ({@code site/classic/wikipedia}, the default).
 */
public class StaleElementReferenceExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        boolean thrown = false;
        try {
            driver.get(Classic.page("classic/wikipedia/index.html", "https://www.wikipedia.org/"));
            WebElement searchBox = driver.findElement(By.name("search"));
            searchBox.sendKeys("Agni" + Keys.ENTER);
            // Wait until the old page is gone and the new page has loaded; a command sent while
            // the browser is still swapping pages can fail with another error than "stale".
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            wait.until(ExpectedConditions.stalenessOf(searchBox));
            wait.until(ExpectedConditions.titleContains("Agni"));
            wait.until(webDriver -> "complete".equals(((JavascriptExecutor) webDriver).executeScript("return document.readyState")));
            try {
                searchBox.clear();
            } catch (StaleElementReferenceException e) {
                System.out.println("Thrown: " + e.getClass().getSimpleName());
                thrown = true;
            }
            // The fix: find what you need again on the new page
            WebElement heading = driver.findElement(By.id("firstHeading"));
            System.out.println("Found again on the new page: " + heading.getText());
            Classic.checkEquals("Agni", heading.getText(), "the heading found on the new page can be used");
        } finally {
            driver.quit();
        }
        Classic.check(thrown, "the element from the old page throws StaleElementReferenceException");
    }
}
