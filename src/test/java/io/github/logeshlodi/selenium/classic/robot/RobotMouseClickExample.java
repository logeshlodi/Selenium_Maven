package io.github.logeshlodi.selenium.classic.robot;

import java.awt.AWTException;
import java.awt.Robot;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.firefox.FirefoxDriver;

import io.github.logeshlodi.selenium.classic.Classic;
import io.github.logeshlodi.selenium.classic.NeedsDesktop;

/**
 * Move and click the real mouse with {@code java.awt.Robot}, for things outside the page that
 * Selenium cannot see, such as an operating-system pop-up. Topic 5 (actions), the OS-level way.
 *
 * <p>Robot works in screen coordinates, which depend on the screen resolution and where the
 * window is, which is why Robot is a last resort; Selenium's {@code Actions} class moves the mouse
 * inside the page instead. The laptop worked the point out from the window size, which hits a
 * different spot on every screen; that calculation is still printed, but the click now goes to the
 * e-mail field's own place on the screen (the window's screen position plus the element's place in
 * the page, read with JavaScript), and the page counts the click, so the program can check it.
 *
 * <p>Needs a desktop and a visible browser: without one the program prints "Skipped" and stops;
 * CI runs it on a virtual screen. Changed: {@code Thread.sleep} became Robot's own {@code delay},
 * the Enter key is also released, and the browser quits. Firefox, as on the laptop.
 *
 * <p>Dec 2026: LeafGround's old edit page ({@code pages/Edit.html}, with {@code id="email"}) is
 * gone. The program now clicks the e-mail field of {@code www.leafground.com/input.xhtml}
 * ({@code -Dclassic.live=true}), found from its heading, or of the local copy
 * {@code site/classic/leafground/input.html} (the default). The click counter is added by the
 * program itself, so the check works on both.
 */
@NeedsDesktop("java.awt.Robot moves and clicks the mouse")
public class RobotMouseClickExample {

    public static void main(String[] args) throws AWTException {
        if (!Classic.desktopForWholeProgram("Robot's mouse click")) {
            return;
        }
        WebDriver driver = new FirefoxDriver(Classic.firefoxOptions());
        try {
            driver.manage().window().maximize();
            driver.get(Classic.page("classic/leafground/input.html", "https://www.leafground.com/input.xhtml"));
            WebElement emailField = driver.findElement(
                    By.xpath("//h5[starts-with(normalize-space(),'Type email and Tab')]/following::input[1]"));
            emailField.sendKeys("ENTER");
            Robot robot = new Robot();

            // 1. The size of the browser window. Dimension holds a width and a height.
            // element.getLocation() alone cannot be used for an operating-system pop-up: the
            // browser's developer tools cannot see it.
            Dimension size = driver.manage().window().getSize();
            System.out.println("Dimension x and y :" + size.getWidth() + " " + size.getHeight());
            System.out.println("The laptop's point: " + ((size.getWidth() / 4) + 20) + ", " + ((size.getHeight() / 10) + 50));

            // 2. Where the e-mail field is on the screen: the page's place on the screen plus the
            //    field's place in the page (CSS pixels; Robot uses the same on a 100% scaled screen).
            JavascriptExecutor js = (JavascriptExecutor) driver;
            @SuppressWarnings("unchecked")
            List<Number> point = (List<Number>) js.executeScript(
                    "const r = arguments[0].getBoundingClientRect();"
                            + "const left = window.mozInnerScreenX !== undefined ? window.mozInnerScreenX"
                            + " : window.screenX + (window.outerWidth - window.innerWidth) / 2;"
                            + "const top = window.mozInnerScreenY !== undefined ? window.mozInnerScreenY"
                            + " : window.screenY + window.outerHeight - window.innerHeight;"
                            + "return [Math.round(left + r.left + r.width / 2), Math.round(top + r.top + r.height / 2)];",
                    emailField);
            int screenX = point.get(0).intValue();
            int screenY = point.get(1).intValue();
            // Count real mouse presses on the field, so the program can check that Robot's click
            // got there (works on the live page too, which has no such counter of its own)
            js.executeScript("const f = arguments[0]; f.dataset.mouseDowns = '0';"
                    + "f.addEventListener('mousedown', () => { f.dataset.mouseDowns = String(Number(f.dataset.mouseDowns) + 1); });",
                    emailField);

            // 3. Move there and click the left mouse button
            robot.mouseMove(screenX, screenY);
            robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);
            robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
            System.out.println("Clicked at " + screenX + ", " + screenY);
            robot.delay(1000);

            // 4. Press Enter, as the laptop did to close the pop-up
            robot.keyPress(KeyEvent.VK_ENTER);
            robot.keyRelease(KeyEvent.VK_ENTER);
            System.out.println("Pressed Enter");
            robot.delay(500);

            Classic.check(!"0".equals(emailField.getDomAttribute("data-mouse-downs")),
                    "Robot's click reached the e-mail field at " + screenX + ", " + screenY);
        } finally {
            driver.quit();
        }
    }
}
