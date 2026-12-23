package com.lodi.selenium.classic.seleniumExceptionsExamples;

import org.openqa.selenium.NoSuchFrameException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

/**
 * Exception: {@code NoSuchFrameException}, from switching to a frame index that does not exist.
 * Topic 6 (frames).
 */
public class NoSuchFrameExceptionExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.get("http://www.leafground.com/pages/frame.html");
            driver.switchTo().frame(5);
        } catch (NoSuchFrameException e) {
            System.out.println("Thrown: " + e.getClass().getSimpleName());
        } finally {
            driver.quit();
        }
    }
}
