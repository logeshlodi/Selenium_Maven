package com.lodi.selenium.classic.seleniumExceptionsExamples;

import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchSessionException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import com.lodi.selenium.classic.Classic;

/**
 * Exception: {@code NoSuchSessionException}, from using a driver after {@code quit()}.
 * Topic 1 ({@code quit()} ends the session), and topic 19: sharing one driver between tests
 * that run in parallel causes the same error.
 *
 * <p>Checks that the exception is thrown. Runs on a local copy of Google's search page by
 * default; {@code -Dclassic.live=true} opens Google.
 */
public class NoSuchSessionExceptionExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        driver.navigate().to(Classic.page("classic/google/index.html", "https://www.google.co.in"));
        driver.quit();
        boolean thrown = false;
        try {
            driver.findElement(By.name("q"));
        } catch (NoSuchSessionException e) {
            System.out.println("Thrown: " + e.getClass().getSimpleName());
            thrown = true;
        }
        Classic.check(thrown, "using the driver after quit() throws NoSuchSessionException");
    }
}
