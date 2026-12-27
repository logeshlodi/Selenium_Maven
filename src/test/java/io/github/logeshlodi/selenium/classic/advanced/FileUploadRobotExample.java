package io.github.logeshlodi.selenium.classic.advanced;

import java.awt.AWTException;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Locale;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.classic.Classic;
import io.github.logeshlodi.selenium.classic.NeedsDesktop;

/**
 * Upload a file through the operating system's file dialog with {@code java.awt.Robot}: click
 * the upload button, paste the path from the clipboard, press Enter. Topic 13 (files).
 *
 * <p>This is the older way, kept as a second approach. It needs a desktop, a visible browser and
 * exact timing: without a desktop the program prints "Skipped" and stops; CI runs it on a virtual
 * screen. The tested way, {@code lesson13_files/FileUploadDownloadTest}, types the path into the
 * {@code <input type=file>} with {@code sendKeys} and never opens the dialog.
 *
 * <p>Changed: the file is no longer {@code C:\Users\<user>\Downloads\testleaf.xlsx}; the program
 * writes a small file under {@code target/classic/upload} (or uses {@code -Dupload.file=<path>}),
 * and the sleeps became Robot's own {@code delay}. On Linux the dialog (GTK) first needs
 * Control+L to show its "type a file name" box; Windows' dialog has the focus there already.
 * The program checks that the file field received the file.
 *
 * <p>Dec 2026: LeafGround's old {@code pages/upload.html} is gone. The program now uses the
 * upload form of {@code the-internet.herokuapp.com/upload} ({@code -Dclassic.live=true}) or its
 * local copy ({@code site/classic/theinternet/upload.html}, the default). It only chooses the file
 * and does not press Upload, so no file of yours is sent to a public site.
 */
@NeedsDesktop("java.awt.Robot types into the operating system's file dialog")
public class FileUploadRobotExample {

    public static void main(String[] args) throws AWTException, IOException {
        if (!Classic.desktopForWholeProgram("the operating system's file dialog")) {
            return;
        }
        String configured = System.getProperty("upload.file");
        Path file = configured != null && !configured.isBlank()
                ? Path.of(configured)
                : Files.writeString(Classic.outputDir("upload").resolve("upload-me.txt"), "Uploaded with java.awt.Robot\n");
        String osName = System.getProperty("os.name").toLowerCase(Locale.ROOT);
        int control = osName.contains("mac") ? KeyEvent.VK_META : KeyEvent.VK_CONTROL;

        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get(Classic.page("classic/theinternet/upload.html", "https://the-internet.herokuapp.com/upload"));

            // Click the "Choose file" button, which opens the operating system's file dialog
            WebElement fileUpload = driver.findElement(By.id("file-upload"));
            new Actions(driver).moveToElement(fileUpload).click().perform();

            // StringSelection carries the text; put it on the clipboard
            Toolkit.getDefaultToolkit().getSystemClipboard()
                    .setContents(new StringSelection(file.toAbsolutePath().toString()), null);

            // Paste the path and press Enter to upload the file
            Robot robot = new Robot();
            robot.delay(2000); // give the dialog time to open
            if (osName.contains("linux")) {
                press(robot, control, KeyEvent.VK_L); // GTK: open the "type a file name" box
                robot.delay(500);
            }
            press(robot, control, KeyEvent.VK_V);
            robot.delay(1000);
            robot.keyPress(KeyEvent.VK_ENTER);
            robot.keyRelease(KeyEvent.VK_ENTER);
            robot.delay(1000);

            // The field now holds the file; browsers show it as C:\fakepath\<name>
            String name = file.getFileName().toString();
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(webDriver -> String.valueOf(fileUpload.getDomProperty("value")).endsWith(name));
            System.out.println("Chosen: " + fileUpload.getDomProperty("value"));
            Classic.check(String.valueOf(fileUpload.getDomProperty("value")).endsWith(name), "the file field received " + name);
        } finally {
            driver.quit();
        }
    }

    private static void press(Robot robot, int modifier, int key) {
        robot.keyPress(modifier);
        robot.keyPress(key);
        robot.keyRelease(key);
        robot.keyRelease(modifier);
    }
}
