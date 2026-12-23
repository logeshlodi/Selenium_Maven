package com.lodi.selenium.classic.InterviewQuestions;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.lodi.selenium.classic.Classic;

/**
 * Interview question: type into Google's search box, read the auto-suggestions and click the
 * one that contains a word. Topics 2 (findElements) and 4 (waits).
 *
 * <p>Changed for Selenium 4: {@code Thread.sleep(5000)} became an explicit wait for the
 * suggestion list, and the browser quits in {@code finally}. The tested way to read a list is
 * {@code t02_locators/LocatorsTest}.
 *
 * <p>Runs against a local copy of Google's search page ({@code site/classic/google}) by default,
 * and checks that clicking the "cast" suggestion searched for it. {@code -Dclassic.live=true}
 * opens Google itself, which may show a consent page or a bot check first, and whose markup changes.
 */
public class GetGoogleSuggestions {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.get(Classic.page("classic/google/index.html", "https://www.google.co.in"));
            WebElement searchBox = driver.findElement(By.name("q"));
            searchBox.sendKeys("Game of Thrones");

            // Wait until the suggestions are shown, instead of sleeping for a fixed 5 seconds.
            By suggestionsLocator = By.xpath("//ul[@role='listbox']//li");
            List<WebElement> searchSuggestions = new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.visibilityOfAllElementsLocatedBy(suggestionsLocator));
            Classic.check(!searchSuggestions.isEmpty(), "Google shows suggestions while typing");

            String clicked = null;
            for (WebElement webElement : searchSuggestions) {
                String text = webElement.getText();
                System.out.println(text);
                if (text.contains("cast")) {
                    clicked = text;
                    webElement.click();
                    break;
                }
            }
            // Another way: click by position, for example the third suggestion:
            // searchSuggestions.get(2).click();

            Classic.check(clicked != null, "a suggestion contains 'cast'");
            new WebDriverWait(driver, Duration.ofSeconds(10)).until(ExpectedConditions.titleContains("cast"));
            Classic.check(driver.getTitle().contains(clicked), "clicking the suggestion searched for '" + clicked + "'");
        } finally {
            driver.quit();
        }
    }
}
