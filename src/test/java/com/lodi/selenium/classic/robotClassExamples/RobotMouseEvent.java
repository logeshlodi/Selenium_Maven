package com.lodi.selenium.classic.robotClassExamples;

import java.awt.AWTException;
import java.awt.Robot;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.firefox.FirefoxDriver;

/**
 * Move and click the real mouse with {@code java.awt.Robot}, for things outside the page that
 * Selenium cannot see, such as an operating-system pop-up. Topic 5 (actions), the OS-level way.
 *
 * <p>The coordinates come from the window size and depend on the screen resolution, which is why
 * Robot is a last resort: it needs a visible desktop and does not work headless or on CI. Selenium's
 * {@code Actions} class moves the mouse inside the page instead. Changed: {@code Thread.sleep}
 * became Robot's own {@code delay}, the Enter key is also released, and the browser quits.
 */
public class RobotMouseEvent {

    public static void main(String[] args) throws AWTException {
        WebDriver driver = new FirefoxDriver();
        try {
            driver.manage().window().maximize();
            driver.get("http://www.leafground.com/pages/Edit.html");

            WebElement webElement = driver.findElement(By.id("email"));
            webElement.sendKeys("ENTER");

            Robot robot = new Robot();

            // 1. The size of the browser window. Dimension holds a width and a height.
            // element.getLocation() cannot be used for an operating-system pop-up: the browser's
            // developer tools cannot see it.
            Dimension size = driver.manage().window().getSize();
            System.out.println("Dimension x and y :" + size.getWidth() + " " + size.getHeight());

            // 2. Work out the x and y on the screen. These numbers depend on the screen resolution.
            int x = (size.getWidth() / 4) + 20;
            int y = (size.getHeight() / 10) + 50;
            robot.mouseMove(x, y);

            // 3. Click the left mouse button
            robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);
            robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
            System.out.println("Clicked at " + x + ", " + y);
            robot.delay(2000);

            // 4. Close the pop-up with Enter
            robot.keyPress(KeyEvent.VK_ENTER);
            robot.keyRelease(KeyEvent.VK_ENTER);
            System.out.println("Closed the windows popup");
            robot.delay(1000);
        } finally {
            driver.quit();
        }
    }
}
