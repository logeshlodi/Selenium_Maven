package io.github.logeshlodi.selenium.classic.interview;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Interview question: type into a search box, read the auto-suggestions and click the one that
 * contains a word. Topics 2 (findElements) and 4 (waits). (Laptop name: {@code GetGoogleSuggestions}.)
 *
 * <p>Changed for Selenium 4: {@code Thread.sleep(5000)} became an explicit wait for the
 * suggestion list, and the browser quits in {@code finally}. The tested way to read a list is
 * {@code lesson02_locators/LocatorsTest}. Checks that clicking the suggestion opened its article.
 *
 * <p>Dec 2026: Google now shows a bot check ("unusual traffic") to the browser in CI, so the live
 * run never reached the page. The program now uses another search page that has the same parts
 * and is meant to be used by anyone, Wikipedia's portal {@code www.wikipedia.org}
 * ({@code -Dclassic.live=true}), or its local copy ({@code site/classic/wikipedia}, the default).
 * The programs that only open Google's home page still pass there and keep it.
 * Its suggestions are article titles, so the program clicks the first one with "season" in it.
 *
 * <p>Dec 2026 (later): in one live run of the same program in Selenium_WithoutMaven no
 * suggestions appeared within 10 seconds (the page's script was not listening yet, or the request
 * was slow). The program now waits for the page to finish loading before it types, waits up to
 * 20 seconds, and if nothing shows, types the text again once.
 */
public class SearchSuggestionsExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.get(Classic.page("classic/wikipedia/index.html", "https://www.wikipedia.org/"));
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
            wait.until(webDriver -> "complete".equals(((JavascriptExecutor) webDriver).executeScript("return document.readyState")));
            WebElement searchBox = driver.findElement(By.name("search"));
            searchBox.sendKeys("Game of Thrones");

            // Wait until the suggestions are shown, instead of sleeping for a fixed 5 seconds.
            By suggestionsLocator = By.cssSelector(".suggestions-dropdown .suggestion-title");
            List<WebElement> searchSuggestions;
            try {
                searchSuggestions = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(suggestionsLocator));
            } catch (TimeoutException e) {
                // Type again: a new input event makes the page ask for suggestions once more.
                System.out.println("No suggestions yet; typing the text again");
                searchBox.clear();
                searchBox.sendKeys("Game of Thrones");
                searchSuggestions = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(suggestionsLocator));
            }
            Classic.check(!searchSuggestions.isEmpty(), "the search box shows suggestions while typing");

            String clicked = null;
            for (WebElement suggestion : searchSuggestions) {
                String text = suggestion.getText();
                System.out.println(text);
                if (text.contains("season")) {
                    clicked = text;
                    suggestion.click();
                    break;
                }
            }
            // Another way: click by position, for example the third suggestion:
            // searchSuggestions.get(2).click();

            Classic.check(clicked != null, "a suggestion contains 'season'");
            String title = clicked;
            new WebDriverWait(driver, Duration.ofSeconds(10)).until(ExpectedConditions.titleContains(title));
            System.out.println("Opened : " + driver.getTitle());
            Classic.check(driver.getTitle().contains(clicked), "clicking the suggestion opened '" + clicked + "'");
        } finally {
            driver.quit();
        }
    }
}
