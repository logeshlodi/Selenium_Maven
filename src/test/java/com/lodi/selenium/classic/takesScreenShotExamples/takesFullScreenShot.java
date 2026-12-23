package com.lodi.selenium.classic.takesScreenShotExamples;

import java.io.File;
import java.io.IOException;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.io.FileHandler;

import com.lodi.selenium.classic.Classic;

/**
 * Screenshot of the browser window with {@code TakesScreenshot}, copied with Selenium's
 * {@code FileHandler}. Topic 14 (screenshots). Despite the name this is the visible part of the
 * page, not the whole page; {@link takesEntireScreen_usingAShot} and
 * {@code t14_screenshots/ScreenshotsTest} take the whole page. Saved under
 * {@code target/classic/screenshots}.
 */
public class takesFullScreenShot {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.get("https://demoqa.com/alerts");

            File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            File destination = Classic.outputDir("screenshots")
                    .resolve("TakesFullScreenshot_" + Classic.timestamp() + ".png").toFile();
            try {
                FileHandler.copy(screenshot, destination);
                System.out.println("Saved " + destination.getAbsolutePath());
            } catch (IOException e) {
                System.out.println(e.getMessage());
            }
        } finally {
            driver.quit();
        }
    }
}
