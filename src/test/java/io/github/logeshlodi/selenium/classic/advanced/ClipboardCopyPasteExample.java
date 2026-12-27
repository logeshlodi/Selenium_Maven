package io.github.logeshlodi.selenium.classic.advanced;

import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.classic.Classic;
import io.github.logeshlodi.selenium.classic.NeedsDesktop;

/**
 * Read what a page's "copy" button put on the system clipboard, then use it. Topic 9 (JavaScript,
 * here to open the copied URL in a new window).
 *
 * <p>The clipboard belongs to the operating system, so this needs a desktop and a visible browser:
 * without one the program prints "Skipped" and stops; CI runs it on a virtual screen. The copied
 * text is passed to {@code window.open} as an argument instead of being pasted into the script, so
 * quotes in it cannot break the JavaScript. The program checks that the clipboard holds what the
 * button copied and that the new window opened that address.
 * {@code lesson07_windows/WindowsTest} opens a new window with {@code switchTo().newWindow}.
 *
 * <p>Runs on a local copy of a copy button by default ({@code site/classic/clipboardjs});
 * {@code -Dclassic.live=true} opens clipboardjs.com.
 *
 * <p>Dec 2026: the program read the clipboard straight after the click and sometimes got what an
 * earlier program had put there (the copy reaches the system clipboard a moment later). It now
 * waits, with a {@code FluentWait} on the clipboard, until the clipboard holds something new.
 */
@NeedsDesktop("reads the system clipboard")
public class ClipboardCopyPasteExample {

    public static void main(String[] args) throws UnsupportedFlavorException, IOException {
        if (!Classic.desktopForWholeProgram("the system clipboard")) {
            return;
        }
        ChromeDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.get(Classic.page("classic/clipboardjs/index.html", "https://clipboardjs.com/"));
            WebElement button = driver.findElement(By.cssSelector("#example-target button"));
            Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
            String before = clipboardText(clipboard);
            button.click();

            // The copy reaches the system clipboard a moment after the click: wait until the
            // clipboard holds something new, instead of reading it at once
            String expected = Classic.live() ? null : driver.findElement(By.id("foo")).getDomProperty("value");
            try {
                new FluentWait<>(clipboard)
                        .withTimeout(Duration.ofSeconds(10))
                        .pollingEvery(Duration.ofMillis(200))
                        .until(board -> {
                            String clipboardNow = clipboardText(board);
                            return expected != null ? expected.equals(clipboardNow) : clipboardNow != null && !clipboardNow.equals(before);
                        });
            } catch (TimeoutException e) {
                System.out.println("The clipboard did not change within 10 seconds");
            }
            Object clipboardData = clipboard.getData(DataFlavor.stringFlavor);
            System.out.println(clipboardData);
            if (!Classic.live()) {
                Classic.checkEquals(driver.findElement(By.id("foo")).getDomProperty("value"), clipboardData,
                        "the clipboard holds what the button copied");
            }

            driver.executeScript("window.open(arguments[0])", clipboardData);
            new WebDriverWait(driver, Duration.ofSeconds(10)).until(ExpectedConditions.numberOfWindowsToBe(2));
            List<String> windows = new ArrayList<>(driver.getWindowHandles());
            windows.remove(driver.getWindowHandle());
            driver.switchTo().window(windows.get(0));
            System.out.println("New window: " + driver.getCurrentUrl());
            Classic.check(driver.getCurrentUrl().equals(String.valueOf(clipboardData).strip()) || Classic.live(),
                    "the new window opened the copied address");
        } finally {
            driver.quit();
        }
    }

    /** What the clipboard holds as text, or {@code null} when it holds no text (or is busy). */
    private static String clipboardText(Clipboard clipboard) {
        try {
            return (String) clipboard.getData(DataFlavor.stringFlavor);
        } catch (UnsupportedFlavorException | IOException | IllegalStateException e) {
            return null;
        }
    }
}
