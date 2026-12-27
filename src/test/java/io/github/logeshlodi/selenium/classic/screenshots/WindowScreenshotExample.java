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
 * Screenshot of the browser window with {@code TakesScreenshot}, copied with Selenium's
 * {@code FileHandler}. Topic 14 (screenshots). Despite the name this is the visible part of the
 * page, not the whole page; {@link FullPageAShotExample} and
 * {@code lesson14_screenshots/ScreenshotsTest} take the whole page. Saved under
 * {@code target/classic/screenshots}.
 *
 * <p>Changed: a failed copy now stops the program instead of only printing the message, and the
 * saved file is checked. Runs on a local copy of demoqa's alerts page by default;
 * {@code -Dclassic.live=true} opens demoqa.com.
 */
public class WindowScreenshotExample {

    public static void main(String[] args) throws IOException {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.get(Classic.page("classic/demoqa/alerts.html", "https://demoqa.com/alerts"));
            File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            File destination = Classic.outputDir("screenshots")
                    .resolve("TakesFullScreenshot_" + Classic.timestamp() + ".png").toFile();
            FileHandler.copy(screenshot, destination);
            System.out.println("Saved " + destination.getAbsolutePath());
            Classic.checkPicture(destination);
        } finally {
            driver.quit();
        }
    }
}
