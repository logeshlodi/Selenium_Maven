package com.lodi.selenium.classic.practiceSelenium;

import java.io.File;
import java.io.IOException;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.io.FileHandler;

import com.lodi.selenium.classic.Classic;

/**
 * A practice screenshot of LambdaTest's Selenium Playground, saved with a time stamp in the
 * file name, using Selenium's own {@code FileHandler.copy}. Topic 14 (screenshots).
 *
 * <p>Changed: the picture goes to {@code target/classic/screenshots} instead of a {@code snaps}
 * folder in the project, so run output is never committed.
 */
public class SeleniumScreenShot {

    public static void main(String[] args) throws IOException {
        WebDriver driver = new ChromeDriver();
        try {
            driver.get("https://www.lambdatest.com/selenium-playground/");

            File filesrc = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            File filedest = Classic.outputDir("screenshots").resolve("img" + Classic.timestamp() + ".png").toFile();
            FileHandler.copy(filesrc, filedest);
            System.out.println("Saved " + filedest.getAbsolutePath());
        } finally {
            driver.quit();
        }
    }
}
