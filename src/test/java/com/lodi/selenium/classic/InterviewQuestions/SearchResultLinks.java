package com.lodi.selenium.classic.InterviewQuestions;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Interview question: search Google and print the main result links. Topics 2 (findElements,
 * XPath axes) and 4 (waits).
 *
 * <p>{@code Thread.sleep(5000)} became an explicit wait for the results. Google may show a
 * consent page or a bot check, and its markup changes; the XPath is the one from the laptop.
 */
public class SearchResultLinks {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.get("https://www.google.co.in");
            driver.manage().window().maximize();
            WebElement searchBox = driver.findElement(By.name("q"));
            searchBox.sendKeys("12 Angry men" + Keys.ENTER);

            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.presenceOfElementLocated(By.id("search")));

            // Every URL on the page:
            // driver.findElements(By.xpath("//a")).forEach(link -> System.out.println(link.getDomAttribute("href")));

            // Only the main result links
            List<WebElement> mainLinks =
                    driver.findElements(By.xpath("//*[@id='search']//following::h3//following::div/cite"));
            for (WebElement link : mainLinks) {
                System.out.println(link.getText());
            }
        } finally {
            driver.quit();
        }
    }
}
