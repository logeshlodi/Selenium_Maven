package com.lodi.selenium.classic.advanceSeleniumExamples;

import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.io.IOException;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

/**
 * Read what a page's "copy" button put on the system clipboard, then use it. Topic 9 (JavaScript,
 * here to open the copied URL in a new window).
 *
 * <p>The clipboard belongs to the operating system, so this needs a visible browser on a desktop
 * and does not work headless or on CI. The copied text is now passed to {@code window.open} as an
 * argument instead of being pasted into the script, so quotes in it cannot break the JavaScript.
 * {@code t07_windows/WindowsTest} opens a new window with {@code switchTo().newWindow}.
 */
public class clipBoardCopyPasteExamples {

    public static void main(String[] args) throws UnsupportedFlavorException, IOException {
        ChromeDriver driver = new ChromeDriver();
        try {
            driver.get("https://clipboardjs.com/");
            WebElement button = driver.findElement(By.cssSelector("#example-target button"));
            button.click();

            Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
            Object data = clipboard.getData(DataFlavor.stringFlavor);
            System.out.println(data);
            driver.executeScript("window.open(arguments[0])", data);
        } finally {
            driver.quit();
        }
    }
}
