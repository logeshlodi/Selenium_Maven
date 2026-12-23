package com.lodi.selenium.classic.windowHandlingExamples;

import java.util.Iterator;
import java.util.Set;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

/**
 * Close every pop-up window except the main one: loop over {@code getWindowHandles()} with an
 * {@code Iterator}, switch to each handle that is not the parent, print its title and close it,
 * then switch back. Topic 7 (windows). The approach is from the Learn Automation tutorials.
 *
 * <p>Changed: no {@code D:\} driver path. The site used to open pop-ups on load and may not do so
 * any more; then the loop simply finds only the parent window. {@code t07_windows/WindowsTest}
 * opens its own windows on the local practice site.
 */
public class windowHandling_LearnAutomation {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.manage().window().maximize();
            driver.get("https://www.naukri.com/");

            // The handle of the current (parent) window
            String parent = driver.getWindowHandle();
            System.out.println("Parent Window : " + parent);

            // The handles of all windows this driver opened
            Set<String> s1 = driver.getWindowHandles();
            Iterator<String> i1 = s1.iterator();

            while (i1.hasNext()) {
                String childWindow = i1.next();
                System.out.println("Child Windows in Iterator : " + childWindow);

                // Close every window that is not the parent
                if (!parent.equals(childWindow)) {
                    System.out.println(driver.switchTo().window(childWindow).getTitle());
                    driver.close();
                }
            }
            // All pop-ups closed: back to the parent window
            driver.switchTo().window(parent);
            System.out.println("Switch to Parent Window : " + parent);
        } finally {
            driver.quit();
        }
    }
}
