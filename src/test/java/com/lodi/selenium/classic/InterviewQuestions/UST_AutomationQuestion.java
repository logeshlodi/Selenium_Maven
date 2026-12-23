package com.lodi.selenium.classic.InterviewQuestions;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * An automation interview exercise: click a link that opens a new window, switch to it, click
 * there, close it and go back to the first window. Topic 7 (windows).
 *
 * <p>Changed: no {@code D:\} driver path, and {@code Thread.sleep(3000)} became a wait for the
 * second window. The public site from the exercise may have changed since; the tested version of
 * the same steps is {@code t07_windows/WindowsTest}.
 */
public class UST_AutomationQuestion {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.navigate().to("https://corp.advanceautoparts.com/home/default.aspx");
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));

            // The parent window, with getWindowHandle()
            String parentWindow = driver.getWindowHandle();
            System.out.println("Parent Window ID : " + parentWindow);

            driver.findElement(By.xpath("//*[text()='Shop Now']")).click();
            new WebDriverWait(driver, Duration.ofSeconds(20)).until(ExpectedConditions.numberOfWindowsToBe(2));

            // All windows, with getWindowHandles()
            Set<String> childWindows = driver.getWindowHandles();
            System.out.println("No of Windows Opened: " + childWindows.size());
            System.out.println("All Opened Windows : " + childWindows);
            System.out.println("Parent URL: " + driver.getCurrentUrl());

            // A Set has no index, so copy it into a List to pick the second window
            List<String> list = new ArrayList<>(childWindows);
            driver.switchTo().window(list.get(1));
            System.out.println("Current URL: " + driver.getCurrentUrl());

            driver.findElement(By.xpath("//*[text()='Replacement Parts']")).click();

            driver.close();

            // Switch back to the parent window after closing the child window
            driver.switchTo().window(parentWindow);
        } finally {
            driver.quit();
        }
    }
}
