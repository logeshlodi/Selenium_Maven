package com.lodi.selenium.classic.waitConceptExamples;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.lodi.selenium.classic.Classic;

/**
 * Explicit waits for an element that is added to the page later: {@code textToBe} and
 * {@code presenceOfElementLocated} (in the page's HTML; {@code visibilityOfElementLocated} also
 * needs it to be shown). Topic 4 (waits).
 *
 * <p>Checks the text once it is there. Runs on a local copy of the page by default ({@code site/classic/leafground}), where the change comes
 * 2.5 seconds after the page opens; {@code -Dclassic.live=true} opens LeafGround.
 */
public class ExplicitWait_presenceOfElementLocated {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.get(Classic.page("classic/leafground/appear.html", "http://www.leafground.com/pages/appear.html"));
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
            By voila = By.xpath("//*[contains(text(),'Voila')]");

            Boolean textVisible = wait.until(ExpectedConditions.textToBe(voila, "Voila! I'm here Guys"));
            System.out.println("Text is Visible : " + textVisible);
            Classic.check(textVisible, "textToBe saw the text");

            WebElement text = wait.until(ExpectedConditions.presenceOfElementLocated(voila));
            System.out.println("Get the Text : " + text.getText());
            Classic.checkEquals("Voila! I'm here Guys", text.getText(), "the element's text");
        } finally {
            driver.quit();
        }
    }
}
