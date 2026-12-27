package io.github.logeshlodi.selenium.classic.javascript;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Different ways to scroll with JavaScript: to a position, by an amount (negative scrolls up),
 * to the bottom, to the top, and to an element ({@code scrollIntoView}). Topic 9 (JavaScript).
 *
 * <p>Changed: the 3-second sleeps between scrolls became a print and a check of
 * {@code window.scrollY}, which shows that each scroll worked. {@code lesson09_javascript/JavaScriptExecutorTest}
 * checks the same positions; Selenium 4's {@code Actions.scrollToElement} is a way without
 * JavaScript, and {@code robot.RobotScrollExample} is a way with the keyboard.
 * Runs on a local copy of the long page by default ({@code site/classic/echoecho});
 * {@code -Dclassic.live=true} opens echoecho.com.
 */
public class ScrollWithJavaScriptExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get(Classic.page("classic/echoecho/htmlforms11.html", "http://www.echoecho.com/htmlforms11.htm"));
            JavascriptExecutor executor = (JavascriptExecutor) driver;

            // To a position; scroll and scrollTo do the same
            executor.executeScript("window.scroll(0,450)");
            Classic.check(position(executor, "scroll(0,450)") == 450, "scroll(0,450) went to 450");

            // By an amount; negative scrolls up
            executor.executeScript("window.scrollBy(0,-450)");
            Classic.check(position(executor, "scrollBy(0,-450)") == 0, "scrollBy(0,-450) went back up to 0");

            // To the bottom of the page
            executor.executeScript("window.scrollTo(0, document.body.scrollHeight)");
            long bottom = position(executor, "bottom");
            Classic.check(bottom > 450, "scrollTo the bottom went past 450 (" + bottom + ")");

            // To the top of the page
            executor.executeScript("window.scroll(0,0)");
            Classic.check(position(executor, "top") == 0, "scroll(0,0) went to the top");

            // To an element
            WebElement link = driver.findElement(By.linkText("online tool"));
            executor.executeScript("arguments[0].scrollIntoView(true)", link);
            Classic.check(position(executor, "scrollIntoView") > 0, "scrollIntoView scrolled down to the link");
        } finally {
            driver.quit();
        }
    }

    private static long position(JavascriptExecutor executor, String step) {
        long scrollY = Math.round(((Number) executor.executeScript("return window.scrollY")).doubleValue());
        System.out.println(step + ": window.scrollY = " + scrollY);
        return scrollY;
    }
}
