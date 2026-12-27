package io.github.logeshlodi.selenium.classic.interview;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * An automation interview exercise: click a link that opens a new window, switch to it, click
 * there, close it and go back to the first window. Topic 7 (windows).
 *
 * <p>Changed: no {@code D:\} driver path, and {@code Thread.sleep(3000)} became a wait for the
 * second window. Runs on a local copy of the exercise's pages by default ({@code site/classic/ust}),
 * with checks for each window; {@code -Dclassic.live=true} opens the public site from the exercise,
 * which may have changed since. The tested version of the same steps is {@code lesson07_windows/WindowsTest}.
 */
public class SwitchToNewWindowExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.navigate().to(Classic.page("classic/autoparts/home.html", "https://corp.advanceautoparts.com/home/default.aspx"));
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));

            // The parent window, with getWindowHandle()
            String parentWindow = driver.getWindowHandle();
            System.out.println("Parent Window ID : " + parentWindow);
            String parentTitle = driver.getTitle();

            driver.findElement(By.xpath("//*[text()='Shop Now']")).click();
            new WebDriverWait(driver, Duration.ofSeconds(20)).until(ExpectedConditions.numberOfWindowsToBe(2));

            // All windows, with getWindowHandles()
            Set<String> allWindows = driver.getWindowHandles();
            System.out.println("No of Windows Opened: " + allWindows.size());
            System.out.println("All Opened Windows : " + allWindows);
            System.out.println("Parent URL: " + driver.getCurrentUrl());
            Classic.checkEquals(2, allWindows.size(), "'Shop Now' opened a second window");

            // A Set has no index, so copy it into a List; pick the window that is not the parent
            List<String> windowList = new ArrayList<>(allWindows);
            windowList.remove(parentWindow);
            driver.switchTo().window(windowList.get(0));
            System.out.println("Current URL: " + driver.getCurrentUrl());
            Classic.check(!driver.getWindowHandle().equals(parentWindow), "the driver works in the new window");

            driver.findElement(By.xpath("//*[text()='Replacement Parts']")).click();
            Classic.check(driver.getTitle().contains("Replacement Parts") || Classic.live(),
                    "'Replacement Parts' opened in the new window");
            driver.close();

            // Switch back to the parent window after closing the child window
            driver.switchTo().window(parentWindow);
            Classic.checkEquals(parentTitle, driver.getTitle(), "back in the parent window");
            Classic.checkEquals(1, driver.getWindowHandles().size(), "only the parent window is left");
        } finally {
            driver.quit();
        }
    }
}
