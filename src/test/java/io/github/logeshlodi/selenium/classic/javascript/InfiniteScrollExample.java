package io.github.logeshlodi.selenium.classic.javascript;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Infinite scroll: a page that loads more content each time you reach its end. Scroll to the
 * bottom, wait for the new block, and repeat until there is enough. Topic 9 (JavaScript and
 * scrolling). Compare {@link ScrollWithJavaScriptExample} (a page of fixed length).
 *
 * <p>What it teaches: count the blocks before scrolling and wait for the count to grow, instead
 * of sleeping; stop after a fixed number of rounds, because an infinite page has no end to wait
 * for. Two ways to scroll: JavaScript ({@code window.scrollTo}) and the Actions wheel
 * ({@code scrollByAmount}, Selenium 4).
 *
 * <p>Dec 2026 (control coverage): new program. It uses
 * {@code the-internet.herokuapp.com/infinite_scroll} ({@code -Dclassic.live=true}), which adds a
 * paragraph each time the window reaches the bottom, or its local copy
 * {@code site/classic/theinternet/infinite_scroll.html} (the default).
 */
public class InfiniteScrollExample {

    private static final By BLOCKS = By.cssSelector(".jscroll-added");

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.get(Classic.page("classic/theinternet/infinite_scroll.html", "https://the-internet.herokuapp.com/infinite_scroll"));
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            JavascriptExecutor js = (JavascriptExecutor) driver;
            wait.until(d -> !d.findElements(BLOCKS).isEmpty());
            int start = driver.findElements(BLOCKS).size();
            System.out.println("Blocks when the page opens: " + start);

            // Way 1: JavaScript scrolls to the very bottom, three rounds. The scroll is inside the wait:
            // if the page was still busy adding the last block when we scrolled, it missed that scroll,
            // so each check of the wait scrolls again (up a little, then to the bottom).
            for (int round = 1; round <= 3; round++) {
                int before = driver.findElements(BLOCKS).size();
                wait.until(d -> {
                    js.executeScript("window.scrollBy(0, -300); window.scrollTo(0, document.body.scrollHeight);");
                    return d.findElements(BLOCKS).size() > before;
                });
                System.out.println("Round " + round + ": " + driver.findElements(BLOCKS).size() + " blocks");
            }

            // Way 2: the mouse wheel (Selenium 4), a page height at a time
            int before = driver.findElements(BLOCKS).size();
            wait.until(d -> {
                js.executeScript("window.scrollBy(0, -300);");
                long height = (Long) js.executeScript("return document.body.scrollHeight;");
                new Actions(d).scrollByAmount(0, (int) Math.min(height, Integer.MAX_VALUE)).perform();
                return d.findElements(BLOCKS).size() > before;
            });

            int end = driver.findElements(BLOCKS).size();
            Classic.check(end >= start + 4, "four scrolls loaded at least four more blocks (" + start + " -> " + end + ")");
            long scrolled = (Long) js.executeScript("return Math.round(window.scrollY);");
            Classic.check(scrolled > 0, "the window is scrolled down (" + scrolled + " px)");
        } finally {
            driver.quit();
        }
    }
}
