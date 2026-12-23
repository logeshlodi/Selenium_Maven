package com.lodi.selenium.classic.seleniumWebElementExamples;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import com.lodi.selenium.classic.Classic;

/**
 * Links: click by partial link text, read where a link goes ({@code href}), spot a broken link
 * by the title of the page it opens, and count all links. Topic 2 (link text locators) and topic 3.
 *
 * <p>As the laptop comment says, clicking the same {@code WebElement} again after going back
 * throws {@code StaleElementReferenceException}: the page was loaded again, so find the link again.
 * {@code getAttribute("href")} became {@code getDomAttribute("href")}. A more reliable broken-link
 * check sends an HTTP request to each {@code href} and reads the status code.
 *
 * <p>Checks the link's target, that the broken link opens a "404" page, and the number of links.
 * Runs on a local copy of the page by default ({@code site/classic/leafground}); {@code -Dclassic.live=true}
 * opens LeafGround, whose pages have changed since.
 */
public class hyperLinkExamples {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get(Classic.page("classic/leafground/Link.html", "http://www.leafground.com/pages/Link.html"));
            String linksTitle = driver.getTitle();

            driver.findElement(By.partialLinkText("Go to Home")).click();
            Classic.check(!driver.getTitle().equals(linksTitle), "'Go to Home Page' left the links page");
            driver.navigate().back();

            // Where the link goes, without clicking it
            WebElement wheretogo = driver.findElement(By.partialLinkText("supposed to go"));
            String href = wheretogo.getDomAttribute("href");
            System.out.println(href);
            Classic.check(href != null && href.contains("Button"), "the link says where it goes: " + href);

            // A broken link: the page it opens says 404
            driver.findElement(By.partialLinkText("I broken")).click();
            boolean broken = driver.getTitle().contains("404");
            System.out.println(broken ? "Link is broken" : "Link is NOT broken");
            Classic.check(broken, "the broken link opens a 404 page");
            driver.navigate().back();

            // Find the link again: the old WebElement is stale after navigating
            driver.findElement(By.partialLinkText("Go to Home")).click();
            driver.navigate().back();

            List<WebElement> allLinks = driver.findElements(By.tagName("a"));
            System.out.println("Number of HyperLinks : " + allLinks.size());
            Classic.check(Classic.live() ? !allLinks.isEmpty() : allLinks.size() == 5, "the page has " + allLinks.size() + " links");
        } finally {
            driver.quit();
        }
    }
}
