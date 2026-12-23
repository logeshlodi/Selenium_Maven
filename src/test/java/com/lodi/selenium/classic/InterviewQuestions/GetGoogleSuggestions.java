package com.lodi.selenium.classic.InterviewQuestions;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Interview question: type into Google's search box, read the auto-suggestions and click the
 * one that contains a word. Topics 2 (findElements) and 4 (waits).
 *
 * <p>Changed for Selenium 4: {@code Thread.sleep(5000)} became an explicit wait for the
 * suggestion list, and the browser quits in {@code finally}. Google's markup changes often, and
 * Google may show a consent page or a bot check first; the tested way to read a list is
 * {@code t02_locators/LocatorsTest}.
 */
public class GetGoogleSuggestions {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.manage().window().maximize();
            driver.get("https://www.google.co.in");
            WebElement searchBox = driver.findElement(By.name("q"));
            searchBox.sendKeys("Game of Thrones");

            // Wait until the suggestions are shown, instead of sleeping for a fixed 5 seconds.
            By suggestionsLocator = By.xpath("//ul[@role='listbox']//li");
            List<WebElement> searchSuggestions = new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.visibilityOfAllElementsLocatedBy(suggestionsLocator));

            for (WebElement webElement : searchSuggestions) {
                String text = webElement.getText();
                System.out.println(text);
                if (text.contains("cast")) {
                    webElement.click();
                    break;
                }
            }
            // Another way: click by position, for example the third suggestion:
            // searchSuggestions.get(2).click();
        } finally {
            driver.quit();
        }
    }
}
