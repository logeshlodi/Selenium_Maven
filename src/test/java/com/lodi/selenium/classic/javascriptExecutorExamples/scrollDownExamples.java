package com.lodi.selenium.classic.javascriptExecutorExamples;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

/**
 * Different ways to scroll with JavaScript: to a position, by an amount (negative scrolls up),
 * to the bottom, to the top, and to an element ({@code scrollIntoView}). Topic 9 (JavaScript).
 *
 * <p>Changed: the 3-second sleeps between scrolls became a print of {@code window.scrollY}, which
 * shows that each scroll worked. {@code t09_javascript/JavaScriptExecutorTest} checks the same
 * positions; Selenium 4's {@code Actions.scrollToElement} is a way without JavaScript, and
 * {@code robotClassExamples.scrollDownExamples_usingRobot} is a way with the keyboard.
 */
public class scrollDownExamples {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get("http://www.echoecho.com/htmlforms11.htm");

            JavascriptExecutor executor = (JavascriptExecutor) driver;

            // To a position; scroll and scrollTo do the same
            executor.executeScript("window.scroll(0,450)");
            printPosition(executor, "scroll(0,450)");

            // By an amount; negative scrolls up
            executor.executeScript("window.scrollBy(0,-450)");
            printPosition(executor, "scrollBy(0,-450)");

            // To the bottom of the page
            executor.executeScript("window.scrollTo(0, document.body.scrollHeight)");
            printPosition(executor, "bottom");

            // To the top of the page
            executor.executeScript("window.scroll(0,0)");
            printPosition(executor, "top");

            // To an element
            WebElement link = driver.findElement(By.linkText("online tool"));
            executor.executeScript("arguments[0].scrollIntoView(true)", link);
            printPosition(executor, "scrollIntoView");
        } finally {
            driver.quit();
        }
    }

    private static void printPosition(JavascriptExecutor executor, String step) {
        System.out.println(step + ": window.scrollY = " + executor.executeScript("return window.scrollY"));
    }
}
