package io.github.logeshlodi.selenium.classic.interview;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Interview question: search and print the result links. Topics 2 (findElements, XPath axes)
 * and 4 (waits).
 *
 * <p>{@code Thread.sleep(5000)} became an explicit wait for the results. Checks that result links
 * were found and that each has an address.
 *
 * <p>Dec 2026: Google now shows a bot check ("unusual traffic") to the browser in CI, so the live
 * run never reached the page. The program now uses another search page that has the same parts
 * and is meant to be used by anyone, Wikipedia's portal {@code www.wikipedia.org}
 * ({@code -Dclassic.live=true}), or its local copy ({@code site/classic/wikipedia}, the default).
 * The programs that only open Google's home page still pass there and keep it.
 * The search words are not an article title, so Wikipedia shows its list of results. The XPath
 * keeps the laptop's idea (from the results area, follow down to each result's heading and link),
 * with Wikipedia's names.
 */
public class SearchResultLinksExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.get(Classic.page("classic/wikipedia/index.html", "https://www.wikipedia.org/"));
            driver.manage().window().maximize();
            WebElement searchBox = driver.findElement(By.name("search"));
            searchBox.sendKeys("12 Angry Men jury" + Keys.ENTER);
            new WebDriverWait(driver, Duration.ofSeconds(15))
                    .until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("ul.mw-search-results")));

            // Every URL on the page:
            // driver.findElements(By.xpath("//a")).forEach(link -> System.out.println(link.getDomAttribute("href")));

            // Only the result links
            List<WebElement> mainLinks = driver.findElements(By.xpath(
                    "//*[@id='mw-content-text']//ul[contains(@class,'mw-search-results')]"
                            + "//descendant::div[contains(@class,'mw-search-result-heading')]/a"));
            for (WebElement link : mainLinks) {
                System.out.println(link.getText() + " -> " + link.getDomAttribute("href"));
            }
            Classic.check(!mainLinks.isEmpty(), "the results page lists result links (" + mainLinks.size() + ")");
            Classic.check(mainLinks.stream().allMatch(link -> link.getDomAttribute("href") != null), "every result link has an address");
        } finally {
            driver.quit();
        }
    }
}
