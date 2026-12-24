package com.lodi.selenium.classic.seleniumWebElementExamples;

import java.time.Duration;

import org.openqa.selenium.By;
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
 */
public class tooltipExample_usingActionClass {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.get(Classic.page("classic/demoqa/tool-tips.html", "https://demoqa.com/tool-tips"));
            driver.manage().window().maximize();
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

            // Hover over the field
            WebElement element = driver.findElement(By.id("toolTipTextField"));
            new Actions(driver).moveToElement(element).perform();
            WebElement toolTip = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//*[text()='You hovered over the text field']")));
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
