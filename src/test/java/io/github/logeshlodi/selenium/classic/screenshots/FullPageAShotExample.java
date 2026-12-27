package io.github.logeshlodi.selenium.classic.screenshots;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import io.github.logeshlodi.selenium.classic.Classic;

import ru.yandex.qatools.ashot.AShot;
import ru.yandex.qatools.ashot.Screenshot;
import ru.yandex.qatools.ashot.shooting.ShootingStrategies;

/**
 * Full-page screenshot with AShot: it scrolls the page and pastes the pieces together
 * ({@code ShootingStrategies.viewportPasting}). Topic 14 (screenshots), the older way.
 *
 * <p>AShot's last release (1.5.4) is from 2019 and it is no longer maintained, which is why the
 * tests take full-page screenshots with Firefox's {@code getFullPageScreenshotAs} or Chrome's
 * DevTools instead ({@code lesson14_screenshots/ScreenshotsTest}). It is kept here as a second way, and
 * the pom adds it for this program only. {@code takeScreenshot(driver, element)} takes one
 * element. The picture goes to {@code target/classic/screenshots} instead of a {@code D:\} folder.
 *
 * <p>Checks that the picture is taller than the window, which shows that AShot pasted the whole
 * page. Runs on a local copy of demoqa's alerts page by default ({@code site/classic/demoqa});
 * {@code -Dclassic.live=true} opens demoqa.com.
 */
public class FullPageAShotExample {

    public static void main(String[] args) throws IOException {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.get(Classic.page("classic/demoqa/alerts.html", "https://demoqa.com/alerts"));
            driver.findElement(By.xpath("//*[@id ='alertButton']")).click();
            Alert simpleAlert = driver.switchTo().alert();
            simpleAlert.accept();

            Screenshot fullPageShot = new AShot()
                    .shootingStrategy(ShootingStrategies.viewportPasting(1000))
                    .takeScreenshot(driver);
            File destination = Classic.outputDir("screenshots")
                    .resolve("TakesFullScreenshot_" + Classic.timestamp() + ".png").toFile();
            ImageIO.write(fullPageShot.getImage(), "PNG", destination);
            System.out.println("Saved " + destination.getAbsolutePath());

            BufferedImage saved = Classic.checkPicture(destination);
            long windowHeight = ((Number) ((JavascriptExecutor) driver).executeScript("return window.innerHeight")).longValue();
            Classic.check(saved.getHeight() > windowHeight,
                    "the picture (" + saved.getHeight() + " px high) is taller than the window (" + windowHeight + " px)");
        } finally {
            driver.quit();
        }
    }
}
