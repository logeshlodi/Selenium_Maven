package com.lodi.selenium.classic.InterviewQuestions;

import java.time.Duration;

import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

/**
 * Different ways to size the browser window. Topic 1 (starting a browser, options).
 *
 * <ol>
 *   <li>{@code --start-maximized} in {@code ChromeOptions}: the window starts maximized. On the
 *       laptop the argument had a typo ({@code ==start-maximized}) and the options were never passed
 *       to the driver, so it had no effect; both are fixed.</li>
 *   <li>{@code driver.manage().window().maximize()}.</li>
 *   <li>{@code setSize(new Dimension(800, 500))}: an exact size, useful for responsive layouts.</li>
 *   <li>{@code fullscreen()}: like pressing F11.</li>
 * </ol>
 * The tests set the size with {@code --window-size} in {@code support/Browser}, which also
 * works headless, where "maximized" has no screen to fill.
 */
public class differentWays_Maximize {

    public static void main(String[] args) {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");

        WebDriver driver = new ChromeDriver(options);
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get("https://www.leafground.com");
            System.out.println("Started maximized: " + driver.manage().window().getSize());

            driver.manage().window().maximize();
            System.out.println("maximize(): " + driver.manage().window().getSize());

            driver.manage().window().setSize(new Dimension(800, 500));
            System.out.println("setSize(800, 500): " + driver.manage().window().getSize());

            driver.manage().window().fullscreen();
            System.out.println("fullscreen(): " + driver.manage().window().getSize());
        } finally {
            driver.quit();
        }
    }
}
