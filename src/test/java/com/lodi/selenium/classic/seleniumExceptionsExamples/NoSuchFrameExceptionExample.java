package com.lodi.selenium.classic.seleniumExceptionsExamples;

import org.openqa.selenium.NoSuchFrameException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import com.lodi.selenium.classic.Classic;

/**
 * Exception: {@code NoSuchFrameException}, from switching to a frame index that does not exist
 * (the page has three frames). Topic 6 (frames).
 *
 * <p>Checks that the exception is thrown. Runs on a local copy of LeafGround's frame page by
 * default; {@code -Dclassic.live=true} opens LeafGround.
 */
public class NoSuchFrameExceptionExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        boolean thrown = false;
        try {
            driver.get(Classic.page("classic/leafground/frame.html", "http://www.leafground.com/pages/frame.html"));
            driver.switchTo().frame(5);
        } catch (NoSuchFrameException e) {
            System.out.println("Thrown: " + e.getClass().getSimpleName());
            thrown = true;
        } finally {
            driver.quit();
        }
        Classic.check(thrown, "switching to frame 5 throws NoSuchFrameException");
    }
}
