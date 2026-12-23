package com.lodi.selenium.classic.robotClassExamples;

import java.awt.AWTException;
import java.awt.Robot;
import java.awt.event.KeyEvent;
import java.time.Duration;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

/**
 * Scroll with the keyboard's Page Down and Page Up keys through {@code java.awt.Robot}.
 * Topic 9 (scrolling), the keyboard way; compare {@code javascriptExecutorExamples.scrollDownExamples}.
 * Needs a visible, focused window. Selenium can press the same keys without Robot:
 * {@code new Actions(driver).sendKeys(Keys.PAGE_DOWN).perform()}.
 */
public class scrollDownExamples_usingRobot {

    public static void main(String[] args) throws AWTException {
        WebDriver driver = new ChromeDriver();
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get("http://www.echoecho.com/htmlforms11.htm");

            JavascriptExecutor js = (JavascriptExecutor) driver;
            Robot robot = new Robot();
            robot.keyPress(KeyEvent.VK_PAGE_DOWN);
            robot.keyRelease(KeyEvent.VK_PAGE_DOWN);
            robot.delay(1000);
            System.out.println("After Page Down: " + js.executeScript("return window.scrollY"));

            robot.keyPress(KeyEvent.VK_PAGE_UP);
            robot.keyRelease(KeyEvent.VK_PAGE_UP);
            robot.delay(1000);
            System.out.println("After Page Up: " + js.executeScript("return window.scrollY"));
        } finally {
            driver.quit();
        }
    }
}
