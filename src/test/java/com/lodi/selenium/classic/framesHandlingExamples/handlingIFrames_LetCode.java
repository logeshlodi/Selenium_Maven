package com.lodi.selenium.classic.framesHandlingExamples;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import com.lodi.selenium.classic.Classic;

/**
 * Frames and nested frames on LetCode: count the iframes, switch into a frame by name, into an
 * inner frame by index, back out with {@code parentFrame()}, and to the page with
 * {@code defaultContent()}. Topic 6 (frames).
 *
 * <p>The comment from the laptop still holds: after {@code defaultContent()} the elements found
 * inside the frame are stale; {@code parentFrame()} only steps out one level. The names typed in
 * are sample values. {@code t06_frames/FramesTest} also switches with a wait
 * ({@code frameToBeAvailableAndSwitchToIt}). Each value typed is read back and checked.
 * Runs on a local copy of the page by default ({@code site/classic/letcode}); {@code -Dclassic.live=true}
 * opens letcode.in.
 */
public class handlingIFrames_LetCode {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.get(Classic.page("classic/letcode/frame.html", "https://letcode.in/frame"));

            // Count the frames
            List<WebElement> totalFrames = driver.findElements(By.tagName("iframe"));
            System.out.println("No of Frames : " + totalFrames.size());
            Classic.check(!totalFrames.isEmpty(), "the page has frames");

            // Switch to the first frame by its name
            driver.switchTo().frame("firstFr");
            WebElement firstName = driver.findElement(By.name("fname"));
            firstName.sendKeys("Test");
            WebElement secondName = driver.findElement(By.name("lname"));
            secondName.sendKeys("User");

            // Switch to the inner frame by index
            driver.switchTo().frame(1);
            WebElement email = driver.findElement(By.name("email"));
            email.sendKeys("learner@example.com");
            Classic.checkEquals("learner@example.com", email.getDomProperty("value"), "the e-mail in the inner frame");

            // driver.switchTo().defaultContent(); would make firstName stale here
            // One level back out of the inner frame, then append to the first name
            driver.switchTo().parentFrame();
            firstName.sendKeys(" Learner");
            Classic.checkEquals("Test Learner", firstName.getDomProperty("value"), "parentFrame() came back to the first frame");
            Classic.checkEquals("User", secondName.getDomProperty("value"), "the last name in the first frame");

            driver.switchTo().defaultContent();
            Classic.checkEquals(totalFrames.size(), driver.findElements(By.tagName("iframe")).size(), "defaultContent() is the page again");
        } finally {
            driver.quit();
        }
    }
}
