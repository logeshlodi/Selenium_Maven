package com.lodi.selenium.classic.takesScreenShotExamples;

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

import com.lodi.selenium.classic.Classic;

/**
 * Screenshot while an alert is open. Selenium cannot take one then (the alert blocks every
 * command), so {@code java.awt.Robot} captures the whole screen instead. Topic 14 (screenshots),
 * with topic 8 (alerts).
 *
 * <p>Robot captures everything on the screen, including other windows and the taskbar, so do not
 * share these pictures without looking at them first. It needs a visible desktop; not headless,
 * not CI. Saved under {@code target/classic/screenshots}.
 */
public class takesScreenShotwithAlert_usingRobot {

    public static void main(String[] args) throws IOException, AWTException {
        WebDriver driver = new ChromeDriver();
        try {
            driver.get("https://demoqa.com/alerts");

            driver.findElement(By.xpath("//*[@id ='alertButton']")).click();
            Alert simpleAlert = driver.switchTo().alert();

            Robot robot = new Robot();
            Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
            BufferedImage source = robot.createScreenCapture(new Rectangle(screenSize));
            File destination = Classic.outputDir("screenshots")
                    .resolve("TakesFullScreenshotwithAlert_" + Classic.timestamp() + ".png").toFile();
            ImageIO.write(source, "png", destination);
            System.out.println("Saved " + destination.getAbsolutePath());

            simpleAlert.accept();
        } finally {
            driver.quit();
        }
    }
}
