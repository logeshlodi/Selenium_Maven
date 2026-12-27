package io.github.logeshlodi.selenium.classic.screenshots;

import java.io.File;
import java.io.IOException;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.io.FileHandler;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * A practice screenshot of LambdaTest's Selenium Playground, saved with a time stamp in the
 * file name, using Selenium's own {@code FileHandler.copy}. Topic 14 (screenshots).
 *
 * <p>Changed: the picture goes to {@code target/classic/screenshots} instead of a {@code snaps}
 * folder in the project, so run output is never committed, and the saved file is checked.
 * Runs on a local copy of the playground page by default ({@code site/classic/lambdatest});
 * {@code -Dclassic.live=true} opens LambdaTest's site.
 */
public class TimestampedScreenshotExample {

    public static void main(String[] args) throws IOException {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.get(Classic.page("classic/lambdatest/selenium-playground.html", "https://www.lambdatest.com/selenium-playground/"));
            File screenshotFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            File savedFile = Classic.outputDir("screenshots").resolve("img" + Classic.timestamp() + ".png").toFile();
            FileHandler.copy(screenshotFile, savedFile);
            System.out.println("Saved " + savedFile.getAbsolutePath());
            Classic.checkPicture(savedFile);
        } finally {
            driver.quit();
        }
    }
}
