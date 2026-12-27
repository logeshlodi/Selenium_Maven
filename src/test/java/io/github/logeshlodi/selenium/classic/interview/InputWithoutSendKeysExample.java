package io.github.logeshlodi.selenium.classic.interview;

import java.awt.AWTException;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.KeyEvent;
import java.time.Duration;
import java.util.Locale;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.classic.Classic;
import io.github.logeshlodi.selenium.classic.NeedsDesktop;

/**
 * Interview question: enter text without {@code sendKeys}. Topic 9 (JavaScript), and topic 5
 * for the keyboard.
 *
 * <ul>
 *   <li>Method 1: set the field's {@code value} with JavaScript. The page gets no key events, so
 *       auto-suggest and validation may not react: a reason to prefer {@code sendKeys}.</li>
 *   <li>Method 2 (only a note on the laptop, written out here): copy the text to the clipboard and
 *       paste it with {@code java.awt.Robot}. Needs a visible, focused window; skipped, with a
 *       message, when there is no desktop.</li>
 * </ul>
 * Each method is checked by reading the field's value back. Runs against a local copy of Google's
 * search page by default; {@code -Dclassic.live=true} opens Google itself.
 */
@NeedsDesktop("method 2 pastes from the clipboard with java.awt.Robot")
public class InputWithoutSendKeysExample {

    public static void main(String[] args) throws AWTException {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get(Classic.page("classic/google/index.html", "https://www.google.co.in"));

            // Method 1: JavaScript
            WebElement searchBox = driver.findElement(By.name("q"));
            JavascriptExecutor executor = (JavascriptExecutor) driver;
            // Also possible: executor.executeScript("document.getElementsByName('q')[0].value='Theni'");
            executor.executeScript("arguments[0].value='Theni'", searchBox);
            System.out.println("After JavaScript: " + searchBox.getDomProperty("value"));
            Classic.checkEquals("Theni", searchBox.getDomProperty("value"), "method 1 (JavaScript) filled the box");

            // Method 2: clipboard and Robot
            if (Classic.desktop("method 2 (clipboard and Robot)")) {
                executor.executeScript("arguments[0].value=''; arguments[0].focus();", searchBox);
                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection("Theni"), null);
                int modifier = System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("mac")
                        ? KeyEvent.VK_META : KeyEvent.VK_CONTROL;
                Robot robot = new Robot();
                robot.keyPress(modifier);
                robot.keyPress(KeyEvent.VK_V);
                robot.keyRelease(KeyEvent.VK_V);
                robot.keyRelease(modifier);
                new WebDriverWait(driver, Duration.ofSeconds(5)).until(webDriver -> "Theni".equals(searchBox.getDomProperty("value")));
                System.out.println("After Robot paste: " + searchBox.getDomProperty("value"));
                Classic.checkEquals("Theni", searchBox.getDomProperty("value"), "method 2 (Robot paste) filled the box");
            }
        } finally {
            driver.quit();
        }
    }
}
