package com.lodi.selenium.classic.InterviewQuestions;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

/**
 * Interview question: highlight (flash) an element with JavaScript, as frameworks do before a
 * screenshot. Topic 9 (JavaScript executor).
 *
 * <p>{@code ChromeDriver} itself has {@code executeScript}, so no cast to
 * {@code JavascriptExecutor} is needed here; {@code t09_javascript/JavaScriptExecutorTest} shows
 * the cast that works with every browser. The short pauses are the flashing effect itself, not a
 * wait for the page, so they stay.
 */
public class HighLight {

    public static void main(String[] args) throws InterruptedException {
        ChromeDriver driver = new ChromeDriver();
        try {
            driver.manage().window().maximize();
            driver.get("https://www.google.com/");
            WebElement button = driver.findElement(By.name("btnK"));

            for (int i = 0; i <= 10; i++) {
                driver.executeScript("arguments[0].setAttribute('style', 'background: yellow; border: 2px solid red;');", button);
                Thread.sleep(250); // part of the visual effect, not a wait
                driver.executeScript("arguments[0].setAttribute('style','background: red');", button);
                Thread.sleep(250);
            }
        } finally {
            driver.quit();
        }
    }
}
