package com.lodi.selenium.classic.seleniumExceptionsExamples;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.lodi.selenium.classic.Classic;

/**
 * Exception: {@code StaleElementReferenceException}, from using an element found on a page that
 * has since been replaced (here, Google's results page replaced the home page). Topic 3, and
 * topic 4: find the element again, or wait with {@code ExpectedConditions.refreshed}.
 *
 * <p>Added: a wait until the old page is really gone ({@code stalenessOf}) and the new one has
 * loaded, so the exception
 * does not depend on how fast the results load, and a check that it is thrown and that the fix
 * (finding the box again) works. Runs on a local copy of Google by default;
 * {@code -Dclassic.live=true} opens Google.
 */
public class StaleElementReferenceExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        boolean thrown = false;
        try {
            driver.get(Classic.page("classic/google/index.html", "https://www.google.co.in"));
            WebElement searchBox = driver.findElement(By.name("q"));
            searchBox.sendKeys("Agni" + Keys.ENTER);
            // Wait until the old page is gone and the results page has loaded; a command sent while
            // the browser is still swapping pages can fail with another error than "stale".
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            wait.until(ExpectedConditions.stalenessOf(searchBox));
            wait.until(ExpectedConditions.titleContains("Agni"));
            wait.until(d -> "complete".equals(((org.openqa.selenium.JavascriptExecutor) d).executeScript("return document.readyState")));
            try {
                searchBox.clear();
            } catch (StaleElementReferenceException e) {
                System.out.println("Thrown: " + e.getClass().getSimpleName());
                thrown = true;
            }
            // The fix: find it again on the new page
            WebElement searchBox1 = driver.findElement(By.name("q"));
            searchBox1.clear();
            Classic.checkEquals("", searchBox1.getDomProperty("value"), "the box found again on the new page can be used");
        } finally {
            driver.quit();
        }
        Classic.check(thrown, "the element from the old page throws StaleElementReferenceException");
    }
}
