package io.github.logeshlodi.selenium.classic.screenshots;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.time.Duration;
import javax.imageio.ImageIO;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.Point;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Element screenshot, the Selenium 3 way: take a screenshot of the window, then cut the
 * element's rectangle out of it with {@code BufferedImage.getSubimage}. Topic 14 (screenshots).
 *
 * <p>Since Selenium 4, {@code element.getScreenshotAs(...)} does this in one call (see
 * {@link ElementScreenshotExample} and {@code lesson14_screenshots/ScreenshotsTest}). Cropping by
 * hand also goes wrong on high-DPI screens, where the picture has more pixels than the page has
 * CSS pixels. As on the laptop, {@code FileUtils} from commons-io copies the file (commons-io is a
 * separate dependency; {@code java.nio.file.Files.copy} does the same without one). The picture goes
 * to {@code target/classic/screenshots} instead of a {@code D:\} folder.
 *
 * <p>Checks that the saved picture has the logo's size. Runs on a local copy of demoqa's home page
 * by default ({@code site/classic/demoqa}); {@code -Dclassic.live=true} opens demoqa.com.
 *
 * <p>Dec 2026: demoqa.com renamed the element that holds the page from {@code app} to
 * {@code root}, so the laptop XPath {@code //*[@id='app']/header/a/img} found nothing. The
 * program now uses {@code //header/a/img}, which does not depend on that id.
 */
public class CropElementScreenshotExample {

    public static void main(String[] args) throws IOException {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.get(Classic.page("classic/demoqa/index.html", "https://demoqa.com"));
            driver.manage().window().maximize();

            // The element to cut out
            WebElement logo = driver.findElement(By.xpath("//header/a/img"));
            // The live logo is a picture that loads after the page: wait until it has a size
            new WebDriverWait(driver, Duration.ofSeconds(15)).until(webDriver -> logo.getSize().getWidth() > 0
                    && Boolean.TRUE.equals(((JavascriptExecutor) webDriver).executeScript(
                            "return arguments[0].complete && arguments[0].naturalWidth > 0", logo)));

            // Screenshot of the visible part of the page, as a BufferedImage
            File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            BufferedImage fullScreen = ImageIO.read(screenshot);

            // Location and size of the element
            Point location = logo.getLocation();
            int width = logo.getSize().getWidth();
            int height = logo.getSize().getHeight();

            // Cut the logo out of the full picture and write it back to the file
            BufferedImage logoImage = fullScreen.getSubimage(location.getX(), location.getY(), width, height);
            ImageIO.write(logoImage, "png", screenshot);
            File destination = Classic.outputDir("screenshots")
                    .resolve("CropParticularElement_" + Classic.timestamp() + ".png").toFile();
            FileUtils.copyFile(screenshot, destination);
            System.out.println("Saved " + destination.getAbsolutePath());

            BufferedImage saved = Classic.checkPicture(destination);
            Classic.check(saved.getWidth() == width && saved.getHeight() == height,
                    "the picture has the logo's size " + width + "x" + height);
        } finally {
            driver.quit();
        }
    }
}
