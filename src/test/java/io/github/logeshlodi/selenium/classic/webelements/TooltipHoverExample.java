package com.lodi.selenium.classic.seleniumWebElementExamples;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.lodi.selenium.classic.Classic;

/**
 * Tooltip, way 2: hover with {@code Actions.moveToElement} and wait for the tooltip element the
 * page adds. Topic 5 (actions) with a wait from topic 4. Way 1 is
 * {@link tooltipExample_usingTitleAttribute}. {@code driver.close()} became {@code quit()}.
 *
 * <p>The laptop's "Pass"/"Fail" print is now a check that stops the program on "Fail". Runs on a
 * local copy of demoqa's page by default ({@code site/classic/demoqa}); {@code -Dclassic.live=true}
 * opens demoqa.com.
 *
 * <p>Dec 2026: on demoqa.com the tooltip did not show in the live run. The page is full of adverts
 * that move the field while they load, so the mouse could land beside it. The program now scrolls
 * the field to the middle of the window first, waits for the tooltip with
 * {@code visibilityOfElementLocated}, and hovers once more if the first hover missed.
 */
public class tooltipExample_usingActionClass {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.get(Classic.page("classic/demoqa/tool-tips.html", "https://demoqa.com/tool-tips"));
            driver.manage().window().maximize();
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

            // Hover over the field, with the field in the middle of the window
            WebElement element = driver.findElement(By.id("toolTipTextField"));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
            By toolTipLocator = By.xpath("//*[text()='You hovered over the text field']");
            WebElement toolTip;
            try {
                new Actions(driver).moveToElement(element).perform();
                toolTip = new WebDriverWait(driver, Duration.ofSeconds(5))
                        .until(ExpectedConditions.visibilityOfElementLocated(toolTipLocator));
            } catch (TimeoutException missed) {
                // Something moved the field (an advert loading), so the mouse missed: move off
                // the field and hover again
                System.out.println("No tooltip yet, hovering again");
                new Actions(driver).moveToElement(driver.findElement(By.tagName("h1"))).perform();
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
                new Actions(driver).moveToElement(element).perform();
                toolTip = wait.until(ExpectedConditions.visibilityOfElementLocated(toolTipLocator));
            }
            String toolTipText = toolTip.getText();
            System.out.println("toolTipText-->" + toolTipText);
            boolean matches = toolTipText.equalsIgnoreCase("You hovered over the text field");
            System.out.println(matches
                    ? "Pass : Tooltip matching expected value"
                    : "Fail : Tooltip NOT matching expected value");
            Classic.check(matches, "the tooltip says 'You hovered over the text field'");
        } finally {
            driver.quit();
        }
    }
}
