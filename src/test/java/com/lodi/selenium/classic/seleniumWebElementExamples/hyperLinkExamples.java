package com.lodi.selenium.classic.seleniumWebElementExamples;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

/**
 * Links: click by partial link text, read where a link goes ({@code href}), spot a broken link
 * by the title of the page it opens, and count all links. Topic 2 (link text locators) and topic 3.
 *
 * <p>As the laptop comment says, clicking the same {@code WebElement} again after going back
 * throws {@code StaleElementReferenceException}: the page was loaded again, so find the link again.
 * {@code getAttribute("href")} became {@code getDomAttribute("href")}. A more reliable broken-link
 * check sends an HTTP request to each {@code href} and reads the status code.
 */
public class hyperLinkExamples {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get("http://www.leafground.com/pages/Link.html");

            driver.findElement(By.partialLinkText("Go to Home")).click();
            driver.navigate().back();

            // Where the link goes, without clicking it
            WebElement wheretogo = driver.findElement(By.partialLinkText("supposed to go"));
            System.out.println(wheretogo.getDomAttribute("href"));

            // A broken link: the page it opens says 404
            driver.findElement(By.partialLinkText("I broken")).click();
            System.out.println(driver.getTitle().contains("404") ? "Link is broken" : "Link is NOT broken");
            driver.navigate().back();

            // Find the link again: the old WebElement is stale after navigating
            driver.findElement(By.partialLinkText("Go to Home")).click();
            driver.navigate().back();

            List<WebElement> allLinks = driver.findElements(By.tagName("a"));
            System.out.println("Number of HyperLinks : " + allLinks.size());
        } finally {
            driver.quit();
        }
    }
}
