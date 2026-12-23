package com.lodi.selenium.classic.framesHandlingExamples;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

/**
 * Frames and nested frames on LetCode: count the iframes, switch into a frame by name, into an
 * inner frame by index, back out with {@code parentFrame()}, and to the page with
 * {@code defaultContent()}. Topic 6 (frames).
 *
 * <p>The comment from the laptop still holds: after {@code defaultContent()} the elements found
 * inside the frame are stale; {@code parentFrame()} only steps out one level. The names typed in
 * are sample values. {@code t06_frames/FramesTest} also switches with a wait
 * ({@code frameToBeAvailableAndSwitchToIt}).
 */
public class handlingIFrames_LetCode {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.manage().window().maximize();
            driver.get("https://letcode.in/frame");

            // Count the frames
            List<WebElement> totalFrames = driver.findElements(By.tagName("iframe"));
            System.out.println("No of Frames : " + totalFrames.size());

            // Switch to the first frame by its name
            driver.switchTo().frame("firstFr");

            WebElement firstName = driver.findElement(By.name("fname"));
            firstName.sendKeys("Test");

            WebElement secondName = driver.findElement(By.name("lname"));
            secondName.sendKeys("User");

            // Switch to the inner frame by index
            driver.switchTo().frame(1);
            driver.findElement(By.name("email")).sendKeys("learner@example.com");

            // driver.switchTo().defaultContent(); would make firstName stale here

            // One level back out of the inner frame, then append to the first name
            driver.switchTo().parentFrame();
            firstName.sendKeys(" Learner");

            driver.switchTo().defaultContent();
        } finally {
            driver.quit();
        }
    }
}
