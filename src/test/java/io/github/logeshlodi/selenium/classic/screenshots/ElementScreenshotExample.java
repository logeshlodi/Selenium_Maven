package io.github.logeshlodi.selenium.classic.screenshots;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.io.FileHandler;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Element screenshot, the Selenium 4 way: {@code element.getScreenshotAs(OutputType.FILE)}.
 * Topic 14 (screenshots); the same call as {@code lesson14_screenshots/ScreenshotsTest}. Compare
 * {@link CropElementScreenshotExample}, the cut-it-out-yourself way. A {@code WebElement} is already
 * {@code TakesScreenshot}, so the laptop's cast is not needed. Saved under
 * {@code target/classic/screenshots}, and checked to have the logo's size.
 * Runs on a local copy of demoqa's home page by default; {@code -Dclassic.live=true} opens demoqa.com.
 *
 * <p>Dec 2026: demoqa.com renamed the element that holds the page from {@code app} to
 * {@code root}, so the laptop XPath {@code //*[@id='app']/header/a/img} found nothing. The
 * program now uses {@code //header/a/img}, which does not depend on that id.
 */
public class ElementScreenshotExample {

    public static void main(String[] args) throws IOException {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.get(Classic.page("classic/demoqa/index.html", "https://demoqa.com"));
            driver.manage().window().maximize();
            WebElement logo = driver.findElement(By.xpath("//header/a/img"));
            // The live logo is a picture that loads after the page: wait until it has a size
            new WebDriverWait(driver, Duration.ofSeconds(15)).until(webDriver -> logo.getSize().getWidth() > 0
                    && Boolean.TRUE.equals(((JavascriptExecutor) webDriver).executeScript(
                            "return arguments[0].complete && arguments[0].naturalWidth > 0", logo)));
            File screenshot = logo.getScreenshotAs(OutputType.FILE);
            File destination = Classic.outputDir("screenshots")
                    .resolve("TakesParticularElementScreenshot_" + Classic.timestamp() + ".png").toFile();
            FileHandler.copy(screenshot, destination);
            System.out.println("Saved " + destination.getAbsolutePath());

            BufferedImage saved = Classic.checkPicture(destination);
            // Pictures may be scaled on high-DPI screens, so compare the shape, not the pixels
            double expected = (double) logo.getSize().getWidth() / logo.getSize().getHeight();
            double actual = (double) saved.getWidth() / saved.getHeight();
            Classic.check(Math.abs(expected - actual) < 0.1, "the picture has the logo's shape (" + saved.getWidth() + "x" + saved.getHeight() + ")");
        } finally {
            driver.quit();
        }
    }
}
