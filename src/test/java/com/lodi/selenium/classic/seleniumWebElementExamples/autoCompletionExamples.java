package com.lodi.selenium.classic.seleniumWebElementExamples;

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
 * Auto-complete: type one letter, wait for the suggestions, and click the one with the wanted
 * text. Topic 12 (forms), with a wait from topic 4 (added: the suggestions appear after the key
 * press, so reading them at once can find an empty list).
 *
 * <p>Checks that the field holds the clicked suggestion. Runs on a local copy of the page by default ({@code site/classic/leafground}); {@code -Dclassic.live=true}
 * opens LeafGround, whose pages have changed since.
 */
public class autoCompletionExamples {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.get(Classic.page("classic/leafground/autoComplete.html", "http://www.leafground.com/pages/autoComplete.html"));
            WebElement field = driver.findElement(By.id("tags"));
            field.sendKeys("s");
            List<WebElement> multipleOptions = new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.xpath("//ul[@id='ui-id-1']/li")));
            System.out.println("No of Options : " + multipleOptions.size());
            boolean clicked = false;
            for (WebElement option : multipleOptions) {
                String text = option.getText();
                System.out.println(text);
                if (text.equals("Web Services")) {
                    option.click();
                    clicked = true;
                    break;
                }
            }
            Classic.check(clicked, "'Web Services' is one of the suggestions");
            Classic.checkEquals("Web Services", field.getDomProperty("value"), "the field holds the clicked suggestion");
        } finally {
            driver.quit();
        }
    }
}
