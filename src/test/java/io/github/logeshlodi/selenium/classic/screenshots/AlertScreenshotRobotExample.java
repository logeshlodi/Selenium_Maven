package io.github.logeshlodi.selenium.classic.screenshots;

import java.awt.AWTException;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import io.github.logeshlodi.selenium.classic.Classic;
import io.github.logeshlodi.selenium.classic.NeedsDesktop;

/**
 * Screenshot while an alert is open. Selenium cannot take one then (the alert blocks every
 * command), so {@code java.awt.Robot} captures the whole screen instead. Topic 14 (screenshots),
 * with topic 8 (alerts).
 *
 * <p>Robot captures everything on the screen, including other windows and the taskbar, so do not
 * share these pictures without looking at them first. It needs a desktop and a visible browser:
 * without one the program prints "Skipped" and stops; CI runs it on a virtual screen. Saved under
 * {@code target/classic/screenshots}, and checked to be as big as the screen. Runs on a local copy
 * of demoqa's alerts page by default; {@code -Dclassic.live=true} opens demoqa.com.
 */
@NeedsDesktop("java.awt.Robot captures the screen")
public class AlertScreenshotRobotExample {

    public static void main(String[] args) throws IOException, AWTException {
        if (!Classic.desktopForWholeProgram("Robot's screen capture")) {
            return;
        }
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.get(Classic.page("classic/demoqa/alerts.html", "https://demoqa.com/alerts"));
            driver.findElement(By.xpath("//*[@id ='alertButton']")).click();
            Alert simpleAlert = driver.switchTo().alert();

            Robot robot = new Robot();
            Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
            BufferedImage source = robot.createScreenCapture(new Rectangle(screenSize));
            File destination = Classic.outputDir("screenshots")
                    .resolve("TakesFullScreenshotwithAlert_" + Classic.timestamp() + ".png").toFile();
            ImageIO.write(source, "png", destination);
            System.out.println("Saved " + destination.getAbsolutePath());

            String alertText = simpleAlert.getText();
            simpleAlert.accept();
            Classic.checkEquals("You clicked a button", alertText, "the alert was still open during the capture");
            BufferedImage saved = Classic.checkPicture(destination);
            Classic.check(saved.getWidth() == screenSize.width && saved.getHeight() == screenSize.height,
                    "the picture is as big as the screen (" + screenSize.width + "x" + screenSize.height + ")");
        } finally {
            driver.quit();
        }
    }
}
