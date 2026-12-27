package io.github.logeshlodi.selenium.classic.robot;

import java.awt.AWTException;
import java.awt.Robot;
import java.awt.event.KeyEvent;
import java.time.Duration;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.classic.Classic;
import io.github.logeshlodi.selenium.classic.NeedsDesktop;

/**
 * Scroll with the keyboard's Page Down and Page Up keys through {@code java.awt.Robot}.
 * Topic 9 (scrolling), the keyboard way; compare {@code javascript.ScrollWithJavaScriptExample}.
 * Selenium can press the same keys without Robot:
 * {@code new Actions(driver).sendKeys(Keys.PAGE_DOWN).perform()}.
 *
 * <p>Robot presses the keys on the operating system, so it needs a desktop and a visible, focused
 * browser window: without one the program prints "Skipped" and stops; CI runs it on a virtual
 * screen. Checks that Page Down scrolled down and Page Up back to the top. Runs on a local copy of
 * the long page by default; {@code -Dclassic.live=true} opens echoecho.com.
 */
@NeedsDesktop("java.awt.Robot presses Page Down and Page Up")
public class RobotScrollExample {

    public static void main(String[] args) throws AWTException {
        if (!Classic.desktopForWholeProgram("Robot's Page Down and Page Up")) {
            return;
        }
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get(Classic.page("classic/echoecho/htmlforms11.html", "http://www.echoecho.com/htmlforms11.htm"));
            JavascriptExecutor js = (JavascriptExecutor) driver;
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
            Robot robot = new Robot();

            robot.keyPress(KeyEvent.VK_PAGE_DOWN);
            robot.keyRelease(KeyEvent.VK_PAGE_DOWN);
            robot.delay(1000);
            wait.until(webDriver -> scrollY(js) > 0);
            System.out.println("After Page Down: " + scrollY(js));
            Classic.check(scrollY(js) > 0, "Page Down scrolled down");

            robot.keyPress(KeyEvent.VK_PAGE_UP);
            robot.keyRelease(KeyEvent.VK_PAGE_UP);
            robot.delay(1000);
            wait.until(webDriver -> scrollY(js) == 0);
            System.out.println("After Page Up: " + scrollY(js));
            Classic.check(scrollY(js) == 0, "Page Up scrolled back to the top");
        } finally {
            driver.quit();
        }
    }

    private static long scrollY(JavascriptExecutor js) {
        return Math.round(((Number) js.executeScript("return window.scrollY")).doubleValue());
    }
}
