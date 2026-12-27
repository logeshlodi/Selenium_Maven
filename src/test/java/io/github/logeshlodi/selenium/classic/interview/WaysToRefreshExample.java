package io.github.logeshlodi.selenium.classic.interview;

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
 * Different ways to refresh a page, a common interview question. Topics 1 (navigation) and 9
 * (JavaScript).
 *
 * <ol>
 *   <li>{@code navigate().refresh()}: the WebDriver way, and the one to use.</li>
 *   <li>{@code get(getCurrentUrl())}: loads the same address again.</li>
 *   <li>JavaScript {@code location.reload()} (or {@code history.go(0)}).</li>
 *   <li>{@code java.awt.Robot} pressing F5: needs a visible, focused window; skipped, with a
 *       message, when there is no desktop.</li>
 * </ol>
 * How the program knows a refresh happened: before each way it leaves a mark in the page's
 * JavaScript ({@code window.notRefreshed}); a reloaded page has lost it. Opens a local page by
 * default; {@code -Dclassic.live=true} opens LeafGround.
 */
@NeedsDesktop("way 4 presses F5 with java.awt.Robot")
public class WaysToRefreshExample {

    public static void main(String[] args) throws AWTException {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get(Classic.page("classic/leafground/home.html", "https://www.leafground.com"));
            JavascriptExecutor js = (JavascriptExecutor) driver;

            // 1. Refresh command
            mark(js);
            driver.navigate().refresh();
            checkRefreshed(driver, "1. navigate().refresh()");

            // 2. Load the current URL again
            mark(js);
            driver.get(driver.getCurrentUrl());
            checkRefreshed(driver, "2. get(getCurrentUrl())");

            // 3. JavaScript executor
            mark(js);
            js.executeScript("location.reload()");
            checkRefreshed(driver, "3. location.reload()");

            // 4. Robot class
            if (Classic.desktop("way 4 (Robot presses F5)")) {
                mark(js);
                Robot robot = new Robot();
                robot.keyPress(KeyEvent.VK_F5);
                robot.keyRelease(KeyEvent.VK_F5);
                checkRefreshed(driver, "4. Robot F5");
            }
        } finally {
            driver.quit();
        }
    }

    private static void mark(JavascriptExecutor js) {
        js.executeScript("window.notRefreshed = true");
    }

    private static void checkRefreshed(WebDriver driver, String way) {
        boolean refreshed = new WebDriverWait(driver, Duration.ofSeconds(10)).until(webDriver ->
                "complete".equals(((JavascriptExecutor) webDriver).executeScript("return document.readyState"))
                        && Boolean.TRUE.equals(((JavascriptExecutor) webDriver).executeScript("return window.notRefreshed === undefined")));
        Classic.check(refreshed, way + " reloaded the page");
    }
}
