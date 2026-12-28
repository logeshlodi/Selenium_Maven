package io.github.logeshlodi.selenium.classic.webelements;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * A slider ({@code <input type="range">}), moved three ways: with the arrow keys, by dragging it
 * with {@code Actions}, and by setting its value with JavaScript. Topics 5 (actions) and 12
 * (forms).
 *
 * <p>Checks the number the page shows next to the slider after each move. The keyboard is the
 * most exact way (one press is one step); dragging is how a user does it, so the offset is worked
 * out from the slider's width; JavaScript is the last resort, and must fire the {@code change}
 * event itself, or the page never hears about the new value.
 *
 * <p>Dec 2026 (control coverage): new program, for a control no classic program had. It uses
 * {@code the-internet.herokuapp.com/horizontal_slider} ({@code -Dclassic.live=true}): a slider from
 * 0 to 5 in steps of 0.5, or its local copy {@code site/classic/theinternet/horizontal_slider.html}
 * (the default).
 */
public class SliderExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.get(Classic.page("classic/theinternet/horizontal_slider.html", "https://the-internet.herokuapp.com/horizontal_slider"));
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            WebElement slider = driver.findElement(By.cssSelector("input[type='range']"));
            By shown = By.id("range");
            System.out.println("min " + slider.getDomAttribute("min") + ", max " + slider.getDomAttribute("max")
                    + ", step " + slider.getDomAttribute("step"));

            // Way 1: the keyboard. Home goes to the start, each arrow press is one step of 0.5
            slider.sendKeys(Keys.HOME);
            slider.sendKeys(Keys.ARROW_RIGHT, Keys.ARROW_RIGHT, Keys.ARROW_RIGHT);
            wait.until(ExpectedConditions.textToBe(shown, "1.5"));
            Classic.checkEquals("1.5", slider.getDomProperty("value"), "three presses of the right arrow: 1.5");

            // Way 2: drag the handle. Press in the middle (2.5), move half the width to the right
            int halfWidth = slider.getRect().getWidth() / 2;
            new Actions(driver).clickAndHold(slider).moveByOffset(halfWidth, 0).release().perform();
            wait.until(ExpectedConditions.textToBe(shown, "5"));
            Classic.checkEquals("5", slider.getDomProperty("value"), "dragged to the right end: 5");

            // Way 3: JavaScript sets the value and fires the change event the page listens to
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].value = arguments[1];"
                            + "arguments[0].dispatchEvent(new Event('change', {bubbles: true}));", slider, "3.5");
            wait.until(ExpectedConditions.textToBe(shown, "3.5"));
            Classic.checkEquals("3.5", driver.findElement(shown).getText(), "set with JavaScript: 3.5");
        } finally {
            driver.quit();
        }
    }
}
