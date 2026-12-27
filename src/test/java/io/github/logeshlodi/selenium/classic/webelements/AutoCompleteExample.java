package io.github.logeshlodi.selenium.classic.webelements;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Auto-complete: type a letter, wait for the suggestions, and click the one with the wanted
 * text. Topic 12 (forms), with a wait from topic 4 (added: the suggestions appear after the key
 * press, so reading them at once can find an empty list).
 *
 * <p>Checks that the field holds the clicked suggestion.
 *
 * <p>Dec 2026: LeafGround's old {@code pages/autoComplete.html} is gone. That page was jQuery UI's
 * auto-complete with a training list, so the program now uses jQuery UI's own demo,
 * {@code jqueryui.com/resources/demos/autocomplete/default.html} ({@code -Dclassic.live=true}),
 * with the same {@code #tags} field and a list of programming languages; it picks "Scala". The
 * default is a local copy ({@code site/classic/jqueryui/autocomplete-default.html}).
 */
public class AutoCompleteExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.get(Classic.page("classic/jqueryui/autocomplete-default.html",
                    "https://jqueryui.com/resources/demos/autocomplete/default.html"));
            WebElement field = driver.findElement(By.id("tags"));
            field.sendKeys("s");
            List<WebElement> multipleOptions = new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.visibilityOfAllElementsLocatedBy(
                            By.xpath("//ul[contains(@class,'ui-autocomplete')]/li")));
            System.out.println("No of Options : " + multipleOptions.size());
            boolean clicked = false;
            for (WebElement option : multipleOptions) {
                String text = option.getText();
                System.out.println(text);
                if (text.equals("Scala")) {
                    option.click();
                    clicked = true;
                    break;
                }
            }
            Classic.check(clicked, "'Scala' is one of the suggestions");
            Classic.checkEquals("Scala", field.getDomProperty("value"), "the field holds the clicked suggestion");
        } finally {
            driver.quit();
        }
    }
}
