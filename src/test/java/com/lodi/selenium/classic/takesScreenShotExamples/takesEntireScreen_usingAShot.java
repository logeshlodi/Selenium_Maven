package com.lodi.selenium.classic.takesScreenShotExamples;

import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import com.lodi.selenium.classic.Classic;

import ru.yandex.qatools.ashot.AShot;
import ru.yandex.qatools.ashot.Screenshot;
import ru.yandex.qatools.ashot.shooting.ShootingStrategies;

/**
 * Full-page screenshot with AShot: it scrolls the page and pastes the pieces together
 * ({@code ShootingStrategies.viewportPasting}). Topic 14 (screenshots), the older way.
 *
 * <p>AShot's last release (1.5.4) is from 2019 and it is no longer maintained, which is why the
 * tests take full-page screenshots with Firefox's {@code getFullPageScreenshotAs} or Chrome's
 * DevTools instead ({@code t14_screenshots/ScreenshotsTest}). It is kept here as a second way, and
 * the pom adds it for this program only. {@code takeScreenshot(driver, element)} takes one
 * element. The picture goes to {@code target/classic/screenshots} instead of a {@code D:\} folder.
 */
public class takesEntireScreen_usingAShot {

    public static void main(String[] args) throws IOException {
        WebDriver driver = new ChromeDriver();
        try {
            driver.get("https://demoqa.com/alerts");

            driver.findElement(By.xpath("//*[@id ='alertButton']")).click();
            Alert simpleAlert = driver.switchTo().alert();
            simpleAlert.accept();

            Screenshot s = new AShot()
                    .shootingStrategy(ShootingStrategies.viewportPasting(1000))
                    .takeScreenshot(driver);
            File destination = Classic.outputDir("screenshots")
                    .resolve("TakesFullScreenshot_" + Classic.timestamp() + ".png").toFile();
            ImageIO.write(s.getImage(), "PNG", destination);
            System.out.println("Saved " + destination.getAbsolutePath());
        } finally {
            driver.quit();
        }
    }
}
