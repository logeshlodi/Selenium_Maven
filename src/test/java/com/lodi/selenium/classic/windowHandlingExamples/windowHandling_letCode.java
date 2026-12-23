package com.lodi.selenium.classic.windowHandlingExamples;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.openqa.selenium.By;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Switch between two windows by index: copy {@code getWindowHandles()} into a {@code List},
 * switch to the second, back to the first, close it, and switch to the one that is left.
 * Topic 7 (windows). Compare {@link windowHandling_LearnAutomation} (an Iterator).
 *
 * <p>Added a wait for the second window, because the click returns before the window exists.
 * Note that a {@code Set} of handles has no guaranteed order; Selenium returns them in the order
 * the windows opened, which is what this relies on.
 */
public class windowHandling_letCode {

    public static void main(String[] args) {
        ChromeDriver driver = new ChromeDriver();
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
            driver.manage().window().maximize();

            driver.get("https://letcode.in/windows");
            System.out.println("first Window: " + driver.getWindowHandle());
            driver.findElement(By.id("home")).click();
            new WebDriverWait(driver, Duration.ofSeconds(10)).until(ExpectedConditions.numberOfWindowsToBe(2));

            Set<String> windowHandles = driver.getWindowHandles();
            System.out.println(windowHandles);

            List<String> list = new ArrayList<>(windowHandles);
            driver.switchTo().window(list.get(1));
            System.out.println(driver.getCurrentUrl());

            driver.switchTo().window(list.get(0));
            System.out.println(driver.getCurrentUrl());
            driver.close();

            list.clear();
            list.addAll(driver.getWindowHandles());
            driver.switchTo().window(list.get(0));
            System.out.println(driver.getCurrentUrl());
        } finally {
            driver.quit();
        }
    }
}
