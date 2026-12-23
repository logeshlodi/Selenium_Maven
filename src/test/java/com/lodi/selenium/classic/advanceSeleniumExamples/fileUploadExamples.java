package com.lodi.selenium.classic.advanceSeleniumExamples;

import java.awt.AWTException;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;

import com.lodi.selenium.classic.Classic;

/**
 * Upload a file through the operating system's file dialog with {@code java.awt.Robot}: click
 * the upload button, paste the path from the clipboard, press Enter. Topic 13 (files).
 *
 * <p>This is the older way, kept as a second approach. It needs a visible desktop, Windows-style
 * dialogs and exact timing, so it fails headless and on CI. The tested way,
 * {@code t13_files/FileUploadDownloadTest}, types the path into the {@code <input type=file>}
 * with {@code sendKeys} and never opens the dialog.
 *
 * <p>Changed: the file is no longer {@code C:\Users\<user>\Downloads\testleaf.xlsx}; the program
 * writes a small file under {@code target/classic/upload} (or uses {@code -Dupload.file=<path>}),
 * and the sleeps became Robot's own {@code delay}.
 */
public class fileUploadExamples {

    public static void main(String[] args) throws AWTException, IOException {
        String configured = System.getProperty("upload.file");
        Path file = configured != null && !configured.isBlank()
                ? Path.of(configured)
                : Files.writeString(Classic.outputDir("upload").resolve("upload-me.txt"), "Uploaded with java.awt.Robot\n");

        WebDriver driver = new ChromeDriver();
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get("http://www.leafground.com/pages/upload.html");

            // Click the upload button, which opens the operating system's file dialog
            WebElement fileUpload = driver.findElement(By.name("filename"));
            new Actions(driver).moveToElement(fileUpload).click().perform();

            // StringSelection carries the text; put it on the clipboard
            Toolkit.getDefaultToolkit().getSystemClipboard()
                    .setContents(new StringSelection(file.toAbsolutePath().toString()), null);

            // Paste the path and press Enter to upload the file
            Robot robot = new Robot();
            robot.delay(2000); // give the dialog time to open
            robot.keyPress(KeyEvent.VK_CONTROL);
            robot.keyPress(KeyEvent.VK_V);
            robot.keyRelease(KeyEvent.VK_V);
            robot.keyRelease(KeyEvent.VK_CONTROL);
            robot.delay(1000);
            robot.keyPress(KeyEvent.VK_ENTER);
            robot.keyRelease(KeyEvent.VK_ENTER);
            robot.delay(1000);
        } finally {
            driver.quit();
        }
    }
}
