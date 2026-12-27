package io.github.logeshlodi.selenium.classic.interview;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Interview question: highlight (flash) an element with JavaScript, as frameworks do before a
 * screenshot. Topic 9 (JavaScript executor).
 *
 * <p>{@code ChromeDriver} itself has {@code executeScript}, so no cast to
 * {@code JavascriptExecutor} is needed here; {@code lesson09_javascript/JavaScriptExecutorTest} shows
 * the cast that works with every browser. The short pauses are the flashing effect itself, not a
 * wait for the page, so they stay. Checks the style the last flash left on the search button.
 *
 * <p>Dec 2026: Google renamed its search button (no {@code name="btnK"} any more) and shows a bot
 * check to the browser in CI. The program now flashes the search button of Wikipedia's portal,
 * {@code www.wikipedia.org} ({@code -Dclassic.live=true}), or of its local copy
 * ({@code site/classic/wikipedia}, the default).
 */
public class HighlightElementExample {

    public static void main(String[] args) throws InterruptedException {
        ChromeDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.get(Classic.page("classic/wikipedia/index.html", "https://www.wikipedia.org/"));
            WebElement button = driver.findElement(By.cssSelector("#search-form button[type='submit']"));
            for (int i = 0; i <= 10; i++) {
                driver.executeScript("arguments[0].setAttribute('style', 'background: yellow; border: 2px solid red;');", button);
                Thread.sleep(250); // part of the visual effect, not a wait
                driver.executeScript("arguments[0].setAttribute('style','background: red');", button);
                Thread.sleep(250);
            }
            Classic.checkEquals("background: red", button.getDomAttribute("style"), "the button's style after flashing");
        } finally {
            driver.quit();
        }
    }
}
