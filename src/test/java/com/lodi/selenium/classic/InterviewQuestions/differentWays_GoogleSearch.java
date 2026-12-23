package com.lodi.selenium.classic.InterviewQuestions;

import java.awt.AWTException;
import java.awt.Robot;
import java.awt.event.KeyEvent;
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

/**
 * Different ways to press Enter in a search box. Topics 5 (keyboard) and 12 (forms).
 *
 * <ol>
 *   <li>{@code sendKeys("Theni" + Keys.ENTER)}: the usual way.</li>
 *   <li>{@code sendKeys("Theni\n")}: a newline also presses Enter.</li>
 *   <li>{@code submit()}: submits the form the field is in (only works inside a {@code <form>}).</li>
 *   <li>{@code java.awt.Robot}: presses the real key on the operating system; the browser window
 *       must have the focus, and it does not work headless or on CI.</li>
 * </ol>
 * On the laptop the methods were commented in and out; here the argument picks one:
 * {@code -Dexec.args=3} runs method 3 (default 4, as on the laptop).
 */
public class differentWays_GoogleSearch {

    public static void main(String[] args) throws AWTException {
        int method = args.length > 0 ? Integer.parseInt(args[0]) : 4;

        WebDriver driver = new ChromeDriver();
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get("https://www.google.co.in");

            WebElement searchBox = driver.findElement(By.name("q"));
            switch (method) {
                case 1 -> searchBox.sendKeys("Theni" + Keys.ENTER);
                case 2 -> searchBox.sendKeys("Theni\n");
                case 3 -> {
                    searchBox.sendKeys("Theni");
                    searchBox.submit();
                }
                default -> {
                    searchBox.sendKeys("Theni");
                    Robot robot = new Robot();
                    robot.keyPress(KeyEvent.VK_ENTER);
                    robot.keyRelease(KeyEvent.VK_ENTER);
                }
            }
            System.out.println("Method " + method + ": " + driver.getTitle());
        } finally {
            driver.quit();
        }
    }
}
