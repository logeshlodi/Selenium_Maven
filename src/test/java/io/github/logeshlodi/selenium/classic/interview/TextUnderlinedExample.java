package io.github.logeshlodi.selenium.classic.interview;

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

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Interview question: is a link underlined, before and after the mouse hovers over it? Reads
 * the CSS value {@code text-decoration}. Topics 3 (element state, CSS values) and 5 (actions).
 *
 * <p>Uses the Tamil language link, as on the laptop, and checks both states.
 *
 * <p>Dec 2026: Google India's home page no longer shows the Tamil link to the browser in CI (it
 * shows a bot check). Wikipedia's portal, {@code www.wikipedia.org} ({@code -Dclassic.live=true}),
 * has the same kind of link (தமிழ், {@code lang="ta"}) in its language list, underlined only on
 * hover. The list opens with "Read Wikipedia in your language", so the program opens it when the
 * link is hidden, and hides anything that lies over the link (in December, a fundraising banner).
 * The default is a local copy ({@code site/classic/wikipedia}).
 */
public class TextUnderlinedExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.get(Classic.page("classic/wikipedia/index.html", "https://www.wikipedia.org/"));
            WebElement tamil = driver.findElement(By.xpath("//a[@lang='ta' and contains(text(),'தமிழ்')]"));
            if (!tamil.isDisplayed()) {
                driver.findElement(By.id("js-lang-list-button")).click();
                new WebDriverWait(driver, Duration.ofSeconds(10)).until(ExpectedConditions.visibilityOf(tamil));
            }
            // Move the mouse away first, so "before" really is without hovering
            new Actions(driver).moveToElement(driver.findElement(By.tagName("h1"))).perform();
            String before = tamil.getCssValue("text-decoration");
            System.out.println("Before hovering: " + before);
            // In the middle of the window, so no banner at the top or bottom is between the mouse
            // and the link; then wait a moment for the browser to apply the :hover style
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", tamil);
            // In December Wikipedia lays a fundraising banner over the page, and the mouse then
            // hovers over the banner, not the link. If something lies over the link, hide it: it is
            // not what this program tests.
            Object hidden = ((JavascriptExecutor) driver).executeScript(
                    "const a = arguments[0], r = a.getBoundingClientRect();"
                            + "const e = document.elementFromPoint(r.left + r.width / 2, r.top + r.height / 2);"
                            + "if (!e || e === a || a.contains(e)) { return null; }"
                            + "let top = e;"
                            + "while (top.parentElement && top.parentElement !== document.body"
                            + "    && !['fixed', 'absolute'].includes(getComputedStyle(top).position)) { top = top.parentElement; }"
                            + "top.style.display = 'none';"
                            + "return top.tagName + (top.id ? '#' + top.id : '') + (top.className ? '.' + top.className : '');",
                    tamil);
            if (hidden != null) {
                System.out.println("Hid what lay over the link: " + hidden);
            }
            new Actions(driver).moveToElement(tamil).perform();
            String after;
            try {
                after = new WebDriverWait(driver, Duration.ofSeconds(5))
                        .until(webDriver -> tamil.getCssValue("text-decoration").contains("underline")
                                ? tamil.getCssValue("text-decoration") : null);
            } catch (TimeoutException notYet) {
                after = tamil.getCssValue("text-decoration");
                Object elementUnderMouse = ((JavascriptExecutor) driver).executeScript(
                        "const r = arguments[0].getBoundingClientRect();"
                                + "const e = document.elementFromPoint(r.left + r.width / 2, r.top + r.height / 2);"
                                + "return e ? e.outerHTML.slice(0, 200) : null;", tamil);
                System.out.println("Under the mouse: " + elementUnderMouse);
            }
            System.out.println("After hovering: " + after);
            Classic.check(!before.contains("underline"), "the link is not underlined before hovering");
            Classic.check(after.contains("underline"), "the link is underlined while the mouse is over it");
        } finally {
            driver.quit();
        }
    }
}
