package com.lodi.selenium.classic.InterviewQuestions;

import java.awt.AWTException;
import java.awt.Robot;
import java.awt.event.KeyEvent;
import java.time.Duration;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

/**
 * Different ways to refresh a page, a common interview question. Topics 1 (navigation) and 9
 * (JavaScript).
 *
 * <ol>
 *   <li>{@code navigate().refresh()}: the WebDriver way, and the one to use.</li>
 *   <li>{@code get(getCurrentUrl())}: loads the same address again.</li>
 *   <li>JavaScript {@code location.reload()} (or {@code history.go(0)}).</li>
 *   <li>{@code java.awt.Robot} pressing F5: needs a visible, focused window; not headless.</li>
 * </ol>
 */
public class differentWays_Refresh {

    public static void main(String[] args) throws AWTException {
        WebDriver driver = new ChromeDriver();
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get("https://www.leafground.com");

            // 1. Refresh command
            driver.navigate().refresh();

            // 2. Load the current URL again
            driver.get(driver.getCurrentUrl());

            // 3. JavaScript executor
            ((JavascriptExecutor) driver).executeScript("location.reload()");

            // 4. Robot class
            Robot robot = new Robot();
            robot.keyPress(KeyEvent.VK_F5);
            robot.keyRelease(KeyEvent.VK_F5);
        } finally {
            driver.quit();
        }
    }
}
