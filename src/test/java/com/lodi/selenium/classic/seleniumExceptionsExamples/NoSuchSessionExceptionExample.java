package com.lodi.selenium.classic.seleniumExceptionsExamples;

import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchSessionException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

/**
 * Exception: {@code NoSuchSessionException}, from using a driver after {@code quit()}.
 * Topic 1 ({@code quit()} ends the session), and topic 19: sharing one driver between tests
 * that run in parallel causes the same error.
 */
public class NoSuchSessionExceptionExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        driver.navigate().to("https://www.google.co.in");
        driver.quit();
        try {
            driver.findElement(By.name("q"));
        } catch (NoSuchSessionException e) {
            System.out.println("Thrown: " + e.getClass().getSimpleName());
        }
    }
}
