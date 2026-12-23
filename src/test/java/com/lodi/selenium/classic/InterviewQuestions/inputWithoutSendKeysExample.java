package com.lodi.selenium.classic.InterviewQuestions;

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

/**
 * Interview question: enter text without {@code sendKeys}. Topic 9 (JavaScript), and topic 5
 * for the keyboard.
 *
 * <ul>
 *   <li>Method 1: set the field's {@code value} with JavaScript. The page gets no key events, so
 *       auto-suggest and validation may not react: a reason to prefer {@code sendKeys}.</li>
 *   <li>Method 2 (only a note on the laptop, written out here): copy the text to the clipboard and
 *       paste it with {@code java.awt.Robot}. Needs a visible, focused window.</li>
 * </ul>
 */
public class inputWithoutSendKeysExample {

    public static void main(String[] args) throws AWTException {
        WebDriver driver = new ChromeDriver();
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get("https://www.google.co.in");

            // Method 1: JavaScript
            WebElement searchBox = driver.findElement(By.name("q"));
            JavascriptExecutor executor = (JavascriptExecutor) driver;
            // Also possible: executor.executeScript("document.getElementsByName('q')[0].value='Theni'");
            executor.executeScript("arguments[0].value='Theni'", searchBox);
            System.out.println("After JavaScript: " + searchBox.getDomProperty("value"));

            // Method 2: clipboard and Robot
            executor.executeScript("arguments[0].value=''; arguments[0].focus();", searchBox);
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection("Theni"), null);
            int modifier = System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("mac")
                    ? KeyEvent.VK_META : KeyEvent.VK_CONTROL;
            Robot robot = new Robot();
            robot.keyPress(modifier);
            robot.keyPress(KeyEvent.VK_V);
            robot.keyRelease(KeyEvent.VK_V);
            robot.keyRelease(modifier);
            robot.delay(500);
            System.out.println("After Robot paste: " + searchBox.getDomProperty("value"));
        } finally {
            driver.quit();
        }
    }
}
